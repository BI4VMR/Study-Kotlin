package net.bi4vmr.tool.kotlin.file.userdata

import org.slf4j.LoggerFactory
import java.util.ServiceLoader

/**
 * 桌面端用户数据目录提供者加载器。
 *
 * 通过 SPI 机制加载 [AppDataProvider] 实现。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
internal object AppDataSPILoader {

    private val logger = LoggerFactory.getLogger(AppDataSPILoader::class.java)

    private var provider: AppDataProvider? = findProvider()


    private fun findProvider(): AppDataProvider? {
        val iterator = ServiceLoader.load(AppDataProvider::class.java).iterator()
        if (!iterator.hasNext()) {
            logger.warn("No UserDataProvider found! Please add a userdata implementation module.")
            return null
        }

        // 如果存在多个实现，仅选择第一个。
        val result = iterator.next()
        logger.info("UserDataProvider [{}] loaded.", result.javaClass.simpleName)
        return result
    }

    fun requireProvider(): AppDataProvider {
        return provider
            ?: throw RuntimeException("No UserDataProvider found! Please add a userdata implementation module.")
    }
}
