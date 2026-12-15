package net.bi4vmr.study

import java.util.Locale

/**
 * 换算进制。
 */
enum class SizeBase(val factor: Long) {
    /** 十进制：1 k = 1000 */
    DECIMAL(1000L),

    /** 二进制：1 K = 1024 */
    BINARY(1024L)
}

/**
 * 单位名称标准（仅影响显示名称，与换算进制相互独立）。
 */
enum class UnitStandard(internal val units: List<String>) {
    /** 国际单位制：kB, MB, GB, TB, PB, EB（k 小写） */
    SI(listOf("B", "kB", "MB", "GB", "TB", "PB", "EB")),

    /** IEC 80000-13：KiB, MiB, GiB, TiB, PiB, EiB */
    IEC(listOf("B", "KiB", "MiB", "GiB", "TiB", "PiB", "EiB")),

    /** JEDEC / 传统写法：KB, MB, GB, TB, PB, EB */
    JEDEC(listOf("B", "KB", "MB", "GB", "TB", "PB", "EB"))
}

/**
 * 传输速率显示单位。
 */
enum class RateUnit(internal val units: List<String>, internal val multiplier: Long) {
    /** 字节每秒：B/s, KB/s, MB/s ... */
    BYTES(listOf("B/s", "KB/s", "MB/s", "GB/s", "TB/s", "PB/s", "EB/s"), 1L),

    /** 比特每秒：bps, Kbps, Mbps ... */
    BITS(listOf("bps", "Kbps", "Mbps", "Gbps", "Tbps", "Pbps", "Ebps"), 8L)
}

/**
 * 格式化文件大小。
 *
 * @param size     字节数，不能为负数。
 * @param base     换算进制，默认 1024。
 * @param standard 单位名称标准，默认 IEC（KiB/MiB）。
 * @param decimals 保留的小数位数。
 */
internal fun formatSize(
    size: Long,
    base: SizeBase = SizeBase.BINARY,
    standard: UnitStandard = UnitStandard.IEC,
    decimals: Int = 1
): String {
    require(size >= 0) { "size must be non-negative: $size" }
    return scale(size.toDouble(), base.factor, standard.units, decimals)
}

/**
 * 格式化传输速率。
 *
 * @param bytes    时间段内传输的字节数，不能为负数。
 * @param millis   时间段长度（毫秒），必须大于 0。
 * @param base     换算进制，默认 1000（网络速率通常使用十进制）。
 * @param unit     显示单位：MB/s 或 Mbps。
 * @param decimals 保留的小数位数。
 */
internal fun formatRate(
    bytes: Long,
    millis: Long,
    base: SizeBase = SizeBase.DECIMAL,
    unit: RateUnit = RateUnit.BYTES,
    decimals: Int = 1
): String {
    require(bytes >= 0) { "bytes must be non-negative: $bytes" }
    require(millis > 0) { "millis must be positive: $millis" }
    return formatRate(bytes * 1000.0 / millis, base, unit, decimals)
}

/**
 * 格式化传输速率。
 *
 * @param bytesPerSecond 每秒传输的字节数。
 */
internal fun formatRate(
    bytesPerSecond: Double,
    base: SizeBase = SizeBase.DECIMAL,
    unit: RateUnit = RateUnit.BYTES,
    decimals: Int = 1
): String {
    require(bytesPerSecond >= 0 && bytesPerSecond.isFinite()) { "invalid rate: $bytesPerSecond" }
    return scale(bytesPerSecond * unit.multiplier, base.factor, unit.units, decimals)
}

private fun scale(raw: Double, factor: Long, units: List<String>, decimals: Int): String {
    require(decimals >= 0) { "decimals must be non-negative: $decimals" }
    var value = raw
    var index = 0
    while (value >= factor && index < units.lastIndex) {
        value /= factor
        index++
    }
    // 四舍五入后可能进位到下一级，例如 1023.96 KiB -> "1024.0 KiB"，此处修正为 "1.0 MiB"
    val rounded = String.format(Locale.ROOT, "%.${decimals}f", value).toDouble()
    if (rounded >= factor && index < units.lastIndex) {
        value = rounded / factor
        index++
    }
    // 最小单位为整数，不显示小数
    return if (index == 0 && value == Math.floor(value)) {
        "${value.toLong()} ${units[0]}"
    } else {
        String.format(Locale.ROOT, "%.${decimals}f %s", value, units[index])
    }
}
