@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFileTransferListener
import kotlin.uuid.ExperimentalUuidApi

/**
 * 文件传输任务。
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


    override fun onStart(size: Long) {
        totalSize = size
        _state.value = TaskState.RUNNING
    }

    override fun onProgress(size: Long, progress: Float) {
        // transferredSize = size
        _progress.value = progress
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

    internal fun markRunning() {
        if (_state.value == TaskState.INIT) {
            _state.value = TaskState.RUNNING
        }
    }

    internal fun markSuccess() {
        _progress.value = 1.0F
        _state.value = TaskState.SUCCESS
    }

    internal fun markFailed(message: String) {
        _state.value = if (isCancelled()) TaskState.CANCELED else TaskState.FAILED
    }

    internal fun markCancelled() {
        _state.value = TaskState.CANCELED
    }
}
