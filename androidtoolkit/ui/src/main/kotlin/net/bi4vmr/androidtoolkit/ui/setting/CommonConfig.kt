package net.bi4vmr.androidtoolkit.ui.setting

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.base.constants.ConfigDefaults
import net.bi4vmr.androidtoolkit.base.enums.DarkMode
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.*
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.androidtoolkit.ui.component.APPOutlinedButton
import net.bi4vmr.androidtoolkit.ui.component.DirectorySelectWindow
import org.jetbrains.compose.resources.stringResource
import java.io.File

/**
 * 通用配置。
 */
@Composable
fun CommonConfig() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager

    val darkMode: DarkMode by logicManager.darkModeFlow.collectAsStateWithLifecycle(DarkMode.AUTO)
    val nodeName: String by logicManager.nodeNameFlow.collectAsStateWithLifecycle("")
    val outputPath: File by logicManager.outputPathFlow.collectAsStateWithLifecycle(File(""))

    var darkModeInput: DarkMode by remember(darkMode) { mutableStateOf(darkMode) }
    var nodeNameInput: String by remember(nodeName) { mutableStateOf(nodeName) }
    var outputPathInput: String by remember(outputPath) { mutableStateOf(outputPath.absolutePath) }
    var outputPathInvalid: Boolean by remember { mutableStateOf(false) }

    var errorText: String by remember { mutableStateOf("") }

    var outputPathDialogState: Boolean by remember(Unit) { mutableStateOf(false) }


    SettingSection(stringResource(Res.string.setting_common)) {
        SettingColumn(label = stringResource(Res.string.setting_common_dark_mode)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = (darkModeInput == DarkMode.AUTO),
                    onClick = { darkModeInput = DarkMode.AUTO }
                )
                Text(stringResource(Res.string.setting_common_dark_mode_auto))
                RadioButton(
                    selected = (darkModeInput == DarkMode.LIGHT),
                    onClick = { darkModeInput = DarkMode.LIGHT }
                )
                Text(stringResource(Res.string.setting_common_dark_mode_light))
                RadioButton(
                    selected = (darkModeInput == DarkMode.DARK),
                    onClick = { darkModeInput = DarkMode.DARK }
                )
                Text(stringResource(Res.string.setting_common_dark_mode_dark))
            }
        }

        SettingColumn(
            label = stringResource(Res.string.setting_common_node_name),
            description = stringResource(Res.string.setting_common_node_name_info)
        ) {
            OutlinedTextField(
                value = nodeNameInput,
                onValueChange = { newValue ->
                    nodeNameInput = newValue
                }
            )
        }

        SettingColumn(
            label = "默认输出目录",
            description = "设备日志、截屏、录屏等文件的默认保存位置。"
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = outputPathInput,
                    onValueChange = { newValue -> outputPathInput = newValue },
                    singleLine = true,
                    isError = outputPathInvalid,
                    modifier = Modifier.weight(1F)
                )

                Spacer(Modifier.width(Dimens.Layout.Space))

                APPOutlinedButton(
                    text = "选择目录",
                    icon = Icons.Folder,
                    onClick = { outputPathDialogState = true }
                )
            }
        }

        // 错误提示
        val errorHint = errorText
        if (errorHint.isNotBlank()) {
            Text(
                text = errorHint,
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(onClick = {
                /* 如果输入框为空，将其设为默认值。 */
                if (nodeNameInput.isBlank()) {
                    nodeNameInput = ConfigDefaults.COMMON_NODE_NAME
                }
                if (outputPathInput.isBlank()) {
                    outputPathInput = ConfigDefaults.COMMON_OUTPUT_PATH
                }

                /* 检查输出目录是否符合规则 */
                val outputPathFile = File(outputPathInput)
                if (!outputPathFile.exists() || !outputPathFile.isDirectory) {
                    outputPathInvalid = true
                    errorText = "输出目录不存在或不是目录，请重新选择。"
                    return@Button
                }

                /* 未因错误提前返回，则重置错误状态并保存配置。 */
                errorText = ""
                outputPathInvalid = false

                globalStateManager.logicManager.saveDarkMode(darkModeInput)
                globalStateManager.logicManager.saveNodeName(nodeNameInput)
                globalStateManager.logicManager.saveOutputPath(outputPathFile)
            }) {
                Icon(Icons.Save, null)
                Spacer(Modifier.width(Dimens.Layout.Space))
                Text(stringResource(Res.string.button_save))
            }
        }


        if (outputPathDialogState) {
            DirectorySelectWindow(
                onConfirm = { directory -> outputPathInput = directory.absolutePath },
                onDismiss = { outputPathDialogState = false }
            )
        }
    }
}
