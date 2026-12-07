@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package net.bi4vmr.tool.kotlin.file.userdata

import net.bi4vmr.tool.java.common.base.system.SystemUtil
import java.io.File

/**
 * 平台公共能力实现。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
internal actual object Platform {

    /**
     * 获取知名数据目录。
     *
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    actual fun getKnownDataPath(type: KnownDataType): String {
        val home = SystemUtil.getUserHome()
        val dirName = when (type) {
            KnownDataType.DOWNLOAD -> "Downloads"
            KnownDataType.DOCUMENT -> "Documents"
            KnownDataType.PICTURE -> "Pictures"
            KnownDataType.MUSIC -> "Music"
            KnownDataType.VIDEO -> {
                if (SystemUtil.isMacOS()) "Movies" else "Videos"
            }
            KnownDataType.DESKTOP -> "Desktop"
        }

        return File(home, dirName).absolutePath
    }

    /**
     * 获取应用数据目录。
     *
     * @param[appName] 应用名称。
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    actual fun getAppDataPath(appName: String, type: AppDataType): String {
        if (!AppNameUtil.isValid(appName)) {
            throw IllegalArgumentException("Invalid name [$appName]! It must not be blank or contain path separators.")
        }

        val path = AppDataSPILoader.requireProvider().getDataPath(appName, type)
        File(path).mkdirs()
        return path
    }
}
