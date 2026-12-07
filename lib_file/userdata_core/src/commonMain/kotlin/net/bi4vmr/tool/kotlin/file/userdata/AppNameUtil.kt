package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 应用程序名称校验工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object AppNameUtil {

    /**
     * 检查应用名称是否可以作为目录名称。
     *
     * @return `true` 表示允许使用；`false` 表示不准使用。
     */
    fun isValid(input: String): Boolean {
        return input.isNotBlank() &&
                !input.contains('/') &&
                !input.contains('\\')
    }
}
