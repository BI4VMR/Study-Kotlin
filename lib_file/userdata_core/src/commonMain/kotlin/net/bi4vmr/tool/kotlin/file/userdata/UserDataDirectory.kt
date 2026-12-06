package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 应用用户数据目录类型。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class UserDataDirectory {

    /**
     * 配置文件目录。
     */
    CONFIG,

    /**
     * 用户数据目录（数据库、存档等）。
     */
    DATA,

    /**
     * 缓存目录（可以随时被系统或用户清理）。
     */
    CACHE,
}
