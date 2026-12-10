package net.bi4vmr.tool.kotlin.external.adb.common.model

import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType

/**
 * 文件系统节点。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
data class FileNode(

    /**
     * 节点名称。
     */
    @get:JvmName("getName")
    val name: String,

    /**
     * 父路径。
     *
     * 若为根路径，则返回空值。
     */
    @get:JvmName("getParent")
    val parent: String?,

    /**
     * 所有者。
     */
    @get:JvmName("getOwner")
    val owner: String,

    /**
     * 所属组。
     */
    @get:JvmName("getGroup")
    val group: String,

    /**
     * 权限标记。
     *
     * Linux 权限标记，例如：`-rw-r--r--`。
     */
    @get:JvmName("getPermissions")
    val permissions: String,

    /**
     * 文件大小。
     *
     * 单位：字节。特数值 `-1` 表示解析失败。
     */
    @get:JvmName("getSize")
    val size: Int = -1,

    /**
     * 修改时间。
     *
     * Android 环境固定格式为 `2026-12-10 00:45`，若解析失败则为空字符串。
     */
    @get:JvmName("getUserID")
    val dateTime: String = "",
) {

    /**
     * 完整路径。
     */
    @get:JvmName("getPath")
    val path: String =
        if (parent == null) "/" else "$parent/$name"

    /**
     * 获取类型。
     *
     * @return 类型。
     */
    fun getType(): FileNodeType {
        val flag = permissions.firstOrNull() ?: return FileNodeType.UNKNOWN
        return FileNodeType.fromCLI(flag.toString())
    }
}
