package net.bi4vmr.tool.kotlin.common.format.data

/**
 * 数据计量单位。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class DataUnit(

    /**
     * 进制。
     */
    val base: Int,

    /**
     * 单位名称列表。
     */
    val units: List<String>
) {

    /**
     * 习惯记法。
     *
     * 1024 进制，通常用于计量文件、内存容量。
     */
    LEGACY(1024, listOf("B", "KB", "MB", "GB", "TB", "PB", "EB")),

    /**
     * 国际单位制。
     *
     * 1000 进制，通常用于计量网络传输数据与持久化存储器容量。
     */
    SI(1000, listOf("B", "KB", "MB", "GB", "TB", "PB", "EB")),

    /**
     * IEC 标准。
     *
     * 1024 进制，采用新式标准单位。
     */
    IEC(1024, listOf("B", "KiB", "MiB", "GiB", "TiB", "PiB", "EiB"));
}
