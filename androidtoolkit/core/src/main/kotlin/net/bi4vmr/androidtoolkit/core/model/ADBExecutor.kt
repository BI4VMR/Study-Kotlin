package net.bi4vmr.androidtoolkit.core.model

import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.androidtoolkit.core.common.ExecutorType
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFileTransferListener
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFolderTransferListener
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBScreenRecordListener
import net.bi4vmr.tool.kotlin.external.adb.common.enums.ConnectionType
import net.bi4vmr.tool.kotlin.external.adb.common.enums.PackageType
import net.bi4vmr.tool.kotlin.external.adb.common.enums.ServiceState
import net.bi4vmr.tool.kotlin.external.adb.common.exceptions.ADBException
import net.bi4vmr.tool.kotlin.external.adb.common.model.*
import java.io.File
import java.io.IOException

/**
 * ADB 执行器公共能力接口。
 *
 * 本地与远程执行器通过该接口向上层提供统一的设备操作能力。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
interface ADBExecutor {

    /**
     * 初始化。
     */
    fun init() {}

    /**
     * 释放资源。
     *
     * 释放后可再次调用 [init] 重新连接。
     */
    fun release() {}

    /**
     * 获取执行器 ID。
     */
    fun getID(): String

    /**
     * 获取执行器类型。
     */
    fun getType(): ExecutorType

    /**
     * 获取执行器名称。
     */
    suspend fun getDisplayName(): String

    /**
     * Flow：执行器状态。
     */
    fun getStateFlow(): StateFlow<ServiceState>

    /**
     * Flow：错误信息。
     */
    fun getExceptionFlow(): StateFlow<Exception?>

    /**
     * Flow：设备列表。
     */
    fun getDevicesFlow(): StateFlow<List<ADBDevice>>


    /*
     * ----- 常用命令 -----
     */

    /**
     * 执行 ADB Shell 命令并获取文本消息。
     *
     * @param[sn] 设备序列号。
     * @param[command] 命令语句。
     * @return 命令输出文本。若出现异常则返回空值。
     */
    suspend fun runForText(sn: String, command: String): String?

    fun openShell(sn: String)

    /**
     * 切换为 Root 权限。
     *
     * @param[sn] 设备序列号。
     */
    suspend fun root(sn: String)

    /**
     * 重启。
     *
     * @param[sn] 设备序列号。
     * @param[option] 附加命令，可以携带 `recovery`、`bootloader` 等选项，默认为空。
     * @return 状态码。若出现异常则返回 `-1`。
     */
    suspend fun reboot(sn: String, option: String = ""): Int

    /**
     * 打开系统设置界面。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。
     */
    suspend fun openSettings(sn: String)

    /**
     * 打开开发者模式界面。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。
     */
    suspend fun openDevelopmentSettings(sn: String)


    /*
     * ----- 设备信息 -----
     */

    /**
     * 获取设备制造商。
     *
     * @param[sn] 设备序列号。
     * @return 制造商。若设备未声明则为空字符串。
     */
    suspend fun getManufacturer(sn: String): String

    /**
     * 获取设备品牌。
     *
     * @param[sn] 设备序列号。
     * @return 品牌。若设备未声明则为空字符串。
     */
    suspend fun getBrand(sn: String): String

    /**
     * 获取设备型号。
     *
     * @param[sn] 设备序列号。
     * @return 型号。若设备未声明则为空字符串。
     */
    suspend fun getModel(sn: String): String

    /**
     * 获取设备 Android 系统版本。
     *
     * @param[sn] 设备序列号。
     * @return 系统版本号。若设备未声明则为空字符串。
     */
    suspend fun getOSVersion(sn: String): String

    /**
     * 获取设备 Android API Level 。
     *
     * @param[sn] 设备序列号。
     * @return API Level 。若设备未声明则为空字符串。
     */
    suspend fun getAPILevel(sn: String): String

    /**
     * 获取设备名称。
     *
     * @param[sn] 设备序列号。
     * @param[fallback] 获取失败时的名称。
     * @return 设备名称。
     */
    suspend fun getDeviceName(sn: String, fallback: String): String

    /**
     * 获取设备类型。
     *
     * @param[sn] 设备序列号。
     * @return 设备类型。若设备不存在或出现异常则返回空值。
     */
    suspend fun getDeviceType(sn: String): ConnectionType?


    /*
     * ----- 图形界面 -----
     */

    /**
     * 获取设备的显示屏信息列表。
     *
     * @param[sn] 设备序列号。
     * @return 显示屏信息列表，若出现异常则返回空列表。
     */
    suspend fun getDisplays(sn: String): List<DisplayInfo>

    /**
     * 获取显示屏分辨率。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏逻辑 ID 。为空值时表示默认显示屏。
     * @return 分辨率信息。若出现异常或显示屏不存在则返回空值。
     */
    suspend fun getDisplaySize(sn: String, displayID: String): DisplaySize?

    /**
     * 设置显示屏分辨率。
     *
     * @param[sn] 设备序列号。
     * @param[width] 宽度。
     * @param[height] 高度。
     * @param[displayID] 显示屏逻辑 ID 。为空值时表示默认显示屏。
     * @return `true` 表示操作成功； `false` 表示操作失败。
     */
    suspend fun setDisplaySize(sn: String, width: Int, height: Int, displayID: String): Boolean

    /**
     * 还原显示屏分辨率。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏逻辑 ID 。为空值时表示默认显示屏。
     * @return `true` 表示操作成功； `false` 表示操作失败。
     */
    suspend fun resetDisplaySize(sn: String, displayID: String): Boolean

    /**
     * 获取显示屏像素密度。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏逻辑 ID 。为空值时表示默认显示屏。
     * @return 密度信息。若出现异常则返回空值。
     */
    suspend fun getDisplayDensity(sn: String, displayID: String): DisplayDensity?

    /**
     * 设置显示屏像素密度。
     *
     * @param[sn] 设备序列号。
     * @param[density] 密度。
     * @param[displayID] 显示屏逻辑 ID 。为空值时表示默认显示屏。
     * @return `true` 表示操作成功； `false` 表示操作失败。
     */
    suspend fun setDisplayDensity(sn: String, density: Int, displayID: String): Boolean

    /**
     * 还原显示屏像素密度。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏逻辑 ID 。为空值时表示默认显示屏。
     * @return `true` 表示操作成功； `false` 表示操作失败。
     */
    suspend fun resetDisplayDensity(sn: String, displayID: String): Boolean

    /**
     * 获取 Activity 列表。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏逻辑 ID 。为空值时列出所有显示屏的 Activity 。
     * @return Activity 列表，若出现异常则返回空列表。
     */
    suspend fun getActivities(sn: String, displayID: String?): List<ActivityInfo>

    /**
     * 获取窗口列表。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏逻辑 ID 。为空值时列出所有显示屏的窗口。
     * @return 窗口列表，若出现异常则返回空列表。
     */
    suspend fun getWindows(sn: String, displayID: String?): List<WindowInfo>

    /**
     * 获取全局焦点信息。
     *
     * Android 9 及更低版本多屏 API 不完善，焦点所在屏幕始终为 `0`。
     *
     * @param[sn] 设备序列号。
     * @return 全局焦点信息。
     */
    suspend fun getGlobalFocusInfo(sn: String): FocusInfo

    suspend fun screenshot(sn: String, file: File, displayID: String)

    /**
     * 录制屏幕并保存至 PC 存储设备。
     *
     * 挂起直到录制结束且文件保存完毕，录制中途可通过 [ADBScreenRecordListener.notifyStop] 停止。
     *
     * @param[sn] 设备序列号。
     * @param[file] PC 端目标文件。
     * @param[displayID] 显示屏 ID。
     * @param[listener] 事件监听器。
     */
    suspend fun screenrecord(
        sn: String,
        file: File,
        displayID: String,
        listener: ADBScreenRecordListener? = null
    )


    /*
     * ----- 文件系统 -----
     */

    /**
     * 列出目录内容。
     *
     * @param[sn] 设备序列号。
     * @param[path] 目录节点。默认值为根目录 `/`。
     * @return 文件节点列表。
     */
    suspend fun listFiles(sn: String, path: String = "/"): List<FileNode>

    /**
     * 解析符号链接。
     *
     * @param[sn] 设备序列号。
     * @param[link] 链接节点。
     * @return 目标节点。
     * @throws[ADBException] 操作失败。
     * @throws[IOException] ADB 进程启动失败。例如：ADB 可执行文件不存在。
     * @throws[InterruptedException] 等待目标进程完成时收到中断信号。
     */
    suspend fun resolveSymbolLink(sn: String, link: FileNode): FileNode

    /**
     * 创建目录。
     *
     * @param[sn] 设备序列号。
     * @param[path] 目标路径。
     * @param[recursive] 若父目录不存在，是否递归创建它们。默认开启递归创建。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    suspend fun createFolder(sn: String, path: String, recursive: Boolean = true)

    /**
     * 删除文件或目录。
     *
     * @param[sn] 设备序列号。
     * @param[path] 目标路径。
     * @param[recursive] 若目标是目录，是否递归删除所有内容。默认开启递归删除。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    suspend fun deleteFile(sn: String, path: String, recursive: Boolean = true)

    /**
     * 移动文件或目录。
     *
     * 将设备上的源路径移动到目标路径。遵循 GNU `mv` 命令的语法，若目标文件已存在，将被覆盖；若目标路径是目录，源节点将被移动到该目录下。
     *
     * @param[sn] 设备序列号。
     * @param[src] 源路径。
     * @param[dst] 目标路径。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    suspend fun moveFile(sn: String, src: String, dst: String)

    /**
     * 重命名文件或目录。
     *
     * 简化方法，仅修改文件名，不改变目录路径。其他行为详见 [moveFile] 方法。
     *
     * @param[sn] 设备序列号。
     * @param[path] 原路径。
     * @param[newName] 新名称（仅文件名，不包含目录路径）。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    suspend fun renameFile(sn: String, path: String, newName: String)

    suspend fun pushFile(
        sn: String,
        local: String,
        remote: String,
        refreshMediaDB: Boolean = true,
        listener: ADBFileTransferListener? = null
    )

    suspend fun pushFolder(
        sn: String,
        local: String,
        remote: String,
        listener: ADBFolderTransferListener? = null
    )

    suspend fun pullFile(
        sn: String,
        remote: String,
        local: String,
        listener: ADBFileTransferListener? = null
    )

    suspend fun pullFolder(
        sn: String,
        remote: String,
        local: String,
        listener: ADBFolderTransferListener? = null
    )

    /**
     * 将系统分区挂载为可写。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。
     */
    suspend fun remount(sn: String)


    /*
     * ----- 软件包管理 -----
     */

    /**
     * 获取软件包列表。
     *
     * @param[sn] 设备序列号。
     * @param[type] 类型筛选条件。
     * @return 包名列表。永不为空值，命令执行异常时返回空列表。
     */
    suspend fun listPackages(sn: String, type: PackageType): List<String>
}
