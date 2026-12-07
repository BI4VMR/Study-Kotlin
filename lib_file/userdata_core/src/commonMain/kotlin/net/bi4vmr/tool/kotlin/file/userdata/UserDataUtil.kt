package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 用户数据工具。
 *
 * 平台特殊行为：
 *
 * - Android：需要先调用 `UserDataContextHolder.set()` 方法初始化再使用本工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object UserDataUtil {

    /**
     * 获取知名数据目录。
     *
     * 这些目录应由系统创建，如果对应的目录不存在，本工具不会自动创建，调用者需要自行检测。
     *
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    @JvmStatic
    fun getKnownDataPath(type: KnownDataType): String = Platform.getKnownDataPath(type)

    /**
     * 获取应用数据目录。
     *
     * 如果对应的目录不存在，则尝试自动创建，但可能创建失败，调用者需要自行检测。
     *
     * @param[appName] 应用名称。
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    @JvmStatic
    fun getAppDataPath(appName: String, type: AppDataType): String = Platform.getAppDataPath(appName, type)
}
