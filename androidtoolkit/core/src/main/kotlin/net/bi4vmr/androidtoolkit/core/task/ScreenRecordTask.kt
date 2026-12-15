package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBScreenRecordListener
import java.util.UUID

/**
 * 屏幕录制任务。
 *
 * 组合 ADB 录屏监听器与全局通用任务接口。每个屏幕（设备序列号 + 屏幕 ID）同一时刻仅能存在一个未结束的任务。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class ScreenRecordTask(

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 屏幕 ID 。
     */
    val displayID: String,

    /**
     * 本地文件路径。
     */
    val localPath: String
) : ADBScreenRecordListener(), TaskInfo {
    override val progressHint: StateFlow<String>
        get() = MutableStateFlow("")
    override val errorHint: StateFlow<String>
        get() = MutableStateFlow("")
    /**
     * 录制阶段。
     */
    enum class Phase {

        /** 正在录制。 */
        RECORDING,

        /** 录制已停止，正在保存文件。 */
        SAVING,

        /** 已结束。 */
        FINISHED
    }

    override val id: String = UUID.randomUUID().toString()

    override val title: String = "录屏：$sn [屏幕 $displayID]"

    override val detail: String = "$sn:$displayID -> $localPath"

    // 录制时长未知，进度固定为 NaN 。
    override val progress: StateFlow<Double> = MutableStateFlow(Double.NaN)

    private val _state: MutableStateFlow<TaskState> = MutableStateFlow(TaskState.INIT)
    override val state: StateFlow<TaskState> = _state

    private val _phase: MutableStateFlow<Phase> = MutableStateFlow(Phase.RECORDING)

    /**
     * 录制阶段。
     */
    val phase: StateFlow<Phase> = _phase

    private val _duration: MutableStateFlow<Int> = MutableStateFlow(0)

    /**
     * 已录制时长（秒）。
     */
    val duration: StateFlow<Int> = _duration

    /**
     * 执行任务的协程，由任务管理者设置。
     */
    @Volatile
    internal var job: Job? = null


    override fun onStart() {
        _state.value = TaskState.RUNNING
    }

    override fun onProgress(duration: Int) {
        _duration.value = duration
    }

    override fun onEnd(stopByUser: Boolean) {
        _phase.value = Phase.SAVING
    }

    override fun updateState(state: TaskState) {
        TODO("Not yet implemented")
    }

    override fun updateErrorHint(message: String) {
        TODO("Not yet implemented")
    }
    /**
     * 停止录制并保存文件。
     */
    fun stop() {
        if (_state.value.isFinished()) return
        if (_phase.value == Phase.RECORDING) {
            _phase.value = Phase.SAVING
        }
        notifyStop()
    }

    /**
     * 录屏任务的“取消”即停止录制，已录制的内容仍会被保存。
     */
    override fun cancel() = stop()

    internal fun markRunning() {
        if (_state.value == TaskState.INIT) {
            _state.value = TaskState.RUNNING
        }
    }

    internal fun markSuccess() {
        _phase.value = Phase.FINISHED
        _state.value = TaskState.SUCCESS
    }

    internal fun markFailed(message: String) {
        _phase.value = Phase.FINISHED
        _state.value = TaskState.FAILED
    }

    internal fun markCancelled() {
        _phase.value = Phase.FINISHED
        _state.value = TaskState.CANCELED
    }
}
