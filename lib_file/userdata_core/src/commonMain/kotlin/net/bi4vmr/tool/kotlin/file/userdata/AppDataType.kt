package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 应用程序数据类型。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class AppDataType {

    /**
     * 配置目录。
     */
    CONFIG,

    /**
     * 数据目录。
     */
    DATA,

    /**
     * 缓存目录。
     *
     * 可以随时被系统或用户清理的数据目录。
     */
    CACHE;
}
