package net.bi4vmr.tool.kotlin.external.adb.common.callback

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * ADB 录屏监听器。
 *
 * [onProgress] 由独立的计时线程回调，其他事件的通知线程与方法调用线程一致。若需要在 UI 中展示进度，需注意线程切换。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
abstract class ADBScreenRecordListener {

    // 停止标志位
    @Volatile
    private var stopped: Boolean = false

    // 取消任务回调，由录屏方法内部设置。
    private var stopNotifier: (() -> Unit)? = null


    // 计时器，录制期间每秒回调一次 onProgress()。
    private var timer: ScheduledExecutorService? = null

    /**
     * 开始本地计时。仅供录屏方法内部使用。
     */
    internal fun startTimer() {
        val startTime = System.currentTimeMillis()
        val executor = Executors.newSingleThreadScheduledExecutor { r ->
            Thread(r, "ADBScreenRecordTimer").apply { isDaemon = true }
        }
        executor.scheduleAtFixedRate({
            onProgress((System.currentTimeMillis() - startTime) / 1000)
        }, 1, 1, TimeUnit.SECONDS)
        synchronized(this) { timer = executor }
    }

    /**
     * 停止本地计时。仅供录屏方法内部使用。
     */
    internal fun stopTimer() {
        synchronized(this) {
            timer?.shutdownNow()
            timer = null
        }
    }


    /**
     * 事件：录制开始。
     */
    open fun onStart() {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：录制时长更新。
     *
     * @param[duration] 已录制的时长（单位：秒）。
     */
    open fun onProgress(duration: Long) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：录制结束。
     *
     * @param[stopByUser] `true` 表示由用户调用 [notifyStop] 停止；`false` 表示录制进程自行结束（例如：达到系统时间限制）。
     */
    open fun onEnd(stopByUser: Boolean) {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 事件：文件已保存至 PC。
     */
    open fun onSaved() {
        // 默认不作任何操作，子类可根据需要重写。
    }

    /**
     * 停止录制。
     */
    fun notifyStop() {
        val notifier = synchronized(this) {
            stopped = true
            stopNotifier
        }

        notifier?.invoke()
    }

    /**
     * 是否已发出停止指令。
     */
    fun isStopped(): Boolean = stopped

    /**
     * 设置停止指令监听器。
     *
     * 仅供录屏方法内部使用，用户无需调用。
     */
    fun setStopNotifier(stopNotifier: () -> Unit) {
        val hasStopped = synchronized(this) {
            this.stopNotifier = stopNotifier
            stopped
        }

        // 注册时立即回调，防止用户先发出停止指令才开始录制导致无法停止。
        if (hasStopped) {
            stopNotifier.invoke()
        }
    }
}
