package net.bi4vmr.androidtoolkit.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.window.Dialog
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import net.bi4vmr.androidtoolkit.core.LogicManager
import java.io.File


/**
 * 文件选择弹窗。
 *
 * @param[title] 窗口标题。
 * @param[hint] 背景遮罩层提示语。
 * @param[extensions] 允许的文件类型列表。若为空数组则不限制。
 * @param[onConfirm] 确认回调。第一参数为目标文件。
 * @param[onDismiss] 取消回调。
 */
@Composable
fun FileSelectWindow(
    title: String = "选择文件",
    hint: String = "请在系统窗口中完成操作。",
    extensions: Array<String> = emptyArray(),
    onConfirm: (File) -> Unit,
    onDismiss: () -> Unit
) {
    // FileKit 将在新窗口打开系统文件选择器，因此本弹窗仅用于遮住界面实现模态效果，尺寸占满父容器。
    Dialog(
        onDismissRequest = {}
    ) {
        /* 模态窗口提示语 */
        Text(hint)

        /* 系统文件选择窗口 */
        // 空值表示未加载配置，等到异步加载配置完成后再进行弹窗。
        var lastUseReadPath: File? by remember { mutableStateOf(null) }

        // 异步加载配置
        LaunchedEffect(Unit) {
            lastUseReadPath = LogicManager.getPathLastUseRead()
        }

        val readPath = lastUseReadPath
        if (readPath != null) {
            val filePicker = rememberFilePickerLauncher(
                // 限定文件类型
                type = if (extensions.isNotEmpty()) FileKitType.File(*extensions) else FileKitType.File(null),
                // 初始目录
                directory = PlatformFile(readPath),
                // 窗口标题
                dialogSettings = FileKitDialogSettings(title)
            ) { raw ->
                // 非空表示用户选择了文件，空值表示用户关闭了弹窗。
                raw?.file?.let {
                    onConfirm.invoke(it)

                    // 记录用户最后使用的目录
                    it.parentFile?.let { parent ->
                        LogicManager.savePathLastUseRead(parent)
                    }
                }

                onDismiss()
            }

            LaunchedEffect(Unit) {
                filePicker.launch()
            }
        }
    }
}


/**
 * 目录选择弹窗。
 *
 * @param[title] 窗口标题。
 * @param[hint] 背景遮罩层提示语。
 * @param[onConfirm] 确认回调。第一参数为目标目录。
 * @param[onDismiss] 取消回调。
 */
@Composable
fun DirectorySelectWindow(
    title: String = "选择目录",
    hint: String = "请在系统窗口中完成操作。",
    onConfirm: (directory: File) -> Unit,
    onDismiss: () -> Unit
) {
    // FileKit 将在新窗口打开系统文件选择器，因此本弹窗仅用于遮住界面实现模态效果，尺寸占满父容器。
    Dialog(
        onDismissRequest = {}
    ) {
        /* 模态窗口提示语 */
        Text(hint)

        /* 系统文件选择窗口 */
        // 空值表示未加载配置，等到异步加载配置完成后再进行弹窗。
        var lastUseReadPath: File? by remember { mutableStateOf(null) }

        // 异步加载配置
        LaunchedEffect(Unit) {
            lastUseReadPath = LogicManager.getPathLastUseRead()
        }

        val readPath = lastUseReadPath
        if (readPath != null) {
            val dirPicker = rememberDirectoryPickerLauncher(
                // 初始目录
                directory = PlatformFile(readPath),
                // 窗口标题
                dialogSettings = FileKitDialogSettings(title)
            ) { raw ->
                // 非空表示用户选择了目录，空值表示用户关闭了弹窗。
                raw?.file?.let {
                    onConfirm.invoke(it)

                    // 记录用户最后使用的目录
                    it.parentFile?.let { parent ->
                        LogicManager.savePathLastUseRead(parent)
                    }
                }

                onDismiss()
            }

            LaunchedEffect(Unit) {
                dirPicker.launch()
            }
        }
    }
}
