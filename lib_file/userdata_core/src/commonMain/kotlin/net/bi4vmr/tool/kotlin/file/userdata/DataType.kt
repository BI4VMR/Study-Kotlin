package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 用户数据类型。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class DataType {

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
    CACHE,

    /**
     * 单次运行数据目录。
     *
     * 进程终止后即可清理的临时数据目录。
     */
    ONCE;
}
