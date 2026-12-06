package net.bi4vmr.tool.kotlin.file.userdata

import net.bi4vmr.tool.java.common.base.system.OSType
import net.bi4vmr.tool.java.common.base.system.SystemUtil
import java.io.File

/**
 * 桌面平台目录实现。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */

internal actual fun getKnownDirectoryPath(type: Directories): String? {
    val home = SystemUtil.getUserHome()
    val directoryName = when (type) {
        Directories.DOWNLOAD -> "Downloads"
        Directories.DOCUMENT -> "Documents"
        Directories.DESKTOP -> "Desktop"
        Directories.PICTURE -> "Pictures"
        Directories.MUSIC -> "Music"
        Directories.VIDEO -> {
            // macOS 的视频目录名称为 Movies ，其他系统通常为 Videos 。
            if (SystemUtil.getOSType() == OSType.MACOS) "Movies" else "Videos"
        }
    }

    return File(home, directoryName).absolutePath
}

internal actual fun getUserDataDirectoryPath(type: UserDataDirectory): String? {
    val appName = UserDataManager.appName
    if (!isValidAppName(appName)) {
        return null
    }

    return DesktopUserDataProviderLoader.getDirectory(appName, type)
}

/**
 * 判断应用名称是否可以用于拼接路径。
 *
 * 应用名称不能为空、不能仅由点号组成，也不能包含路径分隔符，避免越权访问其他目录。
 */
private fun isValidAppName(appName: String): Boolean {
    return appName.isNotEmpty() &&
            appName.any { it != '.' } &&
            !appName.contains('/') &&
            !appName.contains('\\')
}
