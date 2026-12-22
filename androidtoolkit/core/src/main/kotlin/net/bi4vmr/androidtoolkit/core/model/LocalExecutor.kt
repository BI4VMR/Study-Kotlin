package net.bi4vmr.androidtoolkit.core.model

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.StateFlow
import net.bi4vmr.androidtoolkit.core.common.ExecutorType
import net.bi4vmr.tool.java.common.base.id.IDUtil
import net.bi4vmr.tool.kotlin.external.adb.ADBController
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFileTransferListener
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFolderTransferListener
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBScreenRecordListener
import net.bi4vmr.tool.kotlin.external.adb.common.enums.ConnectionType
import net.bi4vmr.tool.kotlin.external.adb.common.enums.PackageType
import net.bi4vmr.tool.kotlin.external.adb.common.enums.ServiceState
import net.bi4vmr.tool.kotlin.external.adb.common.model.*
import net.bi4vmr.tool.kotlin.external.adb.common.util.ADBCLIUtil
import net.bi4vmr.tool.kotlin.external.adb.ktx.ADBObserver
import java.io.File

/**
 * 本地执行器。
 *
 * 使用本地 ADB 进程操作本机连接的设备。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object LocalExecutor : ADBExecutor {

    private val adbObserver: ADBObserver = ADBObserver()

    private var taskScope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())


    override fun init() {
        adbObserver.init()
        taskScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        taskScope.launch {
            ADBController.init()
        }
    }

    override fun release() {
        taskScope.cancel()

        adbObserver.terminate()
        ADBController.terminate()
    }

    // 本地执行器固定返回无效 ID
    override fun getID(): String = IDUtil.UUID_NL_INVALID

    override fun getType(): ExecutorType = ExecutorType.LOCAL

    override suspend fun getDisplayName(): String = "本地"

    override fun getStateFlow(): StateFlow<ServiceState> = adbObserver.serviceStateFlow

    override fun getExceptionFlow(): StateFlow<Exception?> = adbObserver.serviceErrorFlow

    override fun getDevicesFlow(): StateFlow<List<ADBDevice>> = adbObserver.devicesFlow


    /*
     * ----- 常用命令 -----
     */

    override suspend fun runForText(sn: String, command: String): String? = withContext(Dispatchers.IO) {
        ADBCLIUtil.runForText(sn, command)
    }

    override fun openShell(sn: String) {
        ADBCLIUtil.openShell(sn)
    }

    override suspend fun root(sn: String) = withContext(Dispatchers.IO) {
        ADBCLIUtil.root(sn)
    }

    override suspend fun reboot(sn: String, option: String): Int =
        ADBCLIUtil.reboot(sn, option)

    override suspend fun openSettings(sn: String) = withContext(Dispatchers.IO) {
        ADBCLIUtil.openSettings(sn)
    }

    override suspend fun openDevelopmentSettings(sn: String) = withContext(Dispatchers.IO) {
        ADBCLIUtil.openDevelopmentSettings(sn)
    }


    /*
     * ----- 设备信息 -----
     */

    override suspend fun getManufacturer(sn: String): String = withContext(Dispatchers.IO) {
        ADBCLIUtil.getManufacturer(sn)
    }

    override suspend fun getBrand(sn: String): String = withContext(Dispatchers.IO) {
        ADBCLIUtil.getBrand(sn)
    }

    override suspend fun getModel(sn: String): String = withContext(Dispatchers.IO) {
        ADBCLIUtil.getModel(sn)
    }

    override suspend fun getOSVersion(sn: String): String = withContext(Dispatchers.IO) {
        ADBCLIUtil.getOSVersion(sn)
    }

    override suspend fun getAPILevel(sn: String): String = withContext(Dispatchers.IO) {
        ADBCLIUtil.getAPILevel(sn)
    }

    override suspend fun getDeviceName(sn: String, fallback: String): String = withContext(Dispatchers.IO) {
        ADBController.getDevice(sn)?.getName(fallback) ?: fallback
    }

    override suspend fun getDeviceType(sn: String): ConnectionType? = withContext(Dispatchers.IO) {
        ADBController.getDevice(sn)?.getType()
    }


    /*
     * ----- 图形界面 -----
     */

    override suspend fun getDisplays(sn: String): List<DisplayInfo> = withContext(Dispatchers.IO) {
        ADBCLIUtil.getDisplays(sn)
    }

    override suspend fun getDisplaySize(sn: String, displayID: String): DisplaySize? =
        withContext(Dispatchers.IO) { ADBCLIUtil.getDisplaySize(sn, displayID) }

    override suspend fun setDisplaySize(sn: String, width: Int, height: Int, displayID: String): Boolean =
        withContext(Dispatchers.IO) { ADBCLIUtil.setDisplaySize(sn, width, height, displayID) }

    override suspend fun resetDisplaySize(sn: String, displayID: String): Boolean =
        withContext(Dispatchers.IO) { ADBCLIUtil.resetDisplaySize(sn, displayID) }

    override suspend fun getDisplayDensity(sn: String, displayID: String): DisplayDensity? =
        withContext(Dispatchers.IO) { ADBCLIUtil.getDisplayDensity(sn, displayID) }

    override suspend fun setDisplayDensity(sn: String, density: Int, displayID: String): Boolean =
        withContext(Dispatchers.IO) { ADBCLIUtil.setDisplayDensity(sn, density, displayID) }

    override suspend fun resetDisplayDensity(sn: String, displayID: String): Boolean =
        withContext(Dispatchers.IO) { ADBCLIUtil.resetDisplayDensity(sn, displayID) }

    override suspend fun getActivities(sn: String, displayID: String?): List<ActivityInfo> =
        withContext(Dispatchers.IO) { ADBCLIUtil.getActivities(sn, displayID) }

    override suspend fun getWindows(sn: String, displayID: String?): List<WindowInfo> =
        withContext(Dispatchers.IO) { ADBCLIUtil.getWindows(sn, displayID) }

    override suspend fun getGlobalFocusInfo(sn: String): FocusInfo =
        withContext(Dispatchers.IO) { ADBCLIUtil.getGlobalFocusInfo(sn) }

    override suspend fun screenshot(sn: String, file: File, displayID: String) =
        withContext(Dispatchers.IO) { ADBCLIUtil.screenshot(sn, file, displayID) }

    override suspend fun screenrecord(
        sn: String,
        file: File,
        displayID: String,
        listener: ADBScreenRecordListener?
    ) = withContext(Dispatchers.IO) {
        ADBCLIUtil.screenrecord(sn = sn, file = file, displayID = displayID, listener = listener)
    }


    /*
     * ----- 文件管理 -----
     */

    override suspend fun listFiles(sn: String, path: String): List<FileNode> = withContext(Dispatchers.IO) {
        val device = ADBController.getDevice(sn) ?: return@withContext emptyList()
        return@withContext device.listFiles(path)
    }

    override suspend fun resolveSymbolLink(sn: String, link: FileNode): FileNode = withContext(Dispatchers.IO) {
        return@withContext ADBCLIUtil.resolveSymbolLink(sn, link)
    }

    override suspend fun createFolder(sn: String, path: String, recursive: Boolean) =
        withContext(Dispatchers.IO) {
            ADBController.requireDevice(sn).createFolder(path, recursive)
        }

    override suspend fun deleteFile(sn: String, path: String, recursive: Boolean) =
        withContext(Dispatchers.IO) {
            ADBController.requireDevice(sn).deleteFile(path, recursive)
        }

    override suspend fun moveFile(sn: String, src: String, dst: String) =
        withContext(Dispatchers.IO) {
            ADBController.requireDevice(sn).moveFile(src, dst)
        }

    override suspend fun renameFile(sn: String, path: String, newName: String) =
        withContext(Dispatchers.IO) {
            ADBController.requireDevice(sn).renameFile(path, newName)
        }

    override suspend fun pushFile(
        sn: String,
        local: String,
        remote: String,
        refreshMediaDB: Boolean,
        listener: ADBFileTransferListener?
    ) {
        val device = ADBController.requireDevice(sn)
        device.pushFile(local, remote, refreshMediaDB, listener)
    }

    override suspend fun pushFolder(
        sn: String,
        local: String,
        remote: String,
        listener: ADBFolderTransferListener?
    ) {
        val device = ADBController.requireDevice(sn)
        device.pushFolder(local, remote, listener)
    }

    override suspend fun pullFile(
        sn: String,
        remote: String,
        local: String,
        listener: ADBFileTransferListener?
    ) {
        val device = ADBController.requireDevice(sn)
        device.pullFile(remote, local, listener)
    }

    override suspend fun pullFolder(
        sn: String,
        remote: String,
        local: String,
        listener: ADBFolderTransferListener?
    ) {
        val device = ADBController.requireDevice(sn)
        device.pullFolder(remote, local, listener)
    }

    override suspend fun remount(sn: String) = withContext(Dispatchers.IO) {
        ADBCLIUtil.remount(sn)
    }

    /*
     * ----- 软件包管理 -----
     */

    override suspend fun listPackages(sn: String, type: PackageType): List<String> = withContext(Dispatchers.IO) {
        ADBCLIUtil.listPackages(sn, type)
    }
}
