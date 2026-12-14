package net.bi4vmr.tool.kotlin.external.adb.common.enums

/**
 * ADB 错误消息。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class ADBErrors(

    /**
     * 编码。
     */
    val code: Int,

    /**
     * 消息。
     *
     * 内置提示消息，若调用者需要自定义消息或支持多语言，可根据 [code] 区分错误类型，不使用本字段内容。
     */
    val message: String
) {

    /**
     * 未知错误。
     *
     * 没有具体类型的错误。
     */
    UNKNOWN(1000, "Unknown error!"),

    /**
     * ADB 进程启动失败。
     *
     * 通常是 ADB 可执行文件路径不存在、没有执行权限等情况。
     */
    ADB_INVALID(1001, "Failed to create ADB process!"),

    /**
     * 任务被取消。
     *
     * 工作线程或协程等待 ADB 进程执行完毕时，收到中断或取消指令。
     */
    ADB_CANCELD(1002, "Task has been canceled!"),


    /**
     * 远程调用失败。
     *
     * ADB 远程代理调用失败，例如：代理服务器返回 `404`、协议必选字段缺失等，本地 ADB 进程不使用该错误码。
     */
    RPC_FAILED(2001, "Failed to request ADB proxy server!");


    companion object {

        /**
         * 根据编码查找枚举。
         *
         * @param[code] 编码。
         * @return 枚举。若没有匹配的项，默认返回 [UNKNOWN]。
         */
        @JvmStatic
        fun fromCode(code: Int): ADBErrors =
            entries.find { it.code == code } ?: UNKNOWN
    }
}
