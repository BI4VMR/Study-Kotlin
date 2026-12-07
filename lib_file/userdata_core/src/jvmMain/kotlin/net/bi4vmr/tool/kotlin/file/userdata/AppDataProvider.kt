package net.bi4vmr.tool.kotlin.file.userdata

/**
 * 应用程序数据目录接口。
 *
 * 应用程序通常有两种数据存储风格：
 *
 * - 在当前用户主目录下创建 `.<程序名称>`，并将配置文件、缓存等集中放置在该目录下。
 * - 将配置文件、缓存等数据按照系统规范分别放置在 `.local`、`.cache` 等目录中。
 *
 * 本工具通过 SPI 机制加载接口实现，由调用者通过工程依赖选择上述两种风格中的一种。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
interface AppDataProvider {

    /**
     * 获取应用数据目录。
     *
     * @param[appName] 应用名称。
     * @param[type] 数据类型。
     * @return 目录路径。
     */
    fun getDataPath(appName: String, type: AppDataType): String
}
