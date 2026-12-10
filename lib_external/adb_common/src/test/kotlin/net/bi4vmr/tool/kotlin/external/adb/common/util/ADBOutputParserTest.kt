package net.bi4vmr.tool.kotlin.external.adb.common.util

import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * [ADBOutputParser] 功能测试。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class ADBOutputParserTest {

    @Test
    fun test_ParseListFileOutput() {
        val lines = listOf(
            "total 2684",
            "drwxr-xr-x  22 root   root          4096 2025-12-09 16:50 .",
            "drwxr-xr-x  22 root   root          4096 2025-12-09 16:50 ..",
            "drwxr-xr-x   2 system system        4096 2025-12-09 16:50 My Folder",
            "lrwxrwxrwx   1 root   root            11 2025-12-09 16:50 bin -> /system/bin",
            "lrwxrwxrwx   1 root   root            20 2025-12-09 16:50 link name -> /data/my dir/target",
            "-rw-r--r--   1 root   root            12 2025-12-09 16:50 my file.txt",
            "-rw-r--r--+  1 root   root            12 2025-12-09 16:50 acl file",
            "ls: /missing dir: No such file or directory"
        )

        val nodes = ADBOutputParser.parseListFileOutput(lines, "/")
        assertEquals(5, nodes.size)

        // 目录名称包含空格
        val folder = nodes.first { it.name == "My Folder" }
        assertEquals(FileNodeType.DIRECTORY, folder.getType())
        assertEquals("system", folder.owner)
        assertEquals("system", folder.group)
        assertEquals(4096, folder.size)
        assertEquals("2025-12-09 16:50", folder.dateTime)
        assertEquals("/My Folder", folder.path)

        // 软链接需区分名称与目标路径
        val link = nodes.first { it.name == "bin" }
        assertEquals(FileNodeType.LINK, link.getType())
        assertEquals("/system/bin", link.linkTarget)
        assertEquals("/bin", link.path)

        val spacedLink = nodes.first { it.name == "link name" }
        assertEquals(FileNodeType.LINK, spacedLink.getType())
        assertEquals("/data/my dir/target", spacedLink.linkTarget)

        // 普通文件名包含空格，且不应被误判为链接
        val file = nodes.first { it.name == "my file.txt" }
        assertEquals(FileNodeType.FILE, file.getType())
        assertEquals("", file.linkTarget)
        assertEquals("/my file.txt", file.path)

        // 权限标记带 ACL 后缀
        assertEquals(FileNodeType.FILE, nodes.first { it.name == "acl file" }.getType())
    }

    @Test
    fun test_ParseListFileOutput_WithParent() {
        val lines = listOf(
            "-rw-r--r--   1 root   root            12 2025-12-09 16:50 test.txt"
        )

        val node = ADBOutputParser.parseListFileOutput(lines, "/data/local/tmp").single()
        assertEquals("/data/local/tmp", node.parent)
        assertEquals("/data/local/tmp/test.txt", node.path)
    }
}
