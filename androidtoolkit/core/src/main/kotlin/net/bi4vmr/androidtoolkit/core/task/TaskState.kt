package net.bi4vmr.androidtoolkit.core.task

/**
 * 任务状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class TaskState {

    /**
     * 初始化。
     */
    INIT,

    /**
     * 正在运行。
     */
    RUNNING,

    /**
     * 任务成功。
     */
    SUCCESS,

    /**
     * 任务失败。
     */
    FAILED,

    /**
     * 任务取消。
     */
    CANCELED;
}


/**
 * 判断任务是否结束。
 *
 * @return `true` 表示任务已结束；`false` 表示任务未结束。
 */
fun TaskState.isFinished(): Boolean =
    this == TaskState.SUCCESS || this == TaskState.FAILED || this == TaskState.CANCELED
