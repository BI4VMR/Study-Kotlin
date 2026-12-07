package net.bi4vmr.tool.kotlin.file.userdata

import net.bi4vmr.tool.java.common.base.system.SystemUtil
import java.io.File

/**
 * 应用程序数据目录实现：主目录集中管理。
 *
 * 将配置、数据和缓存文件统一放置在 `<用户主目录>/.<应用程序名称>` 目录下。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class HomeDataProvider : AppDataProvider {

    override fun getDataPath(appName: String, type: AppDataType): String {
        val appDir = File(SystemUtil.getUserHome(), ".$appName")
        val directory = when (type) {
            AppDataType.CONFIG -> File(appDir, "config")
            AppDataType.DATA -> File(appDir, "data")
            AppDataType.CACHE -> File(appDir, "cache")
        }

        return directory.absolutePath
    }
}
