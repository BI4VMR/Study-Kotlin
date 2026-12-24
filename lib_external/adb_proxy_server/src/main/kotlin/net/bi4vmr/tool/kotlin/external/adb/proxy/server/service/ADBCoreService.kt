package net.bi4vmr.tool.kotlin.external.adb.proxy.server.service

import net.bi4vmr.tool.java.common.base.file.FilePathUtil
import net.bi4vmr.tool.java.common.base.general.TextUtil
import net.bi4vmr.tool.java.common.base.system.CLIResult
import net.bi4vmr.tool.java.common.base.system.CLIUtil
import net.bi4vmr.tool.kotlin.external.adb.ADBController
import net.bi4vmr.tool.kotlin.external.adb.common.enums.ADBErrors
import net.bi4vmr.tool.kotlin.external.adb.common.exceptions.ADBException
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplayInfo
import net.bi4vmr.tool.kotlin.external.adb.common.util.ADBCLIUtil
import net.bi4vmr.tool.kotlin.external.adb.ktx.ADBObserver
import net.bi4vmr.tool.kotlin.external.adb.model.LocalDevice
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.constants.Constants
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.RemoteDevice
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.ServerInfo
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.dto.ADBFileTransferRequest
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.dto.BaseResponse
import net.bi4vmr.tool.kotlin.external.adb.proxy.server.ADBProxyServer
import org.slf4j.LoggerFactory
import java.io.IOException

/**
 * ADB 核心服务。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class ADBCoreService(
    private val server: ADBProxyServer
) {

    /**
     * 日志工具。
     */
    private val logger = LoggerFactory.getLogger(ADBCoreService::class.java)

    private val adbObserver: ADBObserver = ADBObserver()


    fun init() {
        adbObserver.init()
    }

    fun release() {
        adbObserver.terminate()
    }


    /*
     * ----- 基础功能 -----
     */

    /**
     * 获取服务端信息。
     *
     * @return 服务端信息。
     * @throws[IllegalArgumentException] 服务端未启动。
     */
    fun getServerInfo(): ServerInfo {
        val conf = server.getRunningConfig()
        requireNotNull(conf) { "Running config not found! have you call `start()` at first?" }
        return ServerInfo(conf.name, Constants.PROTOCOL_VERSION)
    }

    /**
     * 获取设备列表。
     *
     * @return 设备列表。
     */
    fun getDeviceList(): List<RemoteDevice> =
        ADBController
            .getDevices()
            .map { device ->
                RemoteDevice(device.getSN(), device.getState())
            }


    /*
     * ----- 常用命令 -----
     */

    fun runForStatus(sn: String, command: String): Int =
        ADBCLIUtil.runForStatus(sn, command)

    fun runForLines(sn: String, command: String, redirectError: Boolean): List<String> =
        ADBCLIUtil.runForLines(sn, command, redirectError)

    fun runForResult(sn: String, command: String, redirectError: Boolean): CLIResult =
        ADBCLIUtil.runForResult(sn, command, redirectError)

    fun getDeviceName(sn: String): BaseResponse<String> {
        return try {
            val name = requireDevice(sn).getName()
            BaseResponse(data = name)
        } catch (e: Exception) {
            BaseResponse(code = BaseResponse.CODE_FAILURE, message = e.message ?: "")
        }
    }

    fun getDeviceType(sn: String): BaseResponse<String> {
        return try {
            val state = requireDevice(sn).getState()
            BaseResponse(data = state.name)
        } catch (e: Exception) {
            BaseResponse(code = BaseResponse.CODE_FAILURE, message = e.message ?: "")
        }
    }

    fun root(sn: String): BaseResponse<String> {
        return try {
            ADBCLIUtil.root(sn)
            BaseResponse()
        } catch (e: ADBException) {
            BaseResponse(code = e.code, message = e.message ?: ADBErrors.UNKNOWN.message)
        } catch (e: Exception) {
            BaseResponse(code = BaseResponse.CODE_FAILURE, message = e.message ?: ADBErrors.UNKNOWN.message)
        }
    }

    fun remount(sn: String): BaseResponse<String> {
        return try {
            ADBCLIUtil.remount(sn)
            BaseResponse()
        } catch (e: ADBException) {
            BaseResponse(code = e.code, message = e.message ?: ADBErrors.UNKNOWN.message)
        } catch (e: Exception) {
            BaseResponse(code = BaseResponse.CODE_FAILURE, message = e.message ?: ADBErrors.UNKNOWN.message)
        }
    }


    /*
     * ----- 图形界面 -----
     */

    fun getDisplays(sn: String): List<DisplayInfo> =
        ADBCLIUtil.getDisplays(sn)

    /*
     * ----- 文件系统 -----
     */

    fun createFolder(sn: String, path: String, recursive: Boolean): BaseResponse<Boolean> {
        return try {
            ADBCLIUtil.createFolder(sn, path, recursive)
            BaseResponse(data = true)
        } catch (e: ADBException) {
            BaseResponse(code = e.code, message = e.message ?: ADBErrors.UNKNOWN.message)
        } catch (e: Exception) {
            BaseResponse(code = BaseResponse.CODE_FAILURE, message = e.message ?: ADBErrors.UNKNOWN.message)
        }
    }

    fun deleteFile(sn: String, path: String, recursive: Boolean): BaseResponse<Boolean> {
        return try {
            ADBCLIUtil.deleteFile(sn, path, recursive)
            BaseResponse(data = true)
        } catch (e: ADBException) {
            BaseResponse(code = e.code, message = e.message ?: ADBErrors.UNKNOWN.message)
        } catch (e: Exception) {
            BaseResponse(code = BaseResponse.CODE_FAILURE, message = e.message ?: ADBErrors.UNKNOWN.message)
        }
    }

    fun openFilePushPipe(request: ADBFileTransferRequest): FilePushPipe {
        val device = requireDevice(request.sn)
        check(device.isOnline()) { "Device not ready or not exist." }


        /* 特殊规则：目标路径以 `/` 结尾时，将写入该目录并保持原名。 */
        val remoteIsDir = FilePathUtil.isDirectory(request.remote)
        val remotePath = if (remoteIsDir) {
            "${request.remote}${FilePathUtil.getFileName(request.local)}"
        } else {
            request.remote
        }

        val remoteParent = FilePathUtil.getParent(remotePath)
        if (TextUtil.isBlank(remoteParent)) {
            throw IllegalArgumentException("Remote path parent is empty! Path:[$remotePath]")
        }

        // 如果目标目录不存在则自动创建
        device.runForStatus("mkdir -p \'$remoteParent\'")
        // ADB 将数据传输至临时文件后才判断目标路径是否可写，提前判断并报错可节省大文件传输的耗时。
        val state = device.runForStatus("test -w \'$remoteParent\'")
        if (!CLIUtil.isSuccess(state)) {
            throw IOException("Remote directory cannot be write! Path:[$remoteParent]")
        }

        /* 建立设备端写入流 */
        return FilePushPipe(device, remotePath)
    }

    /**
     * 创建文件拉取管道。
     *
     * 与 [LocalDevice.pullFile] 不同，本方法不会在代理设备上生成完整临时文件，服务端直接读取源文件的数据流并转发。
     *
     * @param[request] 文件传输请求，使用其中的设备序列号与远程路径。
     * @return 文件拉取管道。
     * @throws[IllegalArgumentException] 远程路径为空。
     * @throws[IllegalStateException] 设备不存在或未就绪。
     */
    fun openFilePullPipe(request: ADBFileTransferRequest): FilePullPipe {
        require(request.remote.isNotBlank()) { "Remote path is empty!" }

        val device = requireDevice(request.sn)
        check(device.isOnline()) { "Device not ready or not exist." }

        logger.debug("Create file pull pipe. SN:[{}] Remote:[{}]", request.sn, request.remote)
        return FilePullPipe(device, request.remote)
    }


    /**
     * 获取指定设备。
     *
     * @param[sn] 序列号。
     * @return 设备。
     * @throws[IllegalStateException] 设备不存在。
     */
    private fun requireDevice(sn: String): LocalDevice {
        return ADBController.getDevice(sn) ?: throw IllegalStateException("Device [$sn] not found!")
    }
}
