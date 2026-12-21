@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import net.bi4vmr.androidtoolkit.res.Res
import net.bi4vmr.androidtoolkit.res.files_task_detail_local
import net.bi4vmr.androidtoolkit.res.files_task_detail_remote
import net.bi4vmr.androidtoolkit.res.files_task_title_pull_file
import net.bi4vmr.androidtoolkit.res.files_task_title_push_file
import net.bi4vmr.tool.kotlin.common.format.data.DataSizeUtil
import net.bi4vmr.tool.kotlin.common.format.general.NumberUtil
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFileTransferListener
import org.jetbrains.compose.resources.getString
import kotlin.uuid.ExperimentalUuidApi

/**
 * 任务：文件传输。
 *
 * 组合 ADB 文件传输监听器与全局通用任务接口，记录任务状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class FileTransferTask(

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
) : ADBFileTransferListener(), TaskInfo {

    override val title: String = runBlocking {
        when (direction) {
            TransferDirection.PULL -> getString(Res.string.files_task_title_pull_file)
            TransferDirection.PUSH -> getString(Res.string.files_task_title_push_file)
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
     * 文件总大小（字节）。
     */
    private var totalSize: Long = 0

    /**
     * 已传输数据量（字节）。
     */
    private var transferredSize: Long = 0


    override fun onStart(size: Long) {
        totalSize = size
        _state.value = TaskState.RUNNING
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun onProgress(transferredSize: Long, progress: Float) {
        this@FileTransferTask.transferredSize = transferredSize
        _progress.value = progress
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun updateState(state: TaskState) {
        _state.value = state
    }

    override fun updateErrorHint(message: String) {
        _errorHint.value = message
    }

    override fun cancel() {
        if (_state.value.isFinished()) return

        notifyCancel()
    }

    /**
     * 更新主要进度文本。
     *
     * 格式：`<已传输数据量> / <总数据量>`。
     */
    private fun updateProgressHint() {
        val transferredText = DataSizeUtil.formatBytes(transferredSize.toDouble(), dropTrailingZeros = false)
        val totalText = DataSizeUtil.formatBytes(totalSize.toDouble(), dropTrailingZeros = false)
        _progressHint.value = "$transferredText / $totalText"
    }

    /**
     * 更新辅助进度文本。
     *
     * 格式：`<百分比>`。
     */
    private fun updateProgressAuxHint() {
        _progressAuxHint.value = NumberUtil.formatProgress(progress.value)
    }
}
