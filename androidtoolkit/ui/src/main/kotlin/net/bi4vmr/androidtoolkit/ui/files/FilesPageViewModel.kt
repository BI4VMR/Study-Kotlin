@file:OptIn(ExperimentalCoroutinesApi::class)

package net.bi4vmr.androidtoolkit.ui.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.component.ToastManager
import net.bi4vmr.androidtoolkit.ui.component.ToastType
import net.bi4vmr.tool.java.common.base.file.FilePathUtil
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.exceptions.ADBException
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

    companion object {
        const val ROOT = FilePathUtil.PATH_ROOT_UNIX
    }

    private val logicManager: LogicManager = globalStateManager.logicManager

    private val toastManager: ToastManager = globalStateManager.toastManager

    /**
     * Flow：内容列表状态（内部）。
     *
     * @see[listStateFlow]
     */
    private val _listStateFlow: MutableStateFlow<ListState> = MutableStateFlow(ListState.LOADING)

    /**
     * Flow：内容列表状态。
     */
    val listStateFlow: StateFlow<ListState> = _listStateFlow

    /**
     * 内容列表异常信息。
     *
     * 该变量将在 [listStateFlow] 为 [ListState.ERROR] 前被更新，外部可读取以了解错误详情。
     */
    var listErrorInfo: Throwable? = null
        private set

    /**
     * Flow：当前目录（内部）。
     *
     * @see[currentFolderFlow]
     */
    private val _currentFolderFlow: MutableStateFlow<String> = MutableStateFlow(ROOT)

    /**
     * Flow：当前目录。
     */
    val currentFolderFlow: StateFlow<String> = _currentFolderFlow

    /**
     * Flow：内容列表刷新触发器。
     */
    private val folderContentRefreshTrigger = MutableStateFlow(0)

    /**
     * Flow：当前目录的内容列表。
     */
    val folderContentFlow: StateFlow<List<FileNode>> =
        combine(
            logicManager.selectedDeviceFlow,
            currentFolderFlow,
            folderContentRefreshTrigger
        ) { device, path, _ -> device to path }
            .flatMapLatest { (device, path) ->
                flow {
                    if (device == null) {
                        listErrorInfo = ADBException(message = "设备已离线")
                        _listStateFlow.value = ListState.ERROR
                        return@flow
                    }

                    listErrorInfo = null
                    _listStateFlow.value = ListState.LOADING
                    runCatching {
                        val files = logicManager.getSelectedExecutor().listFiles(device.getSN(), path)
                        emit(files)
                    }
                        .onSuccess {
                            _listStateFlow.value = ListState.SUCCESS
                        }
                        .onFailure {
                            listErrorInfo = it
                            _listStateFlow.value = ListState.ERROR
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                /*
                 * 列表仅在成功状态才会订阅本 Flow，因此必须使用无条件运行。如果采用按需运行，会出现“下游等待成功才订阅 -> 上游等待订阅才
                 * 请求”的循环依赖。
                 */
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    /**
     * 双端队列：路径记录 - 后退动作。
     */
    private val backStack: ArrayDeque<String> = ArrayDeque()

    /**
     * 双端队列：路径记录 - 前进动作。
     */
    private val forwardStack: ArrayDeque<String> = ArrayDeque()

    /**
     * Flow：导航功能状态（内部）。
     *
     * @see[navigationStateFlow]
     */
    private val _navigationStateFlow: MutableStateFlow<NavigationState> = MutableStateFlow(NavigationState.INIT)

    /**
     * Flow：导航功能状态。
     */
    val navigationStateFlow: StateFlow<NavigationState> = _navigationStateFlow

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

    /**
     * Flow：窗口状态 - 文件下载确认（内部）。
     *
     * @see[filePullDialogStateFlow]
     */
    private val _filePullDialogStateFlow: MutableStateFlow<FileNode?> = MutableStateFlow(null)

    /**
     * Flow：窗口状态 - 文件下载确认。
     *
     * 内容非空表示需要弹窗询问用户是否下载该文件；内容为空表示关闭窗口。
     */
    val filePullDialogStateFlow: StateFlow<FileNode?> = _filePullDialogStateFlow

    /**
     * Flow：窗口状态 - 符号链接解析（内部）。
     *
     * @see[linkResolveDialogStateFlow]
     */
    private val _linkResolveDialogStateFlow: MutableStateFlow<FileNode?> = MutableStateFlow(null)

    /**
     * Flow：窗口状态 - 符号链接解析。
     *
     * 内容非空表示需要弹窗显示解析进度与结果；内容为空表示关闭窗口。
     */
    val linkResolveDialogStateFlow: StateFlow<FileNode?> = _linkResolveDialogStateFlow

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

        // 切换设备后重置文件浏览器
        viewModelScope.launch {
            logicManager.selectedDeviceFlow.collect {
                _currentFolderFlow.value = ROOT
                backStack.clear()
                forwardStack.clear()
                updateNavigationState()
            }
        }
    }


    /*
     * ----- 目录导航 -----
     */

    /**
     * 刷新当前目录内容列表。
     */
    fun refreshFolderContent() {
        folderContentRefreshTrigger.update { it + 1 }
    }

    /**
     * 跳转至指定目录。
     *
     * @param[path] 目标路径。
     */
    fun goToPath(path: String) {
        if (path == _currentFolderFlow.value) {
            refreshFolderContent()
            return
        }

        backStack.addLast(_currentFolderFlow.value)
        forwardStack.clear()

        _currentFolderFlow.value = path

        updateNavigationState()
    }

    /**
     * 进入父级目录。
     */
    fun goUp() {
        val parent = FilePathUtil.getParent(_currentFolderFlow.value) ?: ROOT
        goToPath(parent)
    }

    /**
     * 进入初始目录。
     */
    fun goHome() {
        if (_currentFolderFlow.value != ROOT) {
            goToPath(ROOT)
        }
    }

    /**
     * 后退。
     */
    fun goBack() {
        val prev = backStack.removeLastOrNull() ?: return

        forwardStack.addLast(_currentFolderFlow.value)
        _currentFolderFlow.value = prev

        updateNavigationState()
    }

    /**
     * 前进。
     */
    fun goForward() {
        val next = forwardStack.removeLastOrNull() ?: return

        backStack.addLast(_currentFolderFlow.value)
        _currentFolderFlow.value = next

        updateNavigationState()
    }

    /**
     * 进入文件节点。
     *
     * @param[node] 文件节点。
     */
    fun goToNode(node: FileNode) {
        when (node.getType()) {
            FileNodeType.DIRECTORY -> {
                /* 目录：直接进入 */
                goToPath(node.path)
            }
            FileNodeType.FILE -> {
                /* 文件：询问用户是否下载 */
                _filePullDialogStateFlow.value = node
            }
            FileNodeType.LINK -> {
                /* 符号链接：在弹窗中解析类型，由用户选择行为。 */
                _linkResolveDialogStateFlow.value = node
            }
            else -> {
                /* 其他类型：不支持任何操作 */
                toastManager.show("不支持的文件类型：${node.getType()}")
            }
        }
    }

    /**
     * 选中文件节点。
     *
     * @param[node] 文件节点。空值表示清除选中状态。
     */
    fun selectNode(node: FileNode?) {
        _selectedNodeFlow.value = node
    }

    suspend fun resolveSymbolLink(node: FileNode): FileNode {
        val executor = logicManager.getSelectedExecutor()
        val sn = logicManager.getSelectedDevice()?.getSN() ?: throw ADBException(message = "未选择设备")
        return executor.resolveSymbolLink(sn, node)
    }

    /**
     * 更新导航相关功能状态。
     */
    private fun updateNavigationState() {
        _navigationStateFlow.value = NavigationState(
            canBack = backStack.isNotEmpty(),
            canForward = forwardStack.isNotEmpty(),
            canUp = currentFolderFlow.value != ROOT
        )
    }


    fun pullNode(node: FileNode, local: String = "") {
        val executor = logicManager.getSelectedExecutor()
        val sn = logicManager.getSelectedDevice()?.getSN() ?: return
        logicManager.pullFileNode(executor, sn, node, local)
    }

    fun closeFilePullDialog() {
        _filePullDialogStateFlow.value = null
    }

    fun closeLinkResolveDialog() {
        _linkResolveDialogStateFlow.value = null
    }


    /*
     * ----- 文件上传工具 -----
     */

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

        val executor = logicManager.getSelectedExecutor()
        val device = logicManager.getSelectedDevice() ?: return
        logicManager.pushFile(executor, device.getSN(), localPath, remotePath)
    }


    /*
     * ----- 暂未接入的功能 -----
     */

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
        val parent = currentFolderFlow.value.trimEnd('/')
        val path = "$parent/$folderName"

        return try {
            logicManager.getSelectedExecutor().createFolder(device.getSN(), path)
            toastManager.show("创建成功：$path", ToastType.SUCCESS)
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
            true
        } catch (e: Exception) {
            toastManager.show("重命名失败：${e.message ?: "未知错误"}", ToastType.ERROR)
            false
        }
    }
}
