package net.bi4vmr.tool.kotlin.common.format.general

import kotlin.math.pow
import kotlin.math.round

/**
 * 通用数值转换工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object NumberUtil {

    /*
     * ----- 百分比 -----
     */

    /**
     * 将比例数值转为百分比。
     *
     * 例如：`0.55006` 将被转换为 `55.01 %`。小数部分将按照四舍五入处理。
     *
     * @param[input] 原始数值。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[stripTrailingZeros] 是否移除末尾的 `0`。默认不移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @param[fallback] 原始数值不在 `[0, 1]` 范围内时的后备内容。默认为 `-`。
     * @return 格式化后的文本。
     * @exception[IllegalArgumentException] 参数不满足要求，例如：小数位数为负数。
     */
    @JvmStatic
    @JvmOverloads
    fun formatProgress(
        input: Double,
        decimals: Int = 2,
        stripTrailingZeros: Boolean = false,
        separator: String = " ",
        fallback: String = "-"
    ): String {
        require(decimals >= 0) { "Decimals must be non-negative! Value:[$decimals]" }

        return if (input in 0F..1F) {
            val percent = (input * 100)
            val percentText = String.format("%.${decimals}f", percent)
            val numText = if (stripTrailingZeros) trimTrailingZeros(percentText) else percentText
            "$numText$separator%"
        } else {
            fallback
        }
    }

    /**
     * 将比例数值转为百分比。
     *
     * 例如：`0.55006` 将被转换为 `55.01 %`。小数部分将按照四舍五入处理。
     *
     * @param[input] 原始数值。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[stripTrailingZeros] 是否移除末尾的 `0`。默认不移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @param[fallback] 原始数值不在 `[0, 1]` 范围内时的后备内容。默认为 `-`。
     * @return 格式化后的文本。
     * @exception[IllegalArgumentException] 参数不满足要求，例如：小数位数为负数。
     */
    @JvmStatic
    @JvmOverloads
    fun formatProgress(
        input: Float,
        decimals: Int = 2,
        stripTrailingZeros: Boolean = false,
        separator: String = " ",
        fallback: String = "-"
    ): String = formatProgress(input.toDouble(), decimals, stripTrailingZeros, separator, fallback)


    /*
     * ----- 单位转换 -----
     */

    /**
     * 将数值用合适的单位表示。
     *
     * 例如：`1500` 克将被转换为 `1.5 kg`。小数部分将按照四舍五入处理。
     *
     * @param[input] 原始数值。
     * @param[base] 进位基数。
     * @param[units] 单位序列。例如：`mg`、`g`、`kg`等，初始档位应与原始数值相匹配。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[stripTrailingZeros] 是否移除末尾的 `0`。默认不移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @return 格式化后的文本。
     * @exception[IllegalArgumentException] 参数不满足要求，例如：小数位数为负数。
     */
    @JvmStatic
    @JvmOverloads
    fun scale(
        input: Double,
        base: Long,
        units: List<String>,
        decimals: Int = 2,
        stripTrailingZeros: Boolean = false,
        separator: String = " "
    ): String {
        require(decimals >= 0) { "Decimals must be non-negative! Value:[$decimals]" }

        // 当前数值
        var value = input
        // 当前单位级别
        var index = 0
        // 若当前数值不小于基数，则继续推进。
        while (value >= base && index < units.lastIndex) {
            value /= base
            index++
        }

        // 四舍五入，保留指定位的小数。
        val factor = 10.0.pow(decimals)
        val rounded = round(value * factor) / factor
        // 四舍五入可能产生进位，例如 `1023.96` 变为 `1024.0`，此时需要使用下一级单位。
        if (rounded >= base && index < units.lastIndex) {
            value = rounded / base
            index++
        }

        // 此处需要二次格式化，防止 Double 精度问题导致多出小数位。
        val formatted = String.format("%.${decimals}f", value)
        // 如果需要，移除末尾的零。
        val numText = if (stripTrailingZeros) trimTrailingZeros(formatted) else formatted
        return "${numText}${separator}${units[index]}"
    }


    /*
     * ----- 格式调整 -----
     */

    /**
     * 移除数字末尾的零。
     *
     * 示例：
     *
     * - `1.00` -> `1`
     * - `0.50` -> `0.5`
     * - `512`  -> `512`
     *
     * @param[input] 原始内容。
     * @return 处理后的内容。
     */
    @JvmStatic
    fun trimTrailingZeros(input: String): String {
        val dotIndex = input.indexOf('.')
        // 若没有小数点，则无需处理。
        if (dotIndex < 0) return input

        val intPart = input.substring(0, dotIndex)
        val fracPartTrimmed = input.substring(dotIndex + 1).trimEnd('0')

        val result = if (fracPartTrimmed.isEmpty()) {
            // 移除 `0` 后小数为空，则返回整数部分即可。
            intPart
        } else {
            "$intPart.$fracPartTrimmed"
        }

        // 如果结果恰好为 `-0`，则返回 `0`。
        return if (result == "-0") "0" else result
    }
}
