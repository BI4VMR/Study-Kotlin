@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package net.bi4vmr.tool.kotlin.file.userdata

import android.os.Environment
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
        val dir = when (type) {
            KnownDataType.DOWNLOAD -> Environment.DIRECTORY_DOWNLOADS
            KnownDataType.DOCUMENT -> Environment.DIRECTORY_DOCUMENTS
            KnownDataType.PICTURE -> Environment.DIRECTORY_PICTURES
            KnownDataType.MUSIC -> Environment.DIRECTORY_MUSIC
            KnownDataType.VIDEO -> Environment.DIRECTORY_MOVIES
            // Android 没有桌面目录，返回用户文档目录。
            KnownDataType.DESKTOP -> Environment.DIRECTORY_DOCUMENTS
        }

        return Environment.getExternalStoragePublicDirectory(dir).absolutePath
    }

    /**
     * 获取应用数据目录。
     *
     * @param[appName] 应用名称。
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    actual fun getAppDataPath(appName: String, type: AppDataType): String {
        val context = UserDataContextHolder.get()
            ?: error("Android context is NULL! Call UserDataContextHolder.set(context) at first.")

        return when (type) {
            // 配置和数据文件放置在应用私有目录的 `files` 子目录中
            AppDataType.CONFIG -> File(context.filesDir, "config").absolutePath
            AppDataType.DATA -> File(context.filesDir, "data").absolutePath
            // 缓存文件放置在应用私有目录的 `cache` 子目录中
            AppDataType.CACHE -> context.cacheDir.absolutePath
        }
    }
}
