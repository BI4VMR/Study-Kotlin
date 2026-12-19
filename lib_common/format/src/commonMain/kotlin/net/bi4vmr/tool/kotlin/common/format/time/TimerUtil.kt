package net.bi4vmr.tool.kotlin.common.format.time

import net.bi4vmr.tool.kotlin.common.format.time.TimerUtil.format

/**
 * 计时格式工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object TimerUtil {

    /**
     * 格式化秒数。
     *
     * 小时、分钟、秒数固定补足两位（不足两位时在前面补 `0`）；天数不补 `0`，为 `0` 时隐藏。
     *
     * 示例（输入均为 `3661` 秒）：
     *
     * - [TimerFormat.SECONDS]：`"3661"`
     * - [TimerFormat.MINUTES]：`"61:01"`
     * - [TimerFormat.HOURS]：`"01:01:01"`
     * - [TimerFormat.DAYS]：`"01:01:01"`（`86461` 秒时为 `"1:00:01:01"`）
     *
     * @param[input] 原始秒数，不可为负数。
     * @param[format] 显示格式。默认使用 [TimerFormat.HOURS]。
     * @return 格式化后的文本。
     */
    @JvmStatic
    @JvmOverloads
    fun format(input: Long, format: TimerFormat = TimerFormat.HOURS): String {
        require(input >= 0) { "Seconds must be non-negative! Value:[$input]" }

        val days = input / 86400
        val hours = (input % 86400) / 3600
        val minutes = (input % 3600) / 60
        val seconds = input % 60

        return when (format) {
            TimerFormat.SECONDS -> input.toString().padStart(2, '0')
            TimerFormat.MINUTES -> "${(input / 60).toString().padStart(2, '0')}:${seconds.pad()}"
            TimerFormat.HOURS -> "${(input / 3600).toString().padStart(2, '0')}:${minutes.pad()}:${seconds.pad()}"
            TimerFormat.DAYS -> if (days > 0) {
                "$days:${hours.pad()}:${minutes.pad()}:${seconds.pad()}"
            } else {
                "${(input / 3600).toString().padStart(2, '0')}:${minutes.pad()}:${seconds.pad()}"
            }
        }
    }

    /**
     * 将数值补足为两位。
     */
    private fun Long.pad(): String {
        return toString().padStart(2, '0')
    }
}
