@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.tool.kotlin.external.adb.common.util

import net.bi4vmr.tool.java.common.base.file.FilePathType
import net.bi4vmr.tool.java.common.base.file.FilePathUtil
import net.bi4vmr.tool.java.common.base.io.BaseIOUtil
import net.bi4vmr.tool.java.common.base.io.FileIOUtil
import net.bi4vmr.tool.java.common.base.io.IOUtil
import net.bi4vmr.tool.java.common.base.system.CLIResult
import net.bi4vmr.tool.java.common.base.system.CLIUtil
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBScreenRecordListener
import net.bi4vmr.tool.kotlin.external.adb.common.constants.Intents
import net.bi4vmr.tool.kotlin.external.adb.common.constants.Propertys
import net.bi4vmr.tool.kotlin.external.adb.common.enums.ADBErrors
import net.bi4vmr.tool.kotlin.external.adb.common.enums.AndroidVersion
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.enums.PackageType
import net.bi4vmr.tool.kotlin.external.adb.common.exceptions.ADBException
import net.bi4vmr.tool.kotlin.external.adb.common.model.ActivityInfo
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplayDensity
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplayInfo
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplaySize
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import net.bi4vmr.tool.kotlin.external.adb.common.model.FocusInfo
import net.bi4vmr.tool.kotlin.external.adb.common.model.WindowInfo
import net.bi4vmr.tool.kotlin.external.adb.common.util.ADBExecutableHelper.getExecutableName
import net.bi4vmr.tool.kotlin.ui.interaction.terminal.Terminal
import net.bi4vmr.tool.kotlin.ui.interaction.terminal.TerminalUtil
import net.bi4vmr.tool.kotlin.ui.interaction.terminal.Terminals
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ADB 命令行工具。
 *
 * 提供获取设备信息、执行命令等方法。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object ADBCLIUtil {

    /**
     * 符号链接最大层数。
     *
     * 两个符号链接可以相互指向对方，形成循环引用。为避免解析符号链接时无限循环，我们规定最多解析 40 次，若目标仍为符号链接则报错提示用户。
     */
    private const val SYMBOL_LINK_MAX_DEPTH: Int = 40

    /**
     * 正则表达式：ADB 命令。
     */
    private val adbCMDRegex: Regex = """^adb\s+(?:-s\s+\S+\s+)?(shell|exec-out)\s*""".toRegex()

    /**
     * 日志工具。
     */
    private val logger: Logger = LoggerFactory.getLogger(ADBCLIUtil::class.java)


    /*
     * ----- 常用命令 -----
     */

    /**
     * 执行 ADB Shell 命令。
     *
     * @param[sn] 设备序列号。
     * @param[command] 命令语句。在 Windows 平台上双引号具有特殊含义，我们应当确保 [command] 中仅有单引号或转义双引号，防止解析异常引起
     * 非预期的结果。
     * @param[redirectError] 是否重定向错误输出。默认不重定向。
     * @return 已启动的 ADB 进程。永不为空值，出错时将抛出异常。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun run(
        sn: String,
        command: String,
        redirectError: Boolean = false
    ): Process {
        val optimizedCommand = buildCommand(sn, command)
        try {
            return CLIUtil.run(optimizedCommand, redirectError)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
    }

    /**
     * 执行 ADB Shell 命令并获取状态码。
     *
     * 阻塞调用线程，直到目标进程完成，返回状态码。
     *
     * @param[sn] 设备序列号。
     * @param[command] 命令语句。在 Windows 平台上双引号具有特殊含义，我们应当确保语句中仅有单引号或转义双引号，防止解析异常产生非预期的
     * 结果。
     * @return 状态码。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun runForStatus(sn: String, command: String): Int {
        val optimizedCommand = buildCommand(sn, command)
        try {
            return CLIUtil.runForStatus(*optimizedCommand)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
    }

    /**
     * 执行 ADB Shell 命令并获取文本输出。
     *
     * 阻塞调用线程，直到目标进程完成，返回以行分隔的输出文本。
     *
     * @param[sn] 设备序列号。
     * @param[command] 命令语句。在 Windows 平台上双引号具有特殊含义，我们应当确保语句中仅有单引号或转义双引号，防止解析异常产生非预期的
     * 结果。
     * @param[redirectError] 是否重定向错误输出。默认不重定向。
     * @return 命令输出文本，按行分隔。永不为空值，出错时将抛出异常。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun runForLines(
        sn: String,
        command: String,
        redirectError: Boolean = false
    ): List<String> {
        val optimizedCommand = buildCommand(sn, command)
        try {
            // Android 控制台始终以 UTF-8 编码。
            return CLIUtil.runForLines(optimizedCommand, redirectError, Charsets.UTF_8.name())
        } catch (e: Exception) {
            throw parseADBException(e)
        }
    }

    /**
     * 执行 ADB Shell 命令并获取文本输出。
     *
     * 阻塞调用线程，直到目标进程完成，返回输出文本（可能带有换行符）。
     *
     * @param[sn] 设备序列号。
     * @param[command] 命令语句。在 Windows 平台上双引号具有特殊含义，我们应当确保语句中仅有单引号或转义双引号，防止解析异常产生非预期的
     * 结果。
     * @param[redirectError] 是否重定向错误输出。默认不重定向。
     * @return 命令输出文本。永不为空值，出错时将抛出异常。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun runForText(
        sn: String,
        command: String,
        redirectError: Boolean = false
    ): String {
        val optimizedCommand = buildCommand(sn, command)
        try {
            // Android 控制台始终以 UTF-8 编码。
            return CLIUtil.runForText(optimizedCommand, redirectError, Charsets.UTF_8.name())
        } catch (e: Exception) {
            throw parseADBException(e)
        }
    }

    /**
     * 执行 ADB Shell 命令并获取结果。
     *
     * 阻塞调用线程，直到目标进程完成，返回状态码、标准输出与错误输出。
     *
     * @param[sn] 设备序列号。
     * @param[command] 命令语句。在 Windows 平台上双引号具有特殊含义，我们应当确保语句中仅有单引号或转义双引号，防止解析异常产生非预期的
     * 结果。
     * @param[redirectError] 是否重定向错误输出。默认不重定向。
     * @return 命令执行结果。永不为空值，出错时将抛出异常。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun runForResult(
        sn: String,
        command: String,
        redirectError: Boolean = false
    ): CLIResult {
        val optimizedCommand = buildCommand(sn, command)
        try {
            // Android 控制台始终以 UTF-8 编码。
            return CLIUtil.runForResult(optimizedCommand, redirectError, Charsets.UTF_8.name())
        } catch (e: Exception) {
            throw parseADBException(e)
        }
    }

    /**
     * 打开交互式 Shell。
     *
     * @param[sn] 设备序列号。
     * @param[terminal] 终端程序，可以传入 [Terminals] 内置枚举，也可以传入 [Terminal] 接口自定义实现。默认值为空，自动侦测默认终端。
     * @param[newWindow] 是否在新窗口中打开。默认值为是。部分终端程序不支持标签页，即使该参数设为否也会在新窗口中打开。
     * @param[keep] 初始命令执行完毕是否保持窗口。本工具用于打开 GUI 终端模拟器，通常都应当设为 `true` 以便用户查看结果；如果只需要执行
     * 命令并在程序内部获取结果，应当使用无界面的 [run] 系列方法。初始命令不存在时通常会进入交互式环境，窗口保持开启，此时该参数无效。
     * @return 终端程序进程。
     * @throws[IllegalStateException] 自动侦测失败，没有可用的终端程序。
     * @throws[IOException] 指定的终端程序不存在。
     */
    @JvmStatic
    @JvmOverloads
    @Throws(IllegalStateException::class, IOException::class)
    fun openShell(
        sn: String,
        terminal: Terminal? = null,
        newWindow: Boolean = true,
        keep: Boolean = true
    ): Process =
        TerminalUtil.launch(
            terminal = terminal,
            command = "${getExecutableName()} -s $sn shell",
            newWindow = newWindow,
            keep = keep
        )

    /**
     * 切换为 Root 权限。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun root(sn: String) {
        // 该命令状态码始终为成功，因此需要通过输出文本判断是否成功。
        val output = try {
            CLIUtil.runForText(
                arrayOf(getExecutableName(), "-s", sn, "root"),
                true,
                Charsets.UTF_8.name()
            )
        } catch (e: Exception) {
            throw parseADBException(e)
        }

        if (output.contains("restarting adbd as root", ignoreCase = true) ||
            output.contains("already running as root", ignoreCase = true)
        ) {
            return
        } else {
            throw ADBException(ADBErrors.UNKNOWN.code, output.ifEmpty { ADBErrors.UNKNOWN.message })
        }
    }

    /**
     * 重启。
     *
     * @param[sn] 设备序列号。
     * @param[option] 附加命令，可以携带 `recovery`、`bootloader` 等选项，默认为空。
     * @return 状态码。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun reboot(sn: String, option: String = ""): Int =
        runForStatus(sn, "reboot $option".trim())


    /*
     * ----- 设备信息 -----
     */

    /**
     * 获取设备属性。
     *
     * @param[sn] 设备序列号。
     * @param[key] 属性键名。
     * @return 属性值。若属性不存在或内容为空则返回空值。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getProperty(sn: String, key: String): String? =
        runForText(sn, "getprop $key").trim().ifEmpty { null }

    /**
     * 获取设备属性。
     *
     * @param[sn] 设备序列号。
     * @param[key] 属性键名。
     * @param[default] 默认值。
     * @return 属性值。若属性不存在或内容为空则返回空值。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getProperty(sn: String, key: String, default: String): String =
        getProperty(sn, key) ?: default

    /**
     * 获取设备制造商。
     *
     * @param[sn] 设备序列号。
     * @return 制造商。若设备未声明则为空字符串。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getManufacturer(sn: String): String =
        getProperty(sn, Propertys.Key.MANUFACTURER, "")

    /**
     * 获取设备品牌。
     *
     * @param[sn] 设备序列号。
     * @return 品牌。若设备未声明则为空字符串。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getBrand(sn: String): String =
        getProperty(sn, Propertys.Key.BRAND, "")

    /**
     * 获取设备型号。
     *
     * @param[sn] 设备序列号。
     * @return 型号。若设备未声明则为空字符串。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getModel(sn: String): String =
        getProperty(sn, Propertys.Key.MODEL, "")

    /**
     * 获取设备 Android 系统版本。
     *
     * @param[sn] 设备序列号。
     * @return 系统版本。若设备未声明则为空字符串。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getOSVersion(sn: String): String =
        getProperty(sn, Propertys.Key.OS_VERSION, "")

    /**
     * 获取设备 Android API Level。
     *
     * @param[sn] 设备序列号。
     * @return Android API Level。若设备未声明则为空字符串。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getAPILevel(sn: String): String =
        getProperty(sn, Propertys.Key.API_LEVEL, "")


    /*
     * ----- 图形界面 -----
     */

    /**
     * 获取显示屏列表。
     *
     * @param[sn] 设备序列号。
     * @return 显示屏列表。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getDisplays(sn: String): List<DisplayInfo> {
        // 部分 Android 11 设备也不支持新版命令，因此直接尝试调用新版命令，若未获取内容则回退到旧版命令。
        var lines: List<String> = runForLines(sn, "cmd display get-displays")
        var displays: List<DisplayInfo> = ADBOutputParser.parseDisplayInfoV11U(lines)
        if (displays.isEmpty()) {
            lines = runForLines(sn, "dumpsys display | grep 'mBaseDisplayInfo=DisplayInfo'")
            displays = ADBOutputParser.parseDisplayInfoV10(lines)

            // 如果这个方法也没解析到内容，继续回退到旧版本对应的方法。
            if (displays.isEmpty()) {
                displays = ADBOutputParser.parseDisplayInfoV9L(lines)
            }
        }

        // 填充设备序号并返回
        return displays.map { it.copy(sn = sn) }
    }

    /**
     * 获取显示屏物理 ID 索引。
     *
     * 对于 Android 9 及更低版本可能解析不到数据，此时默认返回 `0`。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。
     * @return 索引序号。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getDisplayUniqueIndex(sn: String, displayID: String): String {
        // 对于 Android 9 及更低版本可能解析不到数据，此时默认返回 `0`。
        return getDisplays(sn)
            .find { it.id == displayID }
            ?.getUniqueIndex()
            ?: "0"
    }

    /**
     * 获取显示屏分辨率。
     *
     * 在 Android 10 以下版本中，`wm` 命令不支持调整主屏以外的其他屏幕，如果 ID 非 `0` 必然返回空值。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认值为 `0`，表示主屏。
     * @return 分辨率信息。若显示屏不存在则返回空值。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun getDisplaySize(sn: String, displayID: String = "0"): DisplaySize? {
        val version = AndroidVersion.fromAPILevel(getAPILevel(sn))
        val cmd = if (version.getAPILevelMajor() < AndroidVersion.V_10.getAPILevelMajor()) {
            if (displayID != "0") {
                // Android 10 以下版本不支持调整主屏以外的其他屏幕
                return null
            } else {
                // Android 10 以下版本不支持 `-d` 参数，该命令只能调整主屏参数。
                "wm size"
            }
        } else {
            "wm size -d $displayID"
        }

        val lines = runForLines(sn, cmd)
        return ADBOutputParser.parseWMSize(lines)
    }

    /**
     * 设置显示屏分辨率。
     *
     * 在 Android 10 以下版本中，`wm` 命令不支持调整主屏以外的其他屏幕，如果 ID 非 `0` 必然返回 `false`。
     *
     * @param[sn] 设备序列号。
     * @param[width] 宽度。
     * @param[height] 高度。
     * @param[displayID] 显示屏 ID。默认值为 `0`，表示主屏。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun setDisplaySize(sn: String, width: Int, height: Int, displayID: String = "0"): Boolean {
        val version = AndroidVersion.fromAPILevel(getAPILevel(sn))
        val cmd = if (version.getAPILevelMajor() < AndroidVersion.V_10.getAPILevelMajor()) {
            if (displayID != "0") {
                // Android 10 以下版本不支持调整主屏以外的其他屏幕
                return false
            } else {
                // Android 10 以下版本不支持 `-d` 参数，该命令只能调整主屏参数。
                "wm size ${width}x$height"
            }
        } else {
            "wm size ${width}x$height -d $displayID"
        }

        val status = runForStatus(sn, cmd)
        return CLIUtil.isSuccess(status)
    }

    /**
     * 还原显示屏分辨率。
     *
     * 在 Android 10 以下版本中，`wm` 命令不支持调整主屏以外的其他屏幕，如果 ID 非 `0` 必然返回 `false`。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认值为 `0`，表示主屏。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun resetDisplaySize(sn: String, displayID: String = "0"): Boolean {
        val version = AndroidVersion.fromAPILevel(getAPILevel(sn))
        val cmd = if (version.getAPILevelMajor() < AndroidVersion.V_10.getAPILevelMajor()) {
            if (displayID != "0") {
                // Android 10 以下版本不支持调整主屏以外的其他屏幕
                return false
            } else {
                // Android 10 以下版本不支持 `-d` 参数，该命令只能调整主屏参数。
                "wm size reset"
            }
        } else {
            "wm size reset -d $displayID"
        }

        val status = runForStatus(sn, cmd)
        return CLIUtil.isSuccess(status)
    }

    /**
     * 获取显示屏像素密度。
     *
     * 在 Android 10 以下版本中，`wm` 命令不支持调整主屏以外的其他屏幕，如果 ID 非 `0` 必然返回空值。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认值为 `0`，表示主屏。
     * @return 密度信息。若显示屏不存在则返回空值。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun getDisplayDensity(sn: String, displayID: String = "0"): DisplayDensity? {
        val version = AndroidVersion.fromAPILevel(getAPILevel(sn))
        val cmd = if (version.getAPILevelMajor() < AndroidVersion.V_10.getAPILevelMajor()) {
            if (displayID != "0") {
                // Android 10 以下版本不支持调整主屏以外的其他屏幕
                return null
            } else {
                // Android 10 以下版本不支持 `-d` 参数，该命令只能调整主屏参数。
                "wm density"
            }
        } else {
            "wm density -d $displayID"
        }

        val lines = runForLines(sn, cmd)
        return ADBOutputParser.parseWMDensity(lines)
    }

    /**
     * 设置显示屏像素密度。
     *
     * 在 Android 10 以下版本中，`wm` 命令不支持调整主屏以外的其他屏幕，如果 ID 非 `0` 必然返回 `false`。
     *
     * @param[sn] 设备序列号。
     * @param[density] 密度。
     * @param[displayID] 显示屏 ID。默认值为 `0`，表示主屏。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun setDisplayDensity(sn: String, density: Int, displayID: String = "0"): Boolean {
        val version = AndroidVersion.fromAPILevel(getAPILevel(sn))
        val cmd = if (version.getAPILevelMajor() < AndroidVersion.V_10.getAPILevelMajor()) {
            if (displayID != "0") {
                // Android 10 以下版本不支持调整主屏以外的其他屏幕
                return false
            } else {
                // Android 10 以下版本不支持 `-d` 参数，该命令只能调整主屏参数。
                "wm density $density"
            }
        } else {
            "wm density $density -d $displayID"
        }

        val status = runForStatus(sn, cmd)
        return CLIUtil.isSuccess(status)
    }

    /**
     * 还原显示屏像素密度。
     *
     * 在 Android 10 以下版本中，`wm` 命令不支持调整主屏以外的其他屏幕，如果 ID 非 `0` 必然返回 `false`。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认值为 `0`，表示主屏。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun resetDisplayDensity(sn: String, displayID: String = "0"): Boolean {
        val version = AndroidVersion.fromAPILevel(getAPILevel(sn))
        val cmd = if (version.getAPILevelMajor() < AndroidVersion.V_10.getAPILevelMajor()) {
            if (displayID != "0") {
                // Android 10 以下版本不支持调整主屏以外的其他屏幕
                return false
            } else {
                // Android 10 以下版本不支持 `-d` 参数，该命令只能调整主屏参数。
                "wm density reset"
            }
        } else {
            "wm density reset -d $displayID"
        }

        val status = runForStatus(sn, cmd)
        return CLIUtil.isSuccess(status)
    }

    /**
     * 获取 Activity 列表。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认为空值，表示列出所有显示屏的 Activity。
     * @return Activity 列表。未解析到内容时返回空列表。每个显示屏内按照从顶层到底层的顺序排列。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun getActivities(sn: String, displayID: String? = null): List<ActivityInfo> {
        val lines = runForLines(sn, "dumpsys activity activities")
        val list = ADBOutputParser.parseDumpActivities(lines)
        return if (displayID == null) list else list.filter { it.displayID == displayID }
    }

    /**
     * 获取 Window 列表。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认为空值，表示列出所有显示屏的 Window。
     * @return Window 列表。未解析到内容时返回空列表。每个显示屏内按照从顶层到底层的顺序排列。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun getWindows(sn: String, displayID: String? = null): List<WindowInfo> {
        val lines = runForLines(sn, "dumpsys window windows")
        val list = ADBOutputParser.parseDumpWindows(lines)
        return if (displayID == null) list else list.filter { it.displayID == displayID }
    }

    /**
     * 获取全局焦点信息。
     *
     * Android 9 及更低版本多屏 API 不完善，焦点所在屏幕始终为 `0`。
     *
     * @param[sn] 设备序列号。
     * @return 全局焦点信息。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun getGlobalFocusInfo(sn: String): FocusInfo {
        val cmd = """
                dumpsys window | grep -iE 'Display: mDisplayId=|mCurrentFocus=|mFocusedApp=|FocusedWindow=|mTopFocusedDisplayId='
                """.trimIndent()
        val lines = runForLines(sn, cmd)
        return ADBOutputParser.parseGlobalFocusInfo(lines)
    }

    /**
     * 获取屏幕截图数据。
     *
     * 目前 Android 仅支持 PNG 格式，若需要其他格式请自行转换。
     *
     * @param[sn] 设备序列号。
     * @param[displayID] 显示屏 ID。默认值为主屏幕。方法内部已自动转换，填写逻辑 ID 即可，请勿填写物理 ID。
     * @return 二进制数据。
     * @throws[ADBException] ADB 进程启动失败。
     * @throws[IOException] 读取数据失败。
     */
    @JvmStatic
    @JvmOverloads
    @Throws(IOException::class)
    fun screenshot(sn: String, displayID: String? = null): ByteArray {
        val cmds = mutableListOf("adb", "exec-out", "screencap")
        if (displayID != null) {
            cmds.add("-d ${getDisplayUniqueIndex(sn, displayID)}")
        }
        cmds.add("-p")
        val cmd = cmds.joinToString(" ")

        val process = run(sn, cmd)
        // 丢弃错误输出，防止阻塞其他线程。
        BaseIOUtil.readAndDrop(process.errorStream)
        return BaseIOUtil.readAsBytes(
            process.inputStream,
            0,
            Int.MAX_VALUE,
            IOUtil.BUFFER_SIZE_8MB
        )
    }

    /**
     * 获取屏幕截图并保存至 PC 存储设备。
     *
     * 目前 Android 仅支持 PNG 格式，若需要其他格式请自行转换。
     *
     * @param[sn] 设备序列号。
     * @param[file] 目标文件。
     * @param[displayID] 显示屏 ID。默认值为主屏幕。方法内部已自动转换，填写逻辑 ID 即可，请勿填写物理 ID。
     * @throws[ADBException] ADB 进程启动失败。
     * @throws[IOException] 读取数据或写入目标文件失败。
     */
    @JvmStatic
    @JvmOverloads
    @Throws(IOException::class)
    fun screenshot(sn: String, file: File, displayID: String? = null) {
        val cmds = mutableListOf("adb", "exec-out", "screencap")
        if (displayID != null) {
            cmds.add("-d ${getDisplayUniqueIndex(sn, displayID)}")
        }
        cmds.add("-p")
        val cmd = cmds.joinToString(" ")

        val process = run(sn, cmd)
        // 丢弃错误输出，防止阻塞其他线程。
        BaseIOUtil.readAndDrop(process.errorStream)
        return FileIOUtil.saveToFileUnsafe(process.inputStream, file, IOUtil.BUFFER_SIZE_8MB)
    }

    /**
     * 录制屏幕并保存至 PC 存储设备。
     *
     * 阻塞调用线程，直到录制完成或出现错误。如果录制中途想要停止，可以调用 [ADBScreenRecordListener.notifyStop] 方法。
     *
     * @param[sn] 设备序列号。
     * @param[file] PC 端目标文件。
     * @param[displayID] 显示屏 ID。默认值为主屏幕。方法内部已自动转换，填写逻辑 ID 即可，请勿填写物理 ID。
     * @param[duration] 最大时长（单位：秒）。默认值为 180 秒。较旧的系统只支持录制 180 秒，若填入不支持的值将会报错；较新的系统允许填写
     * `0` 实现无限录制，直到用户主动停止。
     * @param[bitRate] 比特率（单位：bps）。默认值为 20 Mbps。
     * @param[listener] 事件监听器。
     * @throws[ADBException] ADB 进程启动失败。
     */
    @JvmStatic
    @JvmOverloads
    fun screenrecord(
        sn: String,
        file: File,
        displayID: String? = null,
        duration: Int = 180,
        bitRate: Int = 20_000_000,
        listener: ADBScreenRecordListener? = null
    ) {
        val tempFilePath = "/data/local/tmp/androidtoolkit_screenrecord_${Uuid.generateV4()}.mp4"

        val cmds = mutableListOf(
            "screenrecord",
            "--time-limit", "$duration",
            "--bit-rate", "$bitRate"
        )
        if (displayID != null) cmds.add("--display-id ${getDisplayUniqueIndex(sn, displayID)}")
        cmds.add("'$tempFilePath'")

        val cmd = cmds.joinToString(" ")
        val process = run(sn, cmd)

        // 丢弃标准输出，防止缓冲区写满阻塞进程。
        BaseIOUtil.readAndDrop(process.inputStream)

        // 读取错误输出内容
        var error = ""
        val errorReadThread = thread(isDaemon = true) {
            error = BaseIOUtil.readAsText(process.errorStream)
        }

        // 监听用户发出的取消指令
        val userStopped = AtomicBoolean(false)
        listener?.setStopNotifier {
            val compare = userStopped.compareAndSet(false, true)
            // 仅首个调用不会在此处返回，后续调用直接返回，避免重复请求。
            if (!compare) return@setStopNotifier

            thread(isDaemon = true) {
                try {
                    // 向录屏进程发送 `SIGINT`
                    runForStatus(sn, "pkill -2 -f '$tempFilePath'")
                    // 等待片刻确保录屏文件结尾正常写入
                    process.waitFor(3, TimeUnit.SECONDS)
                } finally {
                    if (process.isAlive) {
                        process.destroyForcibly()
                    }
                }
            }
        }

        // 录制时间通知线程
        val timerThread = thread(
            start = false,
            isDaemon = true
        ) {
            var elapsed = 0
            while (!Thread.currentThread().isInterrupted) {
                try {
                    Thread.sleep(1000)
                    elapsed++
                    listener?.onProgress(elapsed)
                } catch (_: InterruptedException) {
                    break
                } catch (e: Exception) {
                    logger.warn("Error occurred when callback `onProgress()`!", e)
                    continue
                }
            }
        }

        var status = -1
        var interrupted = false
        try {
            // 通知监听者录制开始
            listener?.onStart()
            timerThread.start()

            // 等待录制进程完成
            status = process.waitFor()

            // 阻塞结束，录制进程已完成。
            timerThread.interrupt()
            listener?.onEnd(userStopped.get())

            val pullState = pullFile(sn, tempFilePath, file)
            if (!pullState) throw ADBException(ADBErrors.UNKNOWN.code, "Failed to pull record file to PC!")

            listener?.onFileSave()
        } catch (_: InterruptedException) {
            interrupted = true
        } finally {
            // 清理录屏进程并删除临时文件
            if (process.isAlive) process.destroyForcibly()
            runCatching { runForStatus(sn, "rm -f '$tempFilePath'") }
        }

        // 优先抛出中断异常
        if (interrupted) {
            throw ADBException(ADBErrors.ADB_CANCELD.code, ADBErrors.ADB_CANCELD.message)
        }

        // 如果线程未被中断，则检查录屏进程状态码与错误消息。
        if (status != 0 && !userStopped.get()) {
            errorReadThread.join(3000)
            throw ADBException(
                ADBErrors.UNKNOWN.code,
                error.ifBlank { ADBErrors.UNKNOWN.message }
            )
        }
    }

    /**
     * 打开 AOSP 系统设置界面。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun openSettings(sn: String) {
        val cmd = "am start -a android.settings.SETTINGS"
        val output = runForText(sn, cmd, true)
        if (output.contains("unable to resolve")) {
            throw ADBException(ADBErrors.UNKNOWN.code, output.ifEmpty { ADBErrors.UNKNOWN.message })
        }
    }

    /**
     * 打开开发者模式界面。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun openDevelopmentSettings(sn: String) {
        val cmd = "am start -a android.settings.APPLICATION_DEVELOPMENT_SETTINGS"
        val output = runForText(sn, cmd, true)
        if (output.contains("unable to resolve")) {
            throw ADBException(ADBErrors.UNKNOWN.code, output.ifEmpty { ADBErrors.UNKNOWN.message })
        }
    }


    /*
     * ----- 文件系统 -----
     */

    /**
     * 列出目录内容。
     *
     * @param[sn] 设备序列号。
     * @param[path] 目录节点。默认值为根目录 `/`。
     * @return 文件节点列表。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun listFiles(sn: String, path: String = "/"): List<FileNode> {
        val result = runForResult(sn, "ls -al '$path'")
        // 如果部分文件访问失败，该命令会返回错误状态码，因此根据是否解析到有效条目判断是否执行成功，只要解析到至少一个条目则视为成功。
        val files = ADBOutputParser.parseListFileOutput(result.outputLines, path)
        if (files.isNotEmpty()) {
            return files.map { it.copy(sn = sn) }
        } else {
            throw ADBException(message = result.errorText)
        }
    }

    /**
     * 查询文件节点信息。
     *
     * @param[sn] 设备序列号。
     * @param[path] 远程路径。
     * @return 文件节点。路径不存在时返回空值。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun queryFileNode(sn: String, path: String): FileNode? {
        val result = runForResult(sn, "ls -ald '$path'")
        if (result.isSuccess) {
            // `ls -d` 文件名将显示绝对路径与目标，因此需要改写 `name` 字段为仅文件名。
            val name = FilePathUtil.getFileName(path) ?: ""
            val parent = FilePathUtil.getParent(path) ?: "/"
            val node = ADBOutputParser.parseListFileOutput(result.outputLines, parent)
                .firstOrNull() ?: return null
            return node.copy(name = name)
        } else {
            throw ADBException(message = result.errorText)
        }
    }

    /**
     * 解析符号链接。
     *
     * 如果输入节点不是符号链接，则返回原节点。
     *
     * @param[sn] 设备序列号。
     * @param[link] 链接节点。
     * @return 目标节点。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun resolveSymbolLink(sn: String, link: FileNode): FileNode {
        // 如果输入不是符号链接，则返回原节点。
        if (link.getType() != FileNodeType.LINK) {
            return link
        }

        // 逐级解析符号链接，直到目标不再是符号链接时返回。
        var current: FileNode = link
        repeat(SYMBOL_LINK_MAX_DEPTH) {
            // ADB Shell 参考目录为根，如果目标是相对路径，需要加上当前父目录前缀。
            val relative = (FilePathUtil.getType(current.linkTarget) == FilePathType.RELATIVE)
            val target =
                if (relative) {
                    "${current.parent ?: ""}/${current.linkTarget}"
                } else {
                    current.linkTarget
                }

            val node = queryFileNode(sn, target)
                ?: throw ADBException(message = "Failed to resolve link target [$target]!")

            // 如果已解析到非符号链接节点，则返回该节点；否则更新当前节点由下一轮循环继续解析。
            if (node.getType() != FileNodeType.LINK) {
                return node
            } else {
                current = node
            }
        }

        // 在最大循环次数内未解析到非符号链接节点，视为循环链接。
        throw ADBException(message = "Too many levels of symbolic links [${link.path}]!")
    }

    /**
     * 创建目录。
     *
     * @param[sn] 设备序列号。
     * @param[path] 目标路径。
     * @param[recursive] 若父目录不存在，是否递归创建它们。默认开启递归创建。
     * @throws[ADBException] ADB 调用失败。原因详见错误码与消息。
     */
    fun createFolder(sn: String, path: String, recursive: Boolean = true) {
        val cmds = mutableListOf("mkdir")
        if (recursive) {
            cmds.add("-p")
        }
        cmds.add("'$path'")
        val cmd = cmds.joinToString(" ")

        val result = runForResult(sn, cmd)
        if (result.isFailure) {
            throw ADBException(message = result.errorText)
        }
    }

    /**
     * 删除文件或目录。
     *
     * **危险操作！无法恢复！修改重要文件前建议先备份！**
     *
     * @param[sn] 设备序列号。
     * @param[path] 目标路径。
     * @param[recursive] 若目标是目录，是否递归删除所有内容。默认开启递归删除。
     * @throws[ADBException] ADB 调用失败。原因详见错误码与消息。
     */
    fun deleteFile(sn: String, path: String, recursive: Boolean = true) {
        val cmds = mutableListOf("rm", "-f")
        if (recursive) {
            cmds.add("-r")
        }
        cmds.add("'$path'")
        val cmd = cmds.joinToString(" ")

        val result = runForResult(sn, cmd)
        if (result.isSuccess) {
            // 同步媒体数据库
            val parent = FilePathUtil.getParent(path)
            if (parent != null) {
                runCatching { mediaScan(sn, parent) }
            }
        } else {
            throw ADBException(message = result.errorText)
        }
    }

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
    fun moveFile(sn: String, src: String, dst: String) {
        val result = runForResult(sn, "mv '$src' '$dst'")
        if (result.isSuccess) {
            // 同步媒体数据库
            val srcParent = FilePathUtil.getParent(src) ?: "/"
            val dstParent = FilePathUtil.getParent(dst) ?: "/"
            if (srcParent == dstParent) {
                runCatching { mediaScan(sn, srcParent) }
            } else {
                runCatching { mediaScan(sn, srcParent) }
                runCatching { mediaScan(sn, dstParent) }
            }
        } else {
            throw ADBException(message = result.errorText)
        }
    }

    /**
     * 重命名文件或目录。
     *
     * 简化方法，仅修改文件名，不改变目录路径。其他行为详见 [moveFile] 方法。
     *
     * @param[sn] 设备序列号。
     * @param[path] 目标。
     * @param[newName] 新名称（仅名称，不包含父目录）。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    fun renameFile(sn: String, path: String, newName: String) {
        val parent = FilePathUtil.getParent(path) ?: "/"
        val dst = "${parent.trimEnd('/')}/$newName"
        moveFile(sn, path, dst)
    }

    /**
     * 推送文件到 Android 设备。
     *
     * `adb push` 命令封装，支持目录，适用于无需获取进度的简单场景。
     *
     * @param[sn] 设备序列号。
     * @param[local] 源路径（PC 端）。
     * @param[remote] 目标路径（Android 端）。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun pushFile(sn: String, local: File, remote: String): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "push",
            local.absolutePath, remote
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 从 Android 设备拉取文件。
     *
     * `adb pull` 命令封装，支持目录，适用于无需获取进度的简单场景。
     *
     * @param[sn] 设备序列号。
     * @param[remote] 源路径（Android 端）。
     * @param[local] 目标路径（PC 端）。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun pullFile(sn: String, remote: String, local: File): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "pull",
            remote, local.absolutePath
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 文件系统同步。
     *
     * 有些设备写入文件后需要执行同步命令，否则其他进程读取到的文件数据不完整。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun syncFileSystem(sn: String) {
        runForStatus(sn, "sync")
    }

    /**
     * 将系统分区挂载为可写。
     *
     * @param[sn] 设备序列号。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun remount(sn: String) {
        // 该命令状态码始终为成功，因此需要通过输出文本判断是否成功。
        val output = try {
            CLIUtil.runForText(
                arrayOf(getExecutableName(), "-s", sn, "remount"),
                true,
                Charsets.UTF_8.name()
            )
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        val message = output.trim()
        if (message.contains("remount succeeded", ignoreCase = true)) {
            return
        } else {
            throw ADBException(ADBErrors.UNKNOWN.code, message.ifEmpty { ADBErrors.UNKNOWN.message })
        }
    }

    /**
     * 触发媒体扫描。
     *
     * @param[sn] 设备序列号。
     * @param[path] 扫描路径。默认值为根目录 `/`。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun mediaScan(sn: String, path: String = "/"): Boolean {
        val cmd = "am broadcast -a ${Intents.Action.MEDIA_SCAN} -d 'file:$path'"
        val status = runForStatus(sn, cmd)
        return CLIUtil.isSuccess(status)
    }


    /*
     * ----- 网络通信 -----
     */

    /**
     * 开启 TCP/IP 远程控制。
     *
     * @param[sn] 设备序列号。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun startRemoteControl(sn: String, port: Int = 5555): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "tcpip", port.toString()
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 关闭 TCP/IP 远程控制。
     *
     * @param[sn] 设备序列号。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun stopRemoteControl(sn: String): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "usb"
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 开启 ADB 端口转发。
     *
     * @param[sn] 设备序列号。
     * @param[pcPort] PC 端口。
     * @param[devicePort] Android 端口。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun startForward(sn: String, pcPort: Int, devicePort: Int): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "forward",
            "tcp:$pcPort",
            "tcp:$devicePort"
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 关闭 ADB 端口转发。
     *
     * @param[sn] 设备序列号。
     * @param[pcPort] PC 端口。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun stopForward(sn: String, pcPort: Int): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "forward",
            "--remove",
            "tcp:$pcPort"
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 开启 ADB 端口转发。
     *
     * @param[sn] 设备序列号。
     * @param[pcEndPoint] PC 端口。
     * @param[deviceEndPoint] Android 端口。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun startForward(sn: String, pcEndPoint: String, deviceEndPoint: String): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "forward",
            pcEndPoint, deviceEndPoint
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 关闭 ADB 端口转发。
     *
     * @param[sn] 设备序列号。
     * @param[pcEndPoint] PC 端口。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun stopForward(sn: String, pcEndPoint: String): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "forward",
            "--remove", pcEndPoint
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }

    /**
     * 清除所有 ADB 端口转发。
     *
     * @param[sn] 设备序列号。
     * @return `true` 表示操作成功；`false` 表示操作失败。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun cleanForward(sn: String): Boolean {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "forward", "--remove-all"
        )

        val status = try {
            CLIUtil.runForStatus(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        return CLIUtil.isSuccess(status)
    }


    /*
     * ----- 软件包管理 -----
     */

    /**
     * 获取软件包列表。
     *
     * @param[sn] 设备序列号。
     * @param[type] 类型筛选条件。默认值为 [PackageType.ALL]，不设筛选条件。
     * @return 包名列表。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun listPackages(sn: String, type: PackageType = PackageType.ALL): List<String> {
        val lines = runForLines(sn, "pm list package ${type.cli}")
        return ADBOutputParser.parsePMListPackageOutput(lines)
    }

    /**
     * 安装 PC 端软件包。
     *
     * @param[sn] 设备序列号。
     * @param[file] APK 文件。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun installPackage(sn: String, file: File) {
        val cmds = arrayOf(
            getExecutableName(),
            "-s", sn,
            "install", "-r", "-t",
            "'${file.absolutePath}'"
        )

        val result = try {
            CLIUtil.runForResult(*cmds)
        } catch (e: Exception) {
            throw parseADBException(e)
        }
        // 返回非空文本表示出现错误
        if (result.errorText.isNotBlank()) {
            throw ADBException(ADBErrors.UNKNOWN.code, result.errorText.removePrefix("adb: "))
        }
    }

    /**
     * 安装设备端软件包。
     *
     * @param[sn] 设备序列号。
     * @param[path] APK 文件路径。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    fun installPackage(sn: String, path: String) {
        val result = runForResult(sn, "pm install -r -t '$path'")
        // 返回非空文本表示出现错误
        if (result.errorText.isNotBlank()) {
            throw ADBException(ADBErrors.UNKNOWN.code, result.errorText)
        }
    }

    /**
     * 卸载软件包。
     *
     * @param[sn] 设备序列号。
     * @param[packageName] 包名。
     * @param[userID] 用户 ID。对于预装应用等组件无法直接卸载，可以尝试在特定用户空间将其标记为伪卸载。默认为空值，表示全局卸载。
     * @param[keepData] 是否保留数据。默认不保留数据。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun uninstallPackage(sn: String, packageName: String, userID: String? = null, keepData: Boolean = false) {
        val cmds = mutableListOf("pm", "uninstall")
        if (keepData) {
            cmds.add("-k")
        }
        if (userID != null) {
            cmds.add("--user")
            cmds.add(userID)
        }
        cmds.add("'$packageName'")
        val cmd = cmds.joinToString(" ")

        val result = runForResult(sn, cmd)
        // 返回非空文本表示出现错误
        if (result.errorText.isNotBlank()) {
            throw ADBException(ADBErrors.UNKNOWN.code, result.errorText)
        }
    }

    /**
     * 启用软件包。
     *
     * @param[sn] 设备序列号。
     * @param[packageName] 包名。
     * @param[userID] 用户 ID。默认为空值，表示不指定用户。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun enablePackage(sn: String, packageName: String, userID: String? = null) {
        val cmds = mutableListOf("pm", "enable")
        if (userID != null) {
            cmds.add("--user")
            cmds.add(userID)
        }
        cmds.add("'$packageName'")
        val cmd = cmds.joinToString(" ")

        val result = runForResult(sn, cmd)
        // 返回非空文本表示出现错误
        if (result.errorText.isNotBlank()) {
            throw ADBException(ADBErrors.UNKNOWN.code, result.errorText)
        }
    }

    /**
     * 禁用软件包。
     *
     * 优先使用 `pm disable` 命令；若执行失败则回退至 `pm disable-user` 命令。
     *
     * @param[sn] 设备序列号。
     * @param[packageName] 包名。
     * @param[userID] 用户 ID。默认为空值，表示不指定用户。
     * @throws[ADBException] 操作失败。原因详见错误码与消息。
     */
    @JvmStatic
    @JvmOverloads
    fun disablePackage(sn: String, packageName: String, userID: String? = null) {
        try {
            val cmds = mutableListOf("pm", "disable")
            if (userID != null) {
                cmds.add("--user")
                cmds.add(userID)
            }
            cmds.add("'$packageName'")
            val cmd = cmds.joinToString(" ")

            val result = runForResult(sn, cmd)
            // 返回非空文本表示出现错误
            if (result.errorText.isNotBlank()) {
                throw ADBException(ADBErrors.UNKNOWN.code, result.errorText)
            }
        } catch (_: ADBException) {
            // `disable-user` 是较新版本提供的命令，对于多用户系统如果 `disable` 命令执行失败，则尝试使用该命令。
            val cmds = mutableListOf("pm", "disable-user")
            if (userID != null) {
                cmds.add("--user")
                cmds.add(userID)
            }
            cmds.add("'$packageName'")
            val cmd = cmds.joinToString(" ")

            val result = runForResult(sn, cmd)
            // 返回非空文本表示出现错误
            if (result.errorText.isNotBlank()) {
                throw ADBException(ADBErrors.UNKNOWN.code, result.errorText)
            }
        }
    }


    /*
     * ----- 工具方法 -----
     */

    /**
     * 判断语句是否为 ADB 命令。
     *
     * 仅针对用户输入的自动化脚本语句，无法处理 `adb` 为绝对路径的情况。
     *
     * @param[command] 命令语句。
     * @return `true` 表示 ADB 命令；`false` 表示非 ADB 命令。
     */
    @JvmStatic
    fun isADBCommand(command: String): Boolean {
        return command.startsWith("adb ")
    }

    /**
     * 判断语句是否为 ADB Shell 命令。
     *
     * 仅针对用户输入的自动化脚本语句，无法处理 `adb` 为绝对路径的情况。
     *
     * @param[command] 命令语句。
     * @return `true` 表示 ADB Shell 命令；`false` 表示非 ADB Shell 命令。
     */
    @JvmStatic
    fun isADBShellCommand(command: String): Boolean {
        return adbCMDRegex.matches(command)
    }


    /*
     * ----- 内部方法 -----
     */

    /**
     * 构建 ADB Shell 命令。
     *
     * 使用指定的设备序列号构建 ADB 命令。若原命令包含 `adb shell` 或 `adb exec-out` 前缀，将会保留并插入设备序列号；若原命令未指明前缀
     * 则添加 `adb -s <设备序列号> shell` 前缀。
     *
     * @param[sn] 设备序列号。
     * @param[command] Shell 命令语句。
     * @return 命令数组。如果输入命令为空，则返回空命令 `:`，防止进入 ADB 交互式环境导致调用线程被无限阻塞。
     */
    @JvmStatic
    private fun buildCommand(sn: String, command: String): Array<String> {
        var execOut = false
        val matchResult = adbCMDRegex.find(command)

        // 如果命令原有 `adb shell` 等前缀，则先将其移除。
        var trimmed = if (matchResult != null) {
            execOut = matchResult.groupValues[1] == "exec-out"
            command.removeRange(matchResult.range).trim()
        } else {
            command.trim()
        }

        // 如果命令首尾被引号包围，则将其去除，消解 Shell 语义。
        var trimmedNoQuotes = trimmed
        if (trimmed.length >= 2) {
            val first = trimmed.first()
            val last = trimmed.last()
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                trimmedNoQuotes = trimmed.substring(1, trimmed.length - 1)
            }
        }

        // 将 `adb shell ""` 指令替换为立刻返回的空语句，防止进入 ADB 交互式环境导致调用线程被无限阻塞。
        if (trimmedNoQuotes.isBlank()) {
            trimmed = ":"
        }

        // 添加当前设备序列号并追加原命令内容
        return arrayOf(
            getExecutableName(),
            "-s", sn,
            if (execOut) "exec-out" else "shell",
            trimmed
        )
    }

    /**
     * 将外部进程调用异常转为业务异常。
     *
     * @param[e] 原始异常。
     * @return ADB 异常。
     */
    private fun parseADBException(e: Exception): ADBException {
        val error: ADBErrors = when (e) {
            is IOException -> ADBErrors.ADB_INVALID
            is InterruptedException -> ADBErrors.ADB_CANCELD
            else -> ADBErrors.UNKNOWN
        }
        val exception = ADBException(error.code, error.message)
        exception.initCause(e)

        // 如果是中断异常，则恢复线程中断状态，确保外部线程能够感知到中断信号。
        if (e is InterruptedException) {
            Thread.currentThread().interrupt()
        }

        return exception
    }
}
