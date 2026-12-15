package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.StateFlow

/**
 * 任务信息。
 */
sealed interface TaskInfo {

    /**
     * ID。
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
     * 当前状态。
     */
    val state: StateFlow<TaskState>

    /**
     * 当前进度。
     *
     * 比值，应当在 `[0, 1]` 之间；其他数值视为无进度任务。
     */
    val progress: StateFlow<Double>

    /**
     * 进度提示。
     *
     * 不同类型任务可以显示各自的进度提示，例如：`已完成 1/10`、`已下载 100 MB` 等。
     */
    val progressHint: StateFlow<String>

    /**
     * 错误提示。
     */
    val errorHint: StateFlow<String>


    /**
     * 更新任务状态。
     *
     * @param[state] 状态。
     */
    fun updateState(state: TaskState)

    /**
     * 更新错误提示。
     *
     * @param[message] 提示文本。
     */
    fun updateErrorHint(message: String)

    /**
     * 取消任务。
     */
    fun cancel()
}
