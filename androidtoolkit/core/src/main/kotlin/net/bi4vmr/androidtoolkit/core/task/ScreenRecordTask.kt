package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.androidtoolkit.core.model.ADBExecutor
import net.bi4vmr.tool.kotlin.common.format.general.NumberUtil
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBScreenRecordListener

/**
 * 屏幕录制任务。
 *
 * 组合 ADB 屏幕录制监听器与全局通用任务接口，记录任务状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class ScreenRecordTask(

    /**
     * 执行器。
     */
    val executor: ADBExecutor,

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 屏幕 ID。
     */
    val displayID: String
) : ADBScreenRecordListener(), TaskInfo {

    override val title: String = "屏幕录制"

    override val detail: String = "${executor.getID()} | $sn | $displayID"

    private val _state: MutableStateFlow<TaskState> = MutableStateFlow(TaskState.INIT)

    override val state: StateFlow<TaskState> = _state

    // 录制开始后需要用户手动终止，因此没有具体的进度。
    override val progress: StateFlow<Float> = MutableStateFlow(Float.NaN)

    private val _progressAuxHint: MutableStateFlow<String> = MutableStateFlow("")

    override val progressAuxHint: StateFlow<String> = _progressAuxHint

    private val _errorHint: MutableStateFlow<String> = MutableStateFlow("")

    override val errorHint: StateFlow<String> = _errorHint

    // 已录制时长（秒）。
    private val _duration: MutableStateFlow<Int> = MutableStateFlow(0)

    /**
     * 已录制时长（秒）。
     */
    val duration: StateFlow<Int> = _duration


    override fun onStart() {
        _state.value = TaskState.RUNNING
        updateProgressAuxHint()
    }

    override fun onProgress(duration: Int) {
        _duration.value = duration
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

        notifyStop()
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
