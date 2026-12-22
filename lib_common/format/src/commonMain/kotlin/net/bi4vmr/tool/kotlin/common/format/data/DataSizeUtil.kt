package net.bi4vmr.tool.kotlin.common.format.data

import net.bi4vmr.tool.kotlin.common.format.general.NumberUtil

/**
 * 数据计量单位工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object DataSizeUtil {

    /**
     * 格式化字节数。
     *
     * 例如：`1500` 字节将被转换为 `1.5 KiB`。进制可通过 [target] 调整，小数部分将按照四舍五入处理。
     *
     * @param[input] 原始数值。
     * @param[target] 目标格式。默认使用 [DataUnit.IEC]。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[dropTrailingZeros] 是否移除末尾的 `0`。默认实施移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @return 格式化后的文本。
     * @exception[IllegalArgumentException] 参数不满足要求，例如：小数位数为负数。
     */
    @JvmStatic
    @JvmOverloads
    fun formatBytes(
        input: Double,
        target: DataUnit = DataUnit.IEC,
        decimals: Int = 2,
        dropTrailingZeros: Boolean = true,
        separator: String = " "
    ): String {
        return NumberUtil.scale(
            input = input,
            base = target.base.toLong(),
            units = target.units,
            decimals = decimals,
            dropTrailingZeros = dropTrailingZeros,
            separator = separator
        )
    }

    /**
     * 格式化字节数。
     *
     * 简化方法，输入类型为整型。其他行为详见 [formatBytes]。
     *
     * @param[input] 原始数值。
     * @param[target] 目标格式。默认使用 [DataUnit.IEC]。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[dropTrailingZeros] 是否移除末尾的 `0`。默认实施移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @return 格式化后的文本。
     * @exception[IllegalArgumentException] 参数不满足要求，例如：小数位数为负数。
     */
    @JvmStatic
    @JvmOverloads
    fun formatBytes(
        input: Int,
        target: DataUnit = DataUnit.IEC,
        decimals: Int = 2,
        dropTrailingZeros: Boolean = true,
        separator: String = " "
    ): String = formatBytes(
        input = input.toDouble(),
        target = target,
        decimals = decimals,
        dropTrailingZeros = dropTrailingZeros,
        separator = separator
    )

    /**
     * 格式化字节数。
     *
     * 简化方法，输入类型为长整型。其他行为详见 [formatBytes]。
     *
     * @param[input] 原始数值。
     * @param[target] 目标格式。默认使用 [DataUnit.IEC]。
     * @param[decimals] 保留小数位数。默认保留两位小数。
     * @param[dropTrailingZeros] 是否移除末尾的 `0`。默认实施移除。
     * @param[separator] 数值与单位之间的分隔符。默认为一个空格。
     * @return 格式化后的文本。
     * @exception[IllegalArgumentException] 参数不满足要求，例如：小数位数为负数。
     */
    @JvmStatic
    @JvmOverloads
    fun formatBytes(
        input: Long,
        target: DataUnit = DataUnit.IEC,
        decimals: Int = 2,
        dropTrailingZeros: Boolean = true,
        separator: String = " "
    ): String = formatBytes(
        input = input.toDouble(),
        target = target,
        decimals = decimals,
        dropTrailingZeros = dropTrailingZeros,
        separator = separator
    )
}
