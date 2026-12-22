@file:OptIn(ExperimentalCoroutinesApi::class)

package net.bi4vmr.androidtoolkit.ui.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.component.ToastManager
import net.bi4vmr.tool.java.common.base.file.FilePathUtil
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode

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
                        emit(emptyList())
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
                started = SharingStarted.WhileSubscribed(5000),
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

        _currentFolderFlow.value = path
        backStack.addLast(path)
        forwardStack.clear()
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
     * 选中文件节点。
     *
     * @param[node] 文件节点。空值表示清除选中状态。
     */
    fun selectNode(node: FileNode?) {
        _selectedNodeFlow.value = node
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
}
