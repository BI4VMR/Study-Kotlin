package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 应用用户数据目录提供者。
 *
 * 桌面端通过 SPI 机制加载该接口的实现，应用可以根据需要引入不同的实现模块。
 * 同一 ClassLoader 中应当只存在一个实现，若存在多个实现，仅第一个会被使用。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
interface UserDataProvider {

    /**
     * 获取应用用户数据目录。
     *
     * @param[appName] 应用名称，非空且已经过首尾空白裁剪。
     * @param[type] 目录类型。
     * @return 目录的绝对路径。当前实现不支持该目录时返回空值。
     */
    fun getDirectory(appName: String, type: UserDataDirectory): String?
}
