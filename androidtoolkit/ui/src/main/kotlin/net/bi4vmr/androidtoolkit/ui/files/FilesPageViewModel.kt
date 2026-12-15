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
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import java.io.File

/**
 * ViewModel：文件管理页面。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class FilesPageViewModel(
    globalStateManager: GlobalStateManager
) : ViewModel() {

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
        val target = normalize(path, _currentPathFlow.value)
        if (target == _currentPathFlow.value) {
            refresh()
            return
        }
        backStack.addLast(_currentPathFlow.value)
        forwardStack.clear()
        _currentPathFlow.value = target
        updateHistoryState()
    }

    /**
     * 进入上级目录。
     */
    fun goUp() {
        if (_currentPathFlow.value != ROOT) {
            navigateTo("..")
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

    suspend fun getPathPushLocal() = logicManager.getPathPushLocal()

    suspend fun getPathPushRemote() = logicManager.getPathPushRemote()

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

        // val target = selectedNodeFlow.value ?: return
        // val targetDir = if (!target.endsWith('/')) "$target/" else target
        pushFile(localPath, remotePath)
    }

    suspend fun openSymbolLink(link: FileNode): TaskInfo? {
        val device = logicManager.getSelectedDevice() ?: return null
        val target = logicManager.getSelectedExecutor().resolveSymbolLink(device.getSN(), link)
        if (target.getType() == FileNodeType.DIRECTORY) {
            navigateTo(target.path)
            return null
        }
        return pullFile(target)
    }

    /**
     * 新建文件下载任务。
     *
     * @return 任务实例；未选择设备时返回 `null` 。
     */
    suspend fun pullFile(file: FileNode): TaskInfo? {
        val device = logicManager.getSelectedDevice() ?: return null
        val localFile = File(logicManager.getOutputPath(), file.name)
        return logicManager.pullFile(device.getSN(), file.path, localFile.absolutePath).also { logicManager.setForegroundTask(it) }
    }

    /**
     * 新建文件上传任务。
     *
     * @return 任务实例；未选择设备时返回 `null` 。
     */
    fun pushFile(localPath: String, remoteDir: String): TaskInfo? {
        val device = logicManager.getSelectedDevice() ?: return null
        return logicManager.pushFile(device.getSN(), localPath, remoteDir).also { logicManager.setForegroundTask(it) }
    }

    private fun updateHistoryState() {
        _canGoBackFlow.value = backStack.isNotEmpty()
        _canGoForwardFlow.value = forwardStack.isNotEmpty()
    }


    companion object {

        const val ROOT = "/"

        /**
         * 规范化路径：解析 `.` 、 `..` 与重复的分隔符。
         */
        fun normalize(path: String, base: String): String {
            val raw = path.trim()
            val full = if (raw.startsWith("/")) raw else "$base/$raw"
            val segments = ArrayDeque<String>()
            full.split("/").forEach { seg ->
                when (seg) {
                    "", "." -> {}
                    ".." -> segments.removeLastOrNull()
                    else -> segments.addLast(seg)
                }
            }
            return "/" + segments.joinToString("/")
        }
    }
}
