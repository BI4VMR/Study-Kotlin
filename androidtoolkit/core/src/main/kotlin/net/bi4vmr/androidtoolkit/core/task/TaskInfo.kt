package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.StateFlow

/**
 * 任务信息。
 */
sealed interface TaskInfo {

    /**
     * 任务唯一标识。
     */
    val id: String

    /**
     * 任务标题。
     */
    val title: String

    /**
     * 任务描述。
     */
    val detail: String

    /**
     * 当前进度。
     *
     * 比值，应当在 `[0, 1]` 之间；无法获取总量时为 `NaN` 。
     */
    val progress: StateFlow<Double>

    /**
     * 当前状态。
     */
    val state: StateFlow<TaskState>

    /**
     * 取消任务。
     */
    fun cancel()
}

/**
 * 任务状态。
 */
sealed interface TaskState {

    /** 等待开始。 */
    data object Pending : TaskState

    /** 正在执行。 */
    data object Running : TaskState

    /** 执行成功。 */
    data object Success : TaskState

    /** 已取消。 */
    data object Cancelled : TaskState

    /** 执行失败。 */
    data class Failed(val message: String) : TaskState

    /**
     * 是否已结束。
     */
    val isFinished: Boolean
        get() = (this is Success || this is Cancelled || this is Failed)
}
