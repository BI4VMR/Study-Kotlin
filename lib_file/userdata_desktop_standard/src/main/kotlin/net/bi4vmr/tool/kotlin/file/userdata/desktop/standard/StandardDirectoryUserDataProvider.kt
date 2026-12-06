package net.bi4vmr.tool.kotlin.file.userdata.desktop.standard

import net.bi4vmr.tool.java.common.base.system.OSType
import net.bi4vmr.tool.java.common.base.system.SystemUtil
import net.bi4vmr.tool.kotlin.file.userdata.UserDataDirectory
import net.bi4vmr.tool.kotlin.file.userdata.UserDataProvider
import java.io.File

/**
 * 系统标准用户数据提供者。
 *
 * 按照操作系统约定将应用数据放置到对应目录：
 *
 * - Windows ：配置目录位于 `%APPDATA%` ，数据和缓存目录位于 `%LOCALAPPDATA%` 。
 * - macOS ：配置与数据目录位于 `~/Library/Application Support` ，缓存目录位于 `~/Library/Caches` 。
 * - Linux ：遵循 XDG 规范，分别使用 `XDG_CONFIG_HOME` 、 `XDG_DATA_HOME` 、 `XDG_CACHE_HOME` 。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class StandardDirectoryUserDataProvider : UserDataProvider {

    override fun getDirectory(appName: String, type: UserDataDirectory): String? {
        val name = appName.trim().removePrefix(".")
        if (name.isEmpty() || name == "." || name == ".." ||
            name.contains('/') || name.contains('\\')
        ) {
            return null
        }

        val directory = when (SystemUtil.getOSType()) {
            OSType.WINDOWS -> getWindowsDirectory(name, type)
            OSType.MACOS -> getMacOSDirectory(name, type)
            OSType.LINUX, OSType.UNKNOWN -> getLinuxDirectory(name, type)
        }

        return directory.absolutePath
    }

    /**
     * 获取 Windows 平台目录。
     *
     * 可漫游数据（配置）放置于 `%APPDATA%` ，不可漫游数据（数据与缓存）放置于 `%LOCALAPPDATA%` 。
     */
    private fun getWindowsDirectory(appName: String, type: UserDataDirectory): File {
        val roamingDir = SystemUtil.getUserDataRoamingDirectory()
        val localDir = SystemUtil.getUserDataLocalDirectory()
        return when (type) {
            UserDataDirectory.CONFIG -> File(roamingDir, appName)
            UserDataDirectory.DATA -> File(localDir, appName)
            UserDataDirectory.CACHE -> File(File(localDir, appName), "cache")
        }
    }

    /**
     * 获取 macOS 平台目录。
     *
     * 配置与数据目录共用 `~/Library/Application Support` ，缓存目录位于 `~/Library/Caches` 。
     */
    private fun getMacOSDirectory(appName: String, type: UserDataDirectory): File {
        val home = SystemUtil.getUserHome()
        val appDir = when (type) {
            UserDataDirectory.CONFIG,
            UserDataDirectory.DATA -> File(home, "Library/Application Support/$appName")

            UserDataDirectory.CACHE -> File(home, "Library/Caches/$appName")
        }
        return appDir
    }

    /**
     * 获取 Linux 平台目录。
     *
     * 优先读取 XDG 环境变量，未定义时使用默认路径。
     */
    private fun getLinuxDirectory(appName: String, type: UserDataDirectory): File {
        val home = SystemUtil.getUserHome()
        val baseDir = when (type) {
            UserDataDirectory.CONFIG -> getEnvDirectory("XDG_CONFIG_HOME", File(home, ".config"))
            UserDataDirectory.DATA -> getEnvDirectory("XDG_DATA_HOME", File(home, ".local/share"))
            UserDataDirectory.CACHE -> getEnvDirectory("XDG_CACHE_HOME", File(home, ".cache"))
        }
        return File(baseDir, appName)
    }

    /**
     * 读取环境变量中的目录，若变量未定义或为空值则使用默认目录。
     */
    private fun getEnvDirectory(name: String, default: File): File {
        val path = System.getenv(name)
        return if (path.isNullOrBlank()) default else File(path)
    }
}
