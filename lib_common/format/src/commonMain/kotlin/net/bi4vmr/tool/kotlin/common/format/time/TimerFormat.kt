package net.bi4vmr.tool.kotlin.common.format.time

/**
 * 计时显示格式。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class TimerFormat {

    /**
     * 秒数。
     *
     * 始终显示秒数，不转换为上级单位。
     */
    SECONDS,

    /**
     * 分钟。
     *
     * 显示为 `<分钟>:<秒数>`，但不转换为小时。
     */
    MINUTES,

    /**
     * 小时。
     *
     * 显示为 `<小时>:<分钟>:<秒数>`。
     */
    HOURS,

    /**
     * 天数。
     *
     * 显示为 `<天数>:<小时>:<分钟>:<秒数>`。
     */
    DAYS;
}
