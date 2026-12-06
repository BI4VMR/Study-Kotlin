package net.bi4vmr.tool.kotlin.file.userdata

import org.slf4j.LoggerFactory
import java.util.ServiceLoader

/**
 * 桌面端用户数据目录提供者加载器。
 *
 * 通过 SPI 机制加载 [UserDataProvider] 实现。应用只需在依赖中引入一个实现模块即可，
 * 例如 `userdata_desktop_dotdir` 或 `userdata_desktop_standard`。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
internal object DesktopUserDataProviderLoader {

    private val logger = LoggerFactory.getLogger(DesktopUserDataProviderLoader::class.java)

    /**
     * SPI 提供者。
     *
     * 首次访问时加载；未找到实现时为空值。
     */
    private val provider: UserDataProvider? by lazy {
        val iterator = ServiceLoader.load(UserDataProvider::class.java).iterator()
        if (!iterator.hasNext()) {
            logger.warn("No UserDataProvider found! Please add a userdata desktop implementation module.")
            return@lazy null
        }

        val result = iterator.next()
        logger.info("UserDataProvider [{}] loaded.", result.javaClass.name)
        if (iterator.hasNext()) {
            logger.warn("Multiple UserDataProvider found, only the first one will be used.")
        }
        result
    }

    /**
     * 获取应用用户数据目录。
     *
     * @param[appName] 应用名称。
     * @param[type] 目录类型。
     * @return 目录的绝对路径。
     */
    fun getDirectory(appName: String, type: UserDataDirectory): String? {
        return provider?.getDirectory(appName, type)
    }
}
