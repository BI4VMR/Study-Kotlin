package net.bi4vmr.androidtoolkit.data.file

import net.bi4vmr.tool.java.common.base.file.FileUtil
import net.bi4vmr.tool.kotlin.external.adb.common.util.ADBExecutableHelper
import net.bi4vmr.tool.kotlin.file.userdata.AppDataType
import net.bi4vmr.tool.kotlin.file.userdata.UserDataUtil
import java.io.File

/**
 * 文件管理。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object FileManager {

    /**
     * 用户数据目录名称。
     *
     * TODO 正式版需移除后缀。
     */
    private const val APP_NAME: String = "AndroidToolkit_Exp"

    /**
     * 数据库目录。
     */
    private const val DIR_DB: String = "Database"


    /**
     * 初始化。
     */
    fun init() {
        getDBDir().mkdir()
    }

    /**
     * 获取应用程序资源目录。
     *
     * @return 资源目录。
     */
    fun getResourcesDir(): File {
        val path = System.getProperty("compose.application.resources.dir") ?: FileUtil.PATH_INVALID
        return File(path)
    }

    fun getInternalADBExecFile(): File {
        return File(getResourcesDir(), "adb/${ADBExecutableHelper.getPlatformExecutableName()}")
    }

    fun getInternalScrcpyServerFile(): File {
        return File(getResourcesDir(), "scrcpy-server-v5.0.1")
    }

    fun getInternalShellTransferFile(): File {
        return File(getResourcesDir(), "shellbridge.jar")
    }

    fun getConfigDir(): File {
        val path = UserDataUtil.getAppDataPath(APP_NAME, AppDataType.CONFIG)
        return File(path)
    }

    fun getDataDir(): File {
        val path = UserDataUtil.getAppDataPath(APP_NAME, AppDataType.DATA)
        return File(path)
    }

    fun getCacheDir(): File {
        val path = UserDataUtil.getAppDataPath(APP_NAME, AppDataType.CACHE)
        return File(path)
    }

    fun getDBDir(): File {
        return File(getDataDir(), DIR_DB)
    }

    /**
     * 获取配置文件。
     *
     * @return 文件。
     */
    fun getConfigFile(): File = File(getConfigDir(), "config.preferences_pb")

    /**
     * 获取数据库文件。
     *
     * @return 文件。
     */
    fun getMainDBFile(): File = File(getDBDir(), "main.db")

    /**
     * 获取内置 SSL 证书。
     *
     * @return 证书文件。
     */
    fun getSSLCertFile(): File = File(getDataDir(), "cert.jks")
}
