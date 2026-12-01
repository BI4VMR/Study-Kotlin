@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.tool.kotlin.gui.interaction.terminal

import net.bi4vmr.tool.java.common.base.system.OSType
import net.bi4vmr.tool.java.common.base.system.SystemUtil
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * 知名终端程序。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
enum class Terminals : Terminal {

    /**
     * Konsole。
     *
     * 若要使新标签页在已有进程中打开，必须在 Konsole 设置中勾选“在同一个进程内运行所有窗口”，否则标签页仍会在新窗口中启动。
     */
    KONSOLE {

        override val executableName: String = "konsole"

        override val preferOS: OSType = OSType.LINUX

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            val cmds = mutableListOf(executableName)
            if (!newWindow) cmds += "--new-tab"

            if (!command.isNullOrBlank()) {
                val userShell = SystemUtil.getShell().ifBlank { "/bin/sh" }

                /*
                 * `-e` 表示初始命令，必须在整个命令语句末端。
                 *
                 * `-e` 后的首个参数将被视为可执行文件路径，因此不能将待执行的命令拼接为整个字符串。
                 *
                 * `$SHELL -ic` 表示读取当前用户配置文件后再执行命令，否则部分环境变量未加载会导致找不到命令。
                 */
                cmds += "-e"
                cmds += userShell
                cmds += "-ic"
                cmds += if (keep) {
                    // `exec $SHELL` 表示前一条命令执行完毕后进入交互式 Shell，保持窗口不退出。
                    "$command; exec \"$userShell\";"
                } else {
                    command
                }
            }

            return cmds.toTypedArray()
        }
    },

    /**
     * GNOME Terminal。
     */
    GNOME_TERMINAL {

        override val executableName: String = "gnome-terminal"

        override val preferOS: OSType = OSType.LINUX

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            val cmds = mutableListOf(executableName)
            cmds += if (newWindow) "--window" else "--tab"

            if (!command.isNullOrBlank()) {
                val userShell = SystemUtil.getShell().ifBlank { "/bin/sh" }

                /*
                 * `--` 表示初始命令，必须在整个命令语句末端。
                 *
                 * `--` 后的首个参数将被视为可执行文件路径，因此不能将待执行的命令拼接为整个字符串。
                 *
                 * `$SHELL -ic` 表示读取当前用户配置文件后再执行命令，否则部分环境变量未加载会导致找不到命令。
                 */
                cmds += "--"
                cmds += userShell
                cmds += "-ic"
                cmds += if (keep) {
                    // `exec $SHELL` 表示前一条命令执行完毕后进入交互式 Shell，保持窗口不退出。
                    "$command; exec \"$userShell\";"
                } else {
                    command
                }
            }

            return cmds.toTypedArray()
        }
    },

    /**
     * XTerm。
     */
    XTERM {

        override val executableName: String = "xterm"

        override val preferOS: OSType = OSType.LINUX

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            val cmds = mutableListOf(executableName)

            // 本软件没有标签功能，忽略 `newWindow` 参数。

            if (!command.isNullOrBlank()) {
                val userShell = SystemUtil.getShell().ifBlank { "/bin/sh" }

                /*
                 * `-e` 表示初始命令，必须在整个命令语句末端。
                 *
                 * `-e` 后的首个参数将被视为可执行文件路径，因此不能将待执行的命令拼接为整个字符串。
                 *
                 * `$SHELL -ic` 表示读取当前用户配置文件后再执行命令，否则部分环境变量未加载会导致找不到命令。
                 */
                cmds += "-e"
                cmds += userShell
                cmds += "-ic"
                cmds += if (keep) {
                    // `exec $SHELL` 表示前一条命令执行完毕后进入交互式 Shell，保持窗口不退出。
                    "$command; exec \"$userShell\";"
                } else {
                    command
                }
            }

            return cmds.toTypedArray()
        }
    },

    /**
     * MacOS Terminal。
     */
    MACOS_TERMINAL {

        override val executableName: String = "osascript"

        override val preferOS: OSType = OSType.MACOS

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            val cmds = mutableListOf(executableName)

            /*
             * Terminal 的 AppleScript 接口没有可靠的新建标签页方式：`do script` 不指定窗口时总是新建窗口，
             * 指定窗口时则会在当前标签页中执行。因此忽略 `newWindow` 参数，始终新建窗口。
             */
            val commandLine = when {
                command.isNullOrBlank() -> ""
                // 命令执行完毕后回到交互式 Shell，窗口自然保持。
                keep -> command
                // 命令执行完毕后退出 Shell，由 Terminal 根据配置决定是否关闭窗口。
                else -> "$command; exit"
            }

            // 转义 AppleScript 字符串字面量中的特殊字符。
            val escapedCommand = commandLine
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")

            /*
             * `-e` 表示一段脚本，多段 `-e` 会按顺序拼接为完整脚本。
             *
             * Terminal 未运行时先 `launch`（不打开窗口），避免 `do script` 与自动打开的默认窗口产生两个窗口。
             */
            val scriptLines = listOf(
                "tell application \"Terminal\"",
                "if not (application \"Terminal\" is running) then launch",
                "do script \"$escapedCommand\"",
                "activate",
                "end tell"
            )
            scriptLines.forEach { cmds += listOf("-e", it) }

            return cmds.toTypedArray()
        }
    },

    /**
     * Windows Terminal。
     */
    WINDOWS_TERMINAL {

        override val executableName: String = "wt"

        override val preferOS: OSType = OSType.WINDOWS

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            val cmds = mutableListOf(executableName)

            // `-w <窗口名称>` 表示在指定窗口打开，使用随机 ID 确保每次执行都创建新窗口。`-w 0` 表示复用最近使用的窗口。
            cmds += "-w"
            cmds += if (newWindow) Uuid.generateV4().toString() else "0"

            if (!command.isNullOrBlank()) {
                /*
                 * Windows Terminal 无法直接执行命令，此处使用 `cmd` 桥接执行目标命令。
                 *
                 * `/c` 表示命令执行完毕后终端自动关闭；`/k` 表示窗口保持打开。
                 */
                cmds += "cmd"
                cmds += if (keep) "/k" else "/c"
                cmds += command
            }

            return cmds.toTypedArray()
        }
    },

    /**
     * Windows PowerShell。
     */
    POWER_SHELL {

        override val executableName: String = "powershell"

        override val preferOS: OSType = OSType.WINDOWS

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            /*
             * 在 Windows 10 及以上版本，若安装了 Windows Terminal 再执行 `powershell` 命令，会启动 Windows Terminal，指明
             * `conhost` 则会启动传统控制台窗口。
             */
            val cmds = mutableListOf("conhost", executableName)

            // 本软件没有标签功能，忽略 `newWindow` 参数。

            if (keep) cmds += "-NoExit"

            if (!command.isNullOrBlank()) {
                cmds += "-Command"
                cmds += command
            }

            return cmds.toTypedArray()
        }
    },

    /**
     * Windows 命令提示符。
     */
    CMD {

        override val executableName: String = "cmd"

        override val preferOS: OSType = OSType.WINDOWS

        override fun onLaunch(command: String?, newWindow: Boolean, keep: Boolean): Array<String> {
            /*
             * 在 Windows 10 及以上版本，若安装了 Windows Terminal 再执行 `cmd` 命令，会启动 Windows Terminal，指明 `conhost`
             * 则会启动传统控制台窗口。
             */
            val cmds = mutableListOf("conhost", executableName)

            // 本软件没有标签功能，忽略 `newWindow` 参数。

            if (!command.isNullOrBlank()) {
                // `/c` 表示命令执行完毕后终端自动关闭；`/k` 表示窗口保持打开。
                cmds += if (keep) "/k" else "/c"
                cmds += command
            }

            return cmds.toTypedArray()
        }
    };
}
