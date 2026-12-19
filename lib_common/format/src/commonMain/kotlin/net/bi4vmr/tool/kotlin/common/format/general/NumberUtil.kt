package net.bi4vmr.tool.kotlin.common.format.general

/**
 * 通用数值转换工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object NumberUtil {

    /**
     * 将数值用合适的单位表示。
     *
     * 例如：`1500` 克将被转换为 `1.5 kg`。小数部分将按照四舍五入处理。
     *
     * @param[input] 原始数值。
     * @param[base] 进位基数。
     * @param[units] 单位序列。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[stripTrailingZeros] 是否移除末尾的 `0`。默认不移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @return 格式化后的文本。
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
        val rounded = String.format("%.${decimals}f", value).toDouble()
        // 四舍五入可能产生进位，例如 `1023.96` 变为 `1024.0`，此时需要使用下一级单位。
        if (rounded >= base && index < units.lastIndex) {
            value = rounded / base
            index++
        }

        // 移除末尾的零和小数点
        return if (stripTrailingZeros) {
            // 此处需要二次格式化，防止 Double 精度问题导致多出小数位。
            val formatted = String.format("%.${decimals}f", value)
            val trimmed = trimTrailingZeros(formatted)
            "$trimmed${separator}${units[index]}"
        } else {
            "${value.toLong()}${separator}${units[index]}"
        }
    }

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
