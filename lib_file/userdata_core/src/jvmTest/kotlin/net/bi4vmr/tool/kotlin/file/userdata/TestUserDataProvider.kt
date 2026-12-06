package net.bi4vmr.tool.kotlin.file.userdata

import java.io.File

/**
 * 测试用用户数据提供者。
 *
 * 采用点目录布局，便于验证 SPI 加载流程。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class TestUserDataProvider : UserDataProvider {

    override fun getDirectory(appName: String, type: DataType): String? {
        val appDir = File(System.getProperty("user.home"), ".$appName")
        val directory = when (type) {
            DataType.CONFIG -> File(appDir, "config")
            DataType.DATA -> File(appDir, "data")
            DataType.CACHE -> File(appDir, "cache")
        }
        return directory.absolutePath
    }
}
