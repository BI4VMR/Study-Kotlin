@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.tool.kotlin.common.format.data.DataSizeUtil
import net.bi4vmr.tool.kotlin.common.format.general.NumberUtil
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFileTransferListener
import java.util.*
import kotlin.uuid.ExperimentalUuidApi

/**
 * 任务：文件传输。
 *
 * 组合 ADB 目录传输监听器与全局通用任务接口，记录任务状态。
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
     * 设备序列号。
     */
    val sn: String,

    /**
     * 远程路径。
     */
    val remotePath: String,

    /**
     * 本地路径。
     */
    val localPath: String
) : ADBFileTransferListener(), TaskInfo {

    override val title: String = when (direction) {
        TransferDirection.PULL -> "下载"
        TransferDirection.PUSH -> "上传"
    }

    override val detail: String = when (direction) {
        TransferDirection.PULL -> "$sn:$remotePath -> $localPath"
        TransferDirection.PUSH -> "$localPath -> $sn:$remotePath"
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
    var totalSize: Long = 0

    /**
     * 已传输数据量（字节）。
     */
    var transferredSize: Long = 0

    /**
     * 进度（[0, 1] 之间）。
     */
    var progressValue: Float = 0F


    override fun onStart(size: Long) {
        totalSize = size
        _state.value = TaskState.RUNNING
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun onProgress(size: Long, progress: Float) {
        _progress.value = progress
        progressValue = progress
        transferredSize = size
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
        val transferredText = DataSizeUtil.formatBytes(transferredSize.toDouble(), stripTrailingZeros = true)
        val totalText = DataSizeUtil.formatBytes(totalSize.toDouble(), stripTrailingZeros = true)
        _progressHint.value = "$transferredText / $totalText"
    }

    /**
     * 更新辅助进度文本。
     *
     * 格式：`<百分比>`。
     */
    private fun updateProgressAuxHint() {
        if (progressValue in 0F..1F) {
            val percent = (progressValue * 100)
            val percentText = String.format(Locale.US, "%.2f", percent)
            val trimmed = NumberUtil.trimTrailingZeros(percentText)
            _progressAuxHint.value = "$trimmed %"
        } else {
            _progressAuxHint.value = "- %"
        }
    }
}
