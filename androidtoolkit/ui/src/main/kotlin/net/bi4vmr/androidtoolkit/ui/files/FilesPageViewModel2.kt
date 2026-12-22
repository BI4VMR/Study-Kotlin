@file:OptIn(ExperimentalCoroutinesApi::class)

package net.bi4vmr.androidtoolkit.ui.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.component.ToastManager
import net.bi4vmr.androidtoolkit.ui.component.ToastType
import net.bi4vmr.tool.java.common.base.file.FilePathUtil
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import java.io.File

/**
 * ViewModel：文件管理页面。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class FilesPageViewModel2(
    globalStateManager: GlobalStateManager
) : ViewModel() {

    companion object {
        const val ROOT = FilePathUtil.PATH_ROOT_UNIX
    }

    private val logicManager: LogicManager = globalStateManager.logicManager

    private val toastManager: ToastManager = globalStateManager.toastManager

    /**
     * 目录加载状态。
     */
    sealed interface ListState {

        /** 正在加载。 */
        data object Loading : ListState

        /** 加载失败（路径无效或无权限）。 */
        data class Error(val path: String) : ListState

        /** 加载成功。 */
        data class Success(val files: List<FileNode>) : ListState
    }

    /**
     * Flow：当前浏览的路径（内部）。
     *
     * @see[currentPathFlow]
     */
    private val _currentPathFlow: MutableStateFlow<String> = MutableStateFlow(ROOT)

    /**
     * Flow：当前浏览的路径。
     */
    val currentPathFlow: StateFlow<String> = _currentPathFlow

    /**
     * 双端队列：路径记录 - 后退动作。
     */
    private val backStack: ArrayDeque<String> = ArrayDeque()

    /**
     * 双端队列：路径记录 - 前进动作。
     */
    private val forwardStack: ArrayDeque<String> = ArrayDeque()

    /**
     * Flow：用户选中的节点（内部）。
     *
     * @see[selectedNodeFlow]
     */
    private val _selectedNodeFlow: MutableStateFlow<FileNode?> = MutableStateFlow(null)

    /**
     * Flow：用户选中的节点。
     */
    val selectedNodeFlow: StateFlow<FileNode?> = _selectedNodeFlow

    private val _canGoBackFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val canGoBackFlow: StateFlow<Boolean> = _canGoBackFlow

    private val _canGoForwardFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val canGoForwardFlow: StateFlow<Boolean> = _canGoForwardFlow

    // 刷新触发器
    private val refreshTrigger = MutableStateFlow(0)

    /**
     * Flow : 当前目录的文件列表。
     */
    val listStateFlow: StateFlow<ListState> =
        combine(logicManager.selectedDeviceFlow, _currentPathFlow, refreshTrigger) { device, path, _ ->
            device to path
        }.flatMapLatest { (device, path) ->
            flow {
                if (device == null) {
                    emit(ListState.Loading)
                    return@flow
                }
                emit(ListState.Loading)
                val files = logicManager.selectedExecutorFlow.value.listFiles(device.getSN(), path)
                emit(ListState.Success(files))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ListState.Error("")
        )

    /**
     * Flow：文件上传面板 - 本地路径输入框。
     *
     * @see[uploaderLocalPathInputFlow]
     */
    private val _uploaderLocalPathInputFlow: MutableStateFlow<String> = MutableStateFlow("")

    /**
     * Flow：文件上传面板 - 本地路径输入框。
     */
    val uploaderLocalPathInputFlow: StateFlow<String> = _uploaderLocalPathInputFlow

    /**
     * Flow：文件上传面板 - 远程路径输入框。
     *
     * @see[uploaderRemotePathInputFlow]
     */
    private val _uploaderRemotePathInputFlow: MutableStateFlow<String> = MutableStateFlow("")

    /**
     * Flow：文件上传面板 - 远程路径输入框。
     */
    val uploaderRemotePathInputFlow: StateFlow<String> = _uploaderRemotePathInputFlow


    init {
        // 读取上次记录的文件上传路径
        viewModelScope.launch {
            _uploaderLocalPathInputFlow.value = logicManager.getPathPushLocal()
            _uploaderRemotePathInputFlow.value = logicManager.getPathPushRemote()
        }

        // 切换设备后回到根目录并清空历史
        logicManager.selectedDeviceFlow
            .map { it?.getSN() }
            .distinctUntilChanged()
            .onEach {
                backStack.clear()
                forwardStack.clear()
                _currentPathFlow.value = ROOT
                updateHistoryState()
            }
            .launchIn(viewModelScope)
    }


    /**
     * 跳转到指定路径。
     *
     * @param[path] 目标路径，支持 `.` 与 `..` 。相对路径基于当前目录解析。
     */
    fun navigateTo(path: String) {
        if (path == _currentPathFlow.value) {
            refresh()
            return
        }
        backStack.addLast(_currentPathFlow.value)
        forwardStack.clear()
        _currentPathFlow.value = path
        updateHistoryState()
    }

    /**
     * 进入上级目录。
     */
    fun goUp() {
        if (_currentPathFlow.value != ROOT) {
            navigateTo(FilePathUtil.getParent(_currentPathFlow.value)?: ROOT)
        }
    }

    fun goHome() {
        if (currentPathFlow.value != ROOT) {
            navigateTo(ROOT)
        }
    }

    fun goBack() {
        val prev = backStack.removeLastOrNull() ?: return
        forwardStack.addLast(_currentPathFlow.value)
        _currentPathFlow.value = prev
        updateHistoryState()
    }

    fun goForward() {
        val next = forwardStack.removeLastOrNull() ?: return
        backStack.addLast(_currentPathFlow.value)
        _currentPathFlow.value = next
        updateHistoryState()
    }

    fun refresh() {
        refreshTrigger.update { it + 1 }
    }

    fun selectNode(node: FileNode?) {
        _selectedNodeFlow.value = node
    }

    fun pullFileNode(node: FileNode, local: String = "") =
        logicManager.pullFileNode(node, local)

    /**
     * 在当前目录下创建文件夹。
     *
     * @param[name] 文件夹名称。
     * @return `true` 表示创建成功；`false` 表示创建失败。
     */
    suspend fun createFolder(name: String): Boolean {
        val folderName = name.trim()
        if (folderName.isBlank() || folderName.contains('/')) {
            toastManager.show("文件夹名称无效！", ToastType.ERROR)
            return false
        }

        val device = logicManager.getSelectedDevice() ?: run {
            toastManager.show("未选择设备！", ToastType.ERROR)
            return false
        }
        val parent = _currentPathFlow.value.trimEnd('/')
        val path = "$parent/$folderName"

        return try {
            logicManager.getSelectedExecutor().createFolder(device.getSN(), path)
            toastManager.show("创建成功：$path", ToastType.SUCCESS)
            refresh()
            true
        } catch (e: Exception) {
            toastManager.show("创建失败：${e.message ?: "未知错误"}", ToastType.ERROR)
            false
        }
    }

    /**
     * 删除文件或目录。
     *
     * @param[node] 目标节点。
     * @return `true` 表示删除成功；`false` 表示删除失败。
     */
    suspend fun deleteFile(node: FileNode): Boolean {
        val device = logicManager.getSelectedDevice() ?: run {
            toastManager.show("未选择设备！", ToastType.ERROR)
            return false
        }

        return try {
            logicManager.getSelectedExecutor().deleteFile(device.getSN(), node.path)
            if (_selectedNodeFlow.value?.path == node.path) {
                _selectedNodeFlow.value = null
            }
            toastManager.show("删除成功：${node.name}", ToastType.SUCCESS)
            refresh()
            true
        } catch (e: Exception) {
            toastManager.show("删除失败：${e.message ?: "未知错误"}", ToastType.ERROR)
            false
        }
    }

    /**
     * 重命名文件或目录。
     *
     * @param[node] 目标节点。
     * @param[newName] 新名称（仅文件名，不包含目录路径）。
     * @return `true` 表示重命名成功；`false` 表示重命名失败。
     */
    suspend fun renameFile(node: FileNode, newName: String): Boolean {
        val fileName = newName.trim()
        if (fileName.isBlank() || fileName.contains('/')) {
            toastManager.show("文件名称无效！", ToastType.ERROR)
            return false
        }

        val device = logicManager.getSelectedDevice() ?: run {
            toastManager.show("未选择设备！", ToastType.ERROR)
            return false
        }

        return try {
            logicManager.getSelectedExecutor().renameFile(device.getSN(), node.path, fileName)
            if (_selectedNodeFlow.value?.path == node.path) {
                _selectedNodeFlow.value = null
            }
            toastManager.show("重命名成功：${node.name} -> $fileName", ToastType.SUCCESS)
            refresh()
            true
        } catch (e: Exception) {
            toastManager.show("重命名失败：${e.message ?: "未知错误"}", ToastType.ERROR)
            false
        }
    }

    fun setUploaderLocalPath(path: String) {
        _uploaderLocalPathInputFlow.value = path
    }

    fun setUploaderRemotePath(path: String) {
        _uploaderRemotePathInputFlow.value = path
    }

    fun pushFileByUploader() {
        val localPath = uploaderLocalPathInputFlow.value
        val remotePath = uploaderRemotePathInputFlow.value
        if (localPath.isBlank() || !File(localPath).canRead()) {
            toastManager.show("本地路径无效或不可读！")
            return
        }

        if (remotePath.isBlank() || !remotePath.startsWith('/')) {
            toastManager.show("远程路径无效！")
            return
        }

        logicManager.savePathPushLocal(localPath)
        logicManager.savePathPushRemote(remotePath)

        val device = logicManager.getSelectedDevice() ?: return
        logicManager.pushFile(localPath, remotePath)
    }

    suspend fun openSymbolLink(link: FileNode): TaskInfo? {
        val device = logicManager.getSelectedDevice() ?: return null
        val target = logicManager.getSelectedExecutor().resolveSymbolLink(device.getSN(), link)
        if (target.getType() == FileNodeType.DIRECTORY) {
            navigateTo(target.path)
            return null
        }
        return null
        // return pullFile(target)
    }

    private fun updateHistoryState() {
        _canGoBackFlow.value = backStack.isNotEmpty()
        _canGoForwardFlow.value = forwardStack.isNotEmpty()
    }
}
