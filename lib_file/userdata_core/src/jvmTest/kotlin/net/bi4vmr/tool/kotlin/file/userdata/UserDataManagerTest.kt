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
class UserDataManagerTest {

    @AfterEach
    fun reset() {
        UserDataManager.appName = ""
    }

    @Test
    fun getKnownDirectory() {
        val home = System.getProperty("user.home")

        val downloadDir = UserDataManager.getKnownDirectory(Directories.DOWNLOAD)
        assertNotNull(downloadDir)
        assertEquals(File(home, "Downloads").absolutePath, downloadDir)

        val documentDir = UserDataManager.getKnownDirectory(Directories.DOCUMENT)
        assertNotNull(documentDir)
        assertEquals(File(home, "Documents").absolutePath, documentDir)
    }

    @Test
    fun getUserDataDirectoryWithoutAppName() {
        assertNull(UserDataManager.getConfigDir())
        assertNull(UserDataManager.getDataDir())
        assertNull(UserDataManager.getCacheDir())
    }

    @Test
    fun getUserDataDirectory() {
        UserDataManager.appName = "  TestApp  "

        val appDir = File(System.getProperty("user.home"), ".TestApp")
        assertEquals(File(appDir, "config").absolutePath, UserDataManager.getConfigDir())
        assertEquals(File(appDir, "data").absolutePath, UserDataManager.getDataDir())
        assertEquals(File(appDir, "cache").absolutePath, UserDataManager.getCacheDir())
    }

    @Test
    fun invalidAppName() {
        UserDataManager.appName = "invalid/name"

        assertNull(UserDataManager.getConfigDir())
        assertTrue(UserDataManager.appName.isNotEmpty())
    }
}
