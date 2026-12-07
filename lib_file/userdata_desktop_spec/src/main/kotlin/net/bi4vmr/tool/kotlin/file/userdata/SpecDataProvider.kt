package net.bi4vmr.tool.kotlin.file.userdata

import net.bi4vmr.tool.java.common.base.system.OSType
import net.bi4vmr.tool.java.common.base.system.SystemUtil
import java.io.File

/**
 * 应用程序数据目录实现：按照系统约定管理。
 *
 * - Windows：配置与数据目录位于 `%APPDATA%`；缓存目录位于 `%LOCALAPPDATA%`。
 * - Linux：遵循 XDG 规范，分别使用 `XDG_CONFIG_HOME`、`XDG_DATA_HOME`、`XDG_CACHE_HOME`。
 * - MacOS：配置与数据目录位于 `~/Library/Application Support`；缓存目录位于 `~/Library/Caches`。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class SpecDataProvider : AppDataProvider {

    override fun getDataPath(appName: String, type: AppDataType): String {
        val directory = when (SystemUtil.getOSType()) {
            OSType.WINDOWS -> getWindowsDirectory(appName, type)
            OSType.MACOS -> getMacOSDirectory(appName, type)
            // 未知系统按 Linux 处理
            OSType.LINUX,
            OSType.UNKNOWN -> getLinuxDirectory(appName, type)
        }

        return directory.absolutePath
    }

    private fun getWindowsDirectory(appName: String, type: AppDataType): File {
        val roamingDir = SystemUtil.getUserDataRoamingDirectory()
        val localDir = SystemUtil.getUserDataLocalDirectory()
        return when (type) {
            AppDataType.CONFIG -> File(roamingDir, "$appName\\config")
            AppDataType.DATA -> File(roamingDir, "$appName\\data")
            AppDataType.CACHE -> File(localDir, "$appName\\cache")
        }
    }

    private fun getMacOSDirectory(appName: String, type: AppDataType): File {
        val home = SystemUtil.getUserHome()
        return when (type) {
            AppDataType.CONFIG -> File(home, "Library/Application Support/$appName/config")
            AppDataType.DATA -> File(home, "Library/Application Support/$appName/data")
            AppDataType.CACHE -> File(home, "Library/Caches/$appName")
        }
    }

    private fun getLinuxDirectory(appName: String, type: AppDataType): File {
        val home = SystemUtil.getUserHome()
        when (type) {
            AppDataType.CONFIG -> {
                val prefix: String? = System.getenv("XDG_CONFIG_HOME")
                return if (prefix.isNullOrBlank()) {
                    // 没有环境变量时，手动拼接默认目录。
                    File(home, ".config/$appName")
                } else {
                    File(prefix, appName)
                }
            }
            AppDataType.DATA -> {
                val prefix: String? = System.getenv("XDG_DATA_HOME")
                return if (prefix.isNullOrBlank()) {
                    File(home, ".local/share/$appName")
                } else {
                    File(prefix, appName)
                }
            }
            AppDataType.CACHE -> {
                val prefix: String? = System.getenv("XDG_CACHE_HOME")
                return if (prefix.isNullOrBlank()) {
                    File(home, ".cache/$appName")
                } else {
                    File(prefix, appName)
                }
            }
        }
    }
}
