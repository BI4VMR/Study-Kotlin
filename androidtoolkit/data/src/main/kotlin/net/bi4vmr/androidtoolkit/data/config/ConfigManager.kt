package net.bi4vmr.androidtoolkit.data.config

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.base.constants.ConfigDefaults
import net.bi4vmr.androidtoolkit.base.enums.ADBExecFileMode
import net.bi4vmr.androidtoolkit.base.enums.DarkMode
import net.bi4vmr.tool.java.common.base.net.NetUtil
import java.io.File


/**
 * 配置管理。
 *
 * 基于 AndroidX DataStore 存储键值对配置项。
 *
 * @param[file] 配置文件。扩展名应为 `preferences_pb` 。
 * @param[taskScope] 任务作用域。
 */
class ConfigManager(

    /**
     * 配置文件。
     */
    file: File,

    /**
     * 任务作用域。
     */
    taskScope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
) {

    /**
     * AndroidX DataStore.
     */
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(scope = taskScope) {
        file
    }


    /* ----- 用户设置 ----- */

    val darkModeFlow: Flow<DarkMode> =
        dataStore.data.map {
            val code = it[Configs.COMMON_DARK_MODE] ?: DarkMode.AUTO.code
            DarkMode.fromCode(code)
        }

    val nodeNameFlow: Flow<String> =
        dataStore.data.map {
            it[Configs.COMMON_NODE_NAME] ?: ""
        }

    val outputPathFlow: Flow<File> =
        dataStore.data.map {
            val path = it[Configs.COMMON_OUTPUT_PATH] ?: ConfigDefaults.COMMON_OUTPUT_PATH
            File(path)
        }

    val adbExecFileModeFlow: Flow<ADBExecFileMode> =
        dataStore.data.map {
            val code = it[Configs.ADB_EXEC_MODE] ?: ConfigDefaults.ADB_EXEC_MODE
            ADBExecFileMode.fromCode(code)
        }

    val adbExecFileOfUser: Flow<File?> =
        dataStore.data.map {
            val path = it[Configs.ADB_EXEC_PATH_USER]
            if (path.isNullOrBlank()) null else File(path)
        }

    val proxyStartOnInitFlow: Flow<Boolean> =
        dataStore.data.map {
            it[Configs.PROXY_START_ON_INIT] ?: ConfigDefaults.PROXY_START_ON_INIT
        }

    val proxyInterfaceFlow: Flow<String> =
        dataStore.data.map {
            it[Configs.PROXY_INTERFACE] ?: ConfigDefaults.PROXY_INTERFACE
        }

    val proxyPortFlow: Flow<Int> =
        dataStore.data.map {
            it[Configs.PROXY_PORT] ?: ConfigDefaults.PROXY_PORT
        }

    val proxyTLSFlow: Flow<Boolean> =
        dataStore.data.map {
            it[Configs.PROXY_TLS] ?: ConfigDefaults.PROXY_TLS
        }


    /* ----- 内部配置 ----- */

    val preferredSNFlow: Flow<String?> =
        dataStore.data.map {
            it[Configs.INTERNAL_PREFERRED_SN]
        }

    val pathLastUseReadFlow: Flow<File> =
        dataStore.data.map {
            val path = it[Configs.INTERNAL_PATH_LAST_USE_READ] ?: ConfigDefaults.INTERNAL_PATH_LAST_USE
            File(path)
        }

    val pathLastUseSaveFlow: Flow<File> =
        dataStore.data.map {
            val path = it[Configs.INTERNAL_PATH_LAST_USE_SAVE] ?: ConfigDefaults.INTERNAL_PATH_LAST_USE
            File(path)
        }

    val pathPushLocalFlow: Flow<String> =
        dataStore.data.map {
            it[Configs.INTERNAL_PATH_PUSH_LOCAL] ?: ""
        }

    val pathPushRemoteFlow: Flow<String> =
        dataStore.data.map {
            it[Configs.INTERNAL_PATH_PUSH_REMOTE] ?: ""
        }

    val windowWidthFlow: Flow<Int> =
        dataStore.data.map {
            it[Configs.INTERNAL_WINDOW_WIDTH] ?: ConfigDefaults.INTERNAL_WINDOW_WIDTH
        }

    val windowHeightFlow: Flow<Int> =
        dataStore.data.map {
            it[Configs.INTERNAL_WINDOW_HEIGHT] ?: ConfigDefaults.INTERNAL_WINDOW_HEIGHT
        }

    val windowPositionXFlow: Flow<Int> =
        dataStore.data.map {
            it[Configs.INTERNAL_WINDOW_POSITION_X] ?: -1
        }

    val windowPositionYFlow: Flow<Int> =
        dataStore.data.map {
            it[Configs.INTERNAL_WINDOW_POSITION_Y] ?: -1
        }

    val windowMaximizedFlow: Flow<Boolean> =
        dataStore.data.map {
            it[Configs.INTERNAL_WINDOW_MAXIMIZED] ?: ConfigDefaults.INTERNAL_WINDOW_MAXIMIZED
        }


    init {
        taskScope.launch {
            // 如果节点名称为空，则使用主机名。
            if (getNodeName().isEmpty()) {
                setNodeName(NetUtil.getHostName())
            }
        }
    }


    /* ----- 用户设置 ----- */

    suspend fun getDarkMode(): DarkMode = darkModeFlow.first()

    suspend fun setDarkMode(mode: DarkMode) {
        dataStore.edit { it[Configs.COMMON_DARK_MODE] = mode.code }
    }

    suspend fun getNodeName(): String =
        nodeNameFlow.first()

    suspend fun setNodeName(name: String) {
        dataStore.edit { it[Configs.COMMON_NODE_NAME] = name }
    }

    suspend fun getOutputPath(): File = outputPathFlow.first()

    suspend fun setOutputPath(file: File) {
        dataStore.edit {
            it[Configs.COMMON_OUTPUT_PATH] = file.absolutePath
        }
    }

    suspend fun getADBExecFileMode(): ADBExecFileMode =
        adbExecFileModeFlow.first()

    suspend fun getADBExecFileOfUser(): File? =
        adbExecFileOfUser.first()

    suspend fun setADBExecMode(mode: ADBExecFileMode) {
        dataStore.edit { it[Configs.ADB_EXEC_MODE] = mode.code }
    }

    suspend fun setADBExecFileOfUser(file: File) {
        dataStore.edit { it[Configs.ADB_EXEC_PATH_USER] = file.absolutePath }
    }

    suspend fun getProxyStartOnInit(): Boolean = proxyStartOnInitFlow.first()

    suspend fun setProxyStartOnInit(enabled: Boolean) {
        dataStore.edit { it[Configs.PROXY_START_ON_INIT] = enabled }
    }

    suspend fun getProxyInterface(): String = proxyInterfaceFlow.first()

    suspend fun setProxyInterface(address: String) {
        dataStore.edit { it[Configs.PROXY_INTERFACE] = address }
    }

    suspend fun getProxyPort(): Int = proxyPortFlow.first()

    suspend fun setProxyPort(port: Int) {
        dataStore.edit { it[Configs.PROXY_PORT] = port }
    }

    suspend fun setProxyTLS(enable: Boolean) {
        dataStore.edit { it[Configs.PROXY_TLS] = enable }
    }

    suspend fun getProxyTLS(): Boolean = proxyTLSFlow.first()


    /* ----- 内部配置 ----- */

    suspend fun getPreferredSN(): String? = preferredSNFlow.first()

    suspend fun setPreferredSN(sn: String?) {
        dataStore.edit {
            if (sn == null) {
                it.remove(Configs.INTERNAL_PREFERRED_SN)
            } else {
                it[Configs.INTERNAL_PREFERRED_SN] = sn
            }
        }
    }

    suspend fun getPathLastUseRead(): File = pathLastUseReadFlow.first()

    suspend fun setPathLastUseRead(file: File) {
        dataStore.edit {
            it[Configs.INTERNAL_PATH_LAST_USE_READ] = file.absolutePath
        }
    }

    suspend fun getPathLastUseSave(): File = pathLastUseSaveFlow.first()

    suspend fun setPathLastUseSave(file: File) {
        dataStore.edit {
            it[Configs.INTERNAL_PATH_LAST_USE_SAVE] = file.absolutePath
        }
    }

    suspend fun getPathPushLocal(): String = pathPushLocalFlow.first()

    suspend fun setPathPushLocal(path: String) {
        dataStore.edit { it[Configs.INTERNAL_PATH_PUSH_LOCAL] = path }
    }

    suspend fun getPathPushRemote(): String = pathPushRemoteFlow.first()

    suspend fun setPathPushRemote(path: String) {
        dataStore.edit { it[Configs.INTERNAL_PATH_PUSH_REMOTE] = path }
    }

    suspend fun getWindowWidth(): Int = windowWidthFlow.first()

    suspend fun getWindowHeight(): Int = windowHeightFlow.first()

    suspend fun setWindowSize(width: Int, height: Int) {
        dataStore.edit {
            it[Configs.INTERNAL_WINDOW_WIDTH] = width
            it[Configs.INTERNAL_WINDOW_HEIGHT] = height
        }
    }

    suspend fun getWindowPositionX(): Int = windowPositionXFlow.first()

    suspend fun getWindowPositionY(): Int = windowPositionYFlow.first()

    suspend fun setWindowPosition(x: Int, y: Int) {
        dataStore.edit {
            it[Configs.INTERNAL_WINDOW_POSITION_X] = x
            it[Configs.INTERNAL_WINDOW_POSITION_Y] = y
        }
    }

    suspend fun getWindowMaximized(): Boolean = windowMaximizedFlow.first()

    suspend fun setWindowMaximized(maximized: Boolean) {
        dataStore.edit { it[Configs.INTERNAL_WINDOW_MAXIMIZED] = maximized }
    }
}
