package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFileTransferListener
import java.util.UUID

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
    val direction: Direction,

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 设备端路径。
     */
    val remotePath: String,

    /**
     * 本地路径。
     */
    val localPath: String
) : ADBFileTransferListener(), TaskInfo {
    override val progressHint: StateFlow<String>
        get() = MutableStateFlow("")
    override val errorHint: StateFlow<String>
        get() = MutableStateFlow("")
    /**
     * 传输方向。
     */
    enum class Direction {

        /** 设备 -> 本地。 */
        PULL,

        /** 本地 -> 设备。 */
        PUSH
    }

    override val id: String = UUID.randomUUID().toString()

    override val title: String = when (direction) {
        Direction.PULL -> "下载：${remotePath.substringAfterLast('/')}"
        Direction.PUSH -> "上传：${localPath.substringAfterLast('/').substringAfterLast('\\')}"
    }

    override val detail: String = when (direction) {
        Direction.PULL -> "$sn:$remotePath -> $localPath"
        Direction.PUSH -> "$localPath -> $sn:$remotePath"
    }

    private val _progress: MutableStateFlow<Double> = MutableStateFlow(0.0)
    override val progress: StateFlow<Double> = _progress

    private val _state: MutableStateFlow<TaskState> = MutableStateFlow(TaskState.INIT)
    override val state: StateFlow<TaskState> = _state

    private val _totalSize: MutableStateFlow<Long> = MutableStateFlow(-1L)

    /**
     * 文件总大小（字节），未知时为 `-1` 。
     */
    val totalSize: StateFlow<Long> = _totalSize

    private val _transferredSize: MutableStateFlow<Long> = MutableStateFlow(0L)

    /**
     * 已传输数据量（字节）。
     */
    val transferredSize: StateFlow<Long> = _transferredSize

    /**
     * 执行任务的协程，由任务管理者设置。
     */
    @Volatile
    internal var job: Job? = null


    override fun onStart(size: Long) {
        _totalSize.value = size
        _state.value = TaskState.RUNNING
    }

    override fun onProgress(size: Long, progress: Double) {
        _transferredSize.value = size
        _progress.value = progress
    }

    override fun onEnd() {
        // 结束状态由任务管理者根据执行结果设置，此处不处理。
    }

    override fun cancel() {
        if (_state.value.isFinished()) return
        notifyCancel()
        job?.cancel()
    }

    internal fun markRunning() {
        if (_state.value == TaskState.INIT) {
            _state.value = TaskState.RUNNING
        }
    }

    internal fun markSuccess() {
        _progress.value = 1.0
        _state.value = TaskState.SUCCESS
    }

    internal fun markFailed(message: String) {
        _state.value = if (isCancelled()) TaskState.CANCELED else TaskState.FAILED
    }

    internal fun markCancelled() {
        _state.value = TaskState.CANCELED
    }
}
