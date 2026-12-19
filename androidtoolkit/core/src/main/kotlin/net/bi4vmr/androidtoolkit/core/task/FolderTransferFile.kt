package net.bi4vmr.androidtoolkit.core.task

/**
 * 目录传输任务中的单个文件节点。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
data class FolderTransferFile(

    /**
     * 文件路径。
     *
     * 上传任务为本地路径，下载任务为设备侧路径。
     */
    val path: String,

    /**
     * 文件大小（字节），未知时为 `-1`。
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
     * 文件传输状态。
     */
    val state: TaskState = TaskState.INIT
)
