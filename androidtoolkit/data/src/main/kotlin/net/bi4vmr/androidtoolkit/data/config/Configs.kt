package net.bi4vmr.androidtoolkit.data.config

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * 配置项。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object Configs {

    /*
     * ----- 用户设置 -----
     */

    val COMMON_DARK_MODE = intPreferencesKey("common_dark_mode")

    val COMMON_NODE_NAME = stringPreferencesKey("common_node_name")

    val COMMON_OUTPUT_PATH = stringPreferencesKey("common_output_path")

    val ADB_EXEC_MODE = intPreferencesKey("adb_exec_mode")

    val ADB_EXEC_PATH_USER = stringPreferencesKey("adb_exec_path_user")

    val PROXY_START_ON_INIT = booleanPreferencesKey("proxy_start_on_init")

    val PROXY_INTERFACE = stringPreferencesKey("proxy_interface")

    val PROXY_PORT = intPreferencesKey("proxy_port")

    val PROXY_TLS = booleanPreferencesKey("proxy_tls")


    /*
     * ----- 内部配置 -----
     */

    /**
     * 用户上次选择的设备。
     */
    val INTERNAL_PREFERRED_SN = stringPreferencesKey("internal_preferred_sn")

    /**
     * 最近读取的文件目录。
     *
     * 用于设置文件选择器的初始路径，便于用户操作。
     */
    val INTERNAL_PATH_LAST_USE_READ = stringPreferencesKey("internal_path_last_use_read")

    /**
     * 最近保存的文件目录。
     *
     * 用于设置文件选择器的初始路径，便于用户操作。
     */
    val INTERNAL_PATH_LAST_USE_SAVE = stringPreferencesKey("internal_path_last_use_save")

    /**
     * 文件上传：本地路径。
     */
    val INTERNAL_PATH_PUSH_LOCAL = stringPreferencesKey("internal_path_push_local")

    /**
     * 文件上传：目标路径。
     */
    val INTERNAL_PATH_PUSH_REMOTE = stringPreferencesKey("internal_path_push_remote")

    /**
     * 窗口宽度（单位：`dp`）。
     */
    val INTERNAL_WINDOW_WIDTH = intPreferencesKey("internal_window_width")

    /**
     * 窗口高度（单位：`dp`）。
     */
    val INTERNAL_WINDOW_HEIGHT = intPreferencesKey("internal_window_height")

    /**
     * 窗口位置（X 坐标）。
     */
    val INTERNAL_WINDOW_POSITION_X = intPreferencesKey("internal_window_position_x")

    /**
     * 窗口位置（Y 坐标）。
     */
    val INTERNAL_WINDOW_POSITION_Y = intPreferencesKey("internal_window_position_y")

    /**
     * 窗口是否最大化。
     */
    val INTERNAL_WINDOW_MAXIMIZED = booleanPreferencesKey("internal_window_maximized")
}
