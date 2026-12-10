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
     * 软链接。
     */
    LINK("l");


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
