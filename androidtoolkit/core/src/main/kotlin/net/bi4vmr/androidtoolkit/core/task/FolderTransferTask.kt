@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import net.bi4vmr.androidtoolkit.res.*
import net.bi4vmr.tool.kotlin.common.format.general.NumberUtil
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFolderTransferListener
import org.jetbrains.compose.resources.getString
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.uuid.ExperimentalUuidApi

/**
 * 任务：目录传输。
 *
 * 组合 ADB 目录传输监听器与全局通用任务接口，记录任务状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class FolderTransferTask(

    /**
     * 传输方向。
     */
    val direction: TransferDirection,

    /**
     * 执行器名称。
     */
    val executorName: String,

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 设备侧路径。
     */
    val remotePath: String,

    /**
     * 本地侧路径。
     */
    val localPath: String
) : ADBFolderTransferListener(), TaskInfo {

    override val title: String = runBlocking {
        when (direction) {
            TransferDirection.PULL -> getString(Res.string.files_task_title_pull_folder)
            TransferDirection.PUSH -> getString(Res.string.files_task_title_push_folder)
        }
    }

    override val detail: String = runBlocking {
        val lines: MutableList<String> = mutableListOf()
        lines.add("$executorName | $sn")
        val remoteLabel = getString(Res.string.files_task_detail_remote)
        lines.add("$remoteLabel $remotePath")
        val localLabel = getString(Res.string.files_task_detail_local)
        lines.add("$localLabel $localPath")

        lines.joinToString("\n")
    }

    private val _state: MutableStateFlow<TaskState> = MutableStateFlow(TaskState.INIT)

    override val state: StateFlow<TaskState> = _state

    private val _progress: MutableStateFlow<Float> = MutableStateFlow(0F)

    override val progress: StateFlow<Float> = _progress

    private val _progressHint: MutableStateFlow<String> = MutableStateFlow("")

    override val progressHint: StateFlow<String> = _progressHint

    private val _progressAuxHint: MutableStateFlow<String> = MutableStateFlow("")

    override val progressAuxHint: StateFlow<String> = _progressAuxHint

    private val _errorHint: MutableStateFlow<String> = MutableStateFlow("")

    override val errorHint: StateFlow<String> = _errorHint

    /**
     * 文件数量。
     */
    private var totalCount: Int = 0

    /**
     * 已传输数量。
     */
    private var transferredCount: Int = 0

    /**
     * Flow：文件列表（内部）。
     *
     * @see[fileStates]
     */
    private val _fileStates: MutableStateFlow<List<FileState>> = MutableStateFlow(emptyList())

    /**
     * Flow：文件列表。
     */
    val fileStates: StateFlow<List<FileState>> = _fileStates

    /**
     * 任务是否已取消。
     *
     * 文件进度回调和取消操作是异步的，因此需要该变量标记取消状态，防止取消后进度更新回调误改文件状态。
     */
    private val canceled: AtomicBoolean = AtomicBoolean(false)


    override fun onStart(total: Int, files: List<String>) {
        totalCount = total
        _fileStates.value = files.map { path -> FileState(path = path) }
        _state.value = TaskState.RUNNING
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun onProgress(index: Int, progress: Float) {
        transferredCount = index + 1
        _progress.value = progress
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun onFileStart(index: Int, path: String, size: Long) {
        _fileStates.update { list ->
            val old = list[index]
            val new = old.copy(size = size, state = TaskState.RUNNING)
            list.toMutableList().apply { this[index] = new }
        }
    }

    override fun onFileProgress(index: Int, transferredSize: Long, progress: Float) {
        if (canceled.get()) return

        _fileStates.update { list ->
            val old = list[index]
            val new = old.copy(transferredSize = transferredSize, progress = progress)
            list.toMutableList().apply { this[index] = new }
        }
    }

    override fun onFileEnd(index: Int) {
        _fileStates.update { list ->
            val old = list[index]
            val new = old.copy(state = TaskState.SUCCESS)
            list.toMutableList().apply { this[index] = new }
        }
    }

    override fun updateState(state: TaskState) {
        _state.value = state
    }

    override fun updateErrorHint(message: String) {
        _errorHint.value = message
    }

    override fun cancel() {
        if (_state.value.isFinished()) return

        // 标志位置位
        canceled.set(true)
        // 为当前正在操作的文件设置取消状态
        if (transferredCount != 0) {
            val current = transferredCount - 1
            _fileStates.update { list ->
                val old = list[current]
                val new = old.copy(state = TaskState.CANCELED)
                list.toMutableList().apply { this[current] = new }
            }
        }
        // 向业务组件发出取消通知
        notifyCancel()
    }

    /**
     * 更新主要进度文本。
     *
     * 格式：`<已传输文件数> / <总文件数>`。
     */
    private fun updateProgressHint() {
        _progressHint.value = "$transferredCount / $totalCount"
    }

    /**
     * 更新辅助进度文本。
     *
     * 格式：`<百分比>`。
     */
    private fun updateProgressAuxHint() {
        _progressAuxHint.value = NumberUtil.formatProgress(progress.value)
    }


    /**
     * 单个文件节点。
     */
    data class FileState(

        /**
         * 文件路径。
         */
        val path: String,

        /**
         * 文件大小（字节）
         *
         * 特殊值 `-1` 表示无法获取。
         */
        val size: Long = -1L,

        /**
         * 已传输数据量（字节）。
         */
        val transferredSize: Long = 0L,

        /**
         * 传输进度（比值）。
         *
         * 值域：`[0, 1]`；如果文件大小获取失败，则为 `NaN`。
         */
        val progress: Float = 0F,

        /**
         * 状态。
         */
        val state: TaskState = TaskState.INIT
    )
}
