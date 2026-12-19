package net.bi4vmr.tool.kotlin.external.adb.common.callback

/**
 * ADB 目录传输监听器。
 *
 * 该监听器事件通知线程与方法调用线程一致，若需要在 UI 中展示进度，需注意线程切换。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
abstract class ADBFolderTransferListener {

    // 任务取消标志位
    @Volatile
    private var cancelled: Boolean = false

    // 取消任务回调，由文件传输方法内部设置。
    private var cancelNotifier: Runnable? = null


    /**
     * 事件：传输开始。
     *
     * @param[total] 文件数量。
     * @param[files] 文件路径列表。
     */
    open fun onStart(total: Int, files: List<String>) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：传输进度更新。
     *
     * @param[index] 当前正在处理的文件序号（从 0 开始）。
     * @param[progress] 进度（比例）。值域：`[0, 1]`；如果文件大小获取失败，则为 `NaN`。
     */
    open fun onProgress(index: Int, progress: Float) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：传输结束。
     */
    open fun onEnd() {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：单个文件传输开始。
     *
     * @param[index] 文件序号。
     * @param[path] 当前文件路径。
     * @param[size] 当前文件大小（字节）。
     */
    open fun onFileStart(index: Int, path: String, size: Long) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：单个文件传输进度更新。
     *
     * @param[index] 文件序号。
     * @param[transferredSize] 已传输数据量（字节）。
     * @param[progress] 进度（比例）。值域：`[0, 1]`；如果文件大小获取失败，则为 `NaN`。
     */
    open fun onFileProgress(index: Int, transferredSize: Long, progress: Float) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：单个文件传输结束。
     *
     * @param[index] 文件序号。
     */
    open fun onFileEnd(index: Int) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 取消传输任务。
     */
    fun notifyCancel() {
        val notifier = synchronized(this) {
            cancelled = true
            cancelNotifier
        }

        notifier?.run()
    }

    /**
     * 是否已发出取消指令。
     *
     * @return `true` 表示任务已取消；`false` 表示未取消。
     */
    fun isCancelled(): Boolean = cancelled

    /**
     * 设置取消指令监听器。
     *
     * 仅供文件传输方法内部使用，用户无需调用。
     */
    fun setCancelNotifier(cancelNotifier: Runnable) {
        val hasCancelled = synchronized(this) {
            this.cancelNotifier = cancelNotifier
            cancelled
        }

        // 注册时立即回调，防止用户先设置取消任务才开始导致无法取消。
        if (hasCancelled) {
            cancelNotifier.run()
        }
    }
}
