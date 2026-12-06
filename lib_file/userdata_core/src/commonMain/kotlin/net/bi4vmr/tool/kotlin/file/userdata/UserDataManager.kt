package net.bi4vmr.tool.kotlin.file.userdata

import net.bi4vmr.tool.kotlin.file.userdata.UserDataManager.appName


/**
 * 用户数据管理。
 *
 * 提供知名目录以及当前应用用户数据目录的查询能力。
 *
 * 使用应用用户数据目录前，需要先设置 [appName]；Android 平台的目录由系统分配，应用名称仅用于桌面端拼接路径。
 * Android 平台还需要先调用 `UserDataManager.init(context)` 初始化上下文。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object UserDataManager {

    /**
     * 应用程序名称。
     */
    @get:JvmName("getAppName")
    @set:JvmName("setAppName")
    var appName: String = ""
        set(value) {
            field = value.trim()
        }


    /**
     * 获取知名目录。
     *
     * @param[type] 目录类型。
     * @return 目录的绝对路径。当前平台不支持该目录时返回空值。
     */
    @JvmStatic
    fun getKnownDirectory(type: Directories): String? = getKnownDirectoryPath(type)

    /**
     * 获取应用用户数据目录。
     *
     * @param[type] 目录类型。
     * @return 目录的绝对路径。目录不可用时返回空值。
     */
    @JvmStatic
    fun getUserDataDirectory(type: DataType): String? = getUserDataDirectoryPath(type)

    /**
     * 获取应用配置文件目录。
     *
     * @return 目录的绝对路径。目录不可用时返回空值。
     */
    @JvmStatic
    fun getConfigDir(): String? = getUserDataDirectory(DataType.CONFIG)

    /**
     * 获取应用用户数据目录。
     *
     * @return 目录的绝对路径。目录不可用时返回空值。
     */
    @JvmStatic
    fun getDataDir(): String? = getUserDataDirectory(DataType.DATA)

    /**
     * 获取应用缓存目录。
     *
     * @return 目录的绝对路径。目录不可用时返回空值。
     */
    @JvmStatic
    fun getCacheDir(): String? = getUserDataDirectory(DataType.CACHE)
}
