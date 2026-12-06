package net.bi4vmr.tool.kotlin.file.userdata

import android.content.Context
import android.os.Environment
import java.io.File

/**
 * Android 平台目录实现。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */

@Suppress("DEPRECATION")
internal actual fun getKnownDirectoryPath(type: Directories): String? {
    val directoryName = when (type) {
        Directories.DOWNLOAD -> Environment.DIRECTORY_DOWNLOADS
        Directories.DOCUMENT -> Environment.DIRECTORY_DOCUMENTS
        // Android 没有桌面目录的概念。
        Directories.DESKTOP -> return null
        Directories.PICTURE -> Environment.DIRECTORY_PICTURES
        Directories.MUSIC -> Environment.DIRECTORY_MUSIC
        Directories.VIDEO -> Environment.DIRECTORY_MOVIES
    }

    return Environment.getExternalStoragePublicDirectory(directoryName).absolutePath
}

internal actual fun getUserDataDirectoryPath(type: UserDataDirectory): String? {
    val context = AndroidUserDataContext.get() ?: return null

    return when (type) {
        // 配置和数据文件放置在应用私有文件目录中。
        UserDataDirectory.CONFIG -> File(context.filesDir, "config").absolutePath
        UserDataDirectory.DATA -> File(context.filesDir, "data").absolutePath
        // 缓存文件使用系统分配的缓存目录。
        UserDataDirectory.CACHE -> context.cacheDir.absolutePath
    }
}

/**
 * 初始化 Android 平台上下文。
 *
 * Android 平台的应用用户数据目录由系统分配，因此需要持有应用上下文。
 * 建议在 `Application.onCreate()` 或 `Activity.onCreate()` 中调用该方法。
 *
 * @param[context] 应用上下文，内部仅保存 `applicationContext` ，不会造成内存泄漏。
 */
fun UserDataManager.init(context: Context) {
    AndroidUserDataContext.set(context.applicationContext)
}

/**
 * Android 应用上下文持有者。
 */
private object AndroidUserDataContext {

    @Volatile
    private var context: Context? = null

    fun get(): Context? = context

    fun set(value: Context) {
        context = value
    }
}
