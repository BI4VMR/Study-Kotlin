package net.bi4vmr.tool.kotlin.file.userdata

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * 用户数据管理测试。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class UserDataUtilTest {

    @AfterEach
    fun reset() {
        UserDataUtil.appName = ""
    }

    @Test
    fun getKnownDirectory() {
        val home = System.getProperty("user.home")

        val downloadDir = UserDataUtil.getKnownDirectory(KnownDataType.DOWNLOAD)
        assertNotNull(downloadDir)
        assertEquals(File(home, "Downloads").absolutePath, downloadDir)

        val documentDir = UserDataUtil.getKnownDirectory(KnownDataType.DOCUMENT)
        assertNotNull(documentDir)
        assertEquals(File(home, "Documents").absolutePath, documentDir)
    }

    @Test
    fun getUserDataDirectoryWithoutAppName() {
        assertNull(UserDataUtil.getConfigDir())
        assertNull(UserDataUtil.getDataDir())
        assertNull(UserDataUtil.getCacheDir())
    }

    @Test
    fun getUserDataDirectory() {
        UserDataUtil.appName = "  TestApp  "

        val appDir = File(System.getProperty("user.home"), ".TestApp")
        assertEquals(File(appDir, "config").absolutePath, UserDataUtil.getConfigDir())
        assertEquals(File(appDir, "data").absolutePath, UserDataUtil.getDataDir())
        assertEquals(File(appDir, "cache").absolutePath, UserDataUtil.getCacheDir())
    }

    @Test
    fun invalidAppName() {
        UserDataUtil.appName = "invalid/name"

        assertNull(UserDataUtil.getConfigDir())
        assertTrue(UserDataUtil.appName.isNotEmpty())
    }
}
