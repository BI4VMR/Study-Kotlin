package net.bi4vmr.tool.kotlin.external.adb.common.enums

/**
 * 文件系统节点类型。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class FileNodeType(

    /**
     * 命令行标记。
     */
    val cli: String
) {

    /**
     * 未知类型。
     */
    UNKNOWN("?"),

    /**
     * 普通文件。
     */
    FILE("-"),

    /**
     * 目录。
     */
    DIRECTORY("d"),

    /**
     * 符号链接。
     */
    LINK("l"),

    /**
     * 块设备。
     *
     * 以块为单位进行数据传输的设备，例如：硬盘、U 盘等。
     */
    BLOCK("b"),

    /**
     * 字符设备。
     *
     * 以字符为单位进行数据传输的设备，例如：终端、UART 串口等。
     */
    CHARACTER("c"),

    /**
     * 命名管道。
     *
     * 用于进程间通信。
     */
    PIPE("p"),

    /**
     * 套接字。
     *
     * 用于进程间通信。
     */
    SOCKET("s");


    companion object {

        /**
         * 根据标记查找枚举。
         *
         * @param[input] 标记。
         * @return 枚举。若没有匹配的项，默认返回 [UNKNOWN]。
         */
        @JvmStatic
        fun fromCLI(input: String): FileNodeType =
            entries.find { it.cli == input } ?: UNKNOWN
    }
}
