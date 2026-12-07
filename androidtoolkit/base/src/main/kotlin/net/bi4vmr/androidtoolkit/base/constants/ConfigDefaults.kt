package net.bi4vmr.androidtoolkit.base.constants

import net.bi4vmr.androidtoolkit.base.enums.ADBExecFileMode
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.constants.Constants
import net.bi4vmr.tool.kotlin.file.userdata.KnownDataType
import net.bi4vmr.tool.kotlin.file.userdata.UserDataUtil

/**
 * 配置项默认值。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object ConfigDefaults {

    const val COMMON_NODE_NAME: String = "AndroidToolkit"

    val COMMON_OUTPUT_PATH: String = UserDataUtil.getKnownDataPath(KnownDataType.DOWNLOAD)

    val ADB_EXEC_MODE: Int = ADBExecFileMode.INTERNAL.code

    const val PROXY_START_ON_INIT: Boolean = true

    const val PROXY_INTERFACE: String = "0.0.0.0"

    const val PROXY_PORT: Int = Constants.PORT_SERVER_DEFAULT

    const val PROXY_TLS: Boolean = true


    /**
     * 最近使用的目录路径。
     */
    val INTERNAL_PATH_LAST_USE: String = UserDataUtil.getKnownDataPath(KnownDataType.DOWNLOAD)

    /**
     * 窗口宽度（默认值与最小值）。
     */
    const val INTERNAL_WINDOW_WIDTH: Int = 680

    /**
     * 窗口高度（默认值与最小值）。
     */
    const val INTERNAL_WINDOW_HEIGHT: Int = 520

    /**
     * 窗口是否最大化。
     */
    const val INTERNAL_WINDOW_MAXIMIZED: Boolean = false
}
