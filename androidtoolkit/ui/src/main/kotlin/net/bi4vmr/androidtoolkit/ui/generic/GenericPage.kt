package net.bi4vmr.androidtoolkit.ui.generic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.Res
import net.bi4vmr.androidtoolkit.ui.button_close
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.androidtoolkit.ui.component.APPOutlinedButton
import net.bi4vmr.androidtoolkit.ui.component.DeviceSelectPanel
import net.bi4vmr.androidtoolkit.ui.component.InfoRow
import net.bi4vmr.androidtoolkit.ui.component.MultiLineInfoRow
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolder
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolderType
import net.bi4vmr.androidtoolkit.ui.component.ToastManager
import net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding.XOutlinedButton
import net.bi4vmr.androidtoolkit.ui.error_unknown
import net.bi4vmr.tool.kotlin.external.adb.common.enums.AndroidVersion
import net.bi4vmr.tool.kotlin.external.adb.common.enums.DeviceState
import net.bi4vmr.tool.kotlin.external.adb.common.model.ADBDevice
import net.bi4vmr.tool.kotlin.external.adb.common.model.FocusInfo
import net.bi4vmr.tool.kotlin.external.adb.model.LocalDevice
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

/**
 * 页面：通用（主页）。
 */
@Composable
fun GenericPage() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current

    val viewModel: GenericPageViewModel = viewModel { GenericPageViewModel(globalStateManager) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // 侧边栏占据整个面板的 40%，且最大不超过 350 dp。
        val panelWidth = (maxWidth * 0.4F).coerceIn(200.dp, 350.dp)

        Row(modifier = Modifier.fillMaxSize()) {
            // 左栏：设备选择器
            DeviceSelectPanel(Modifier.fillMaxHeight().width(panelWidth))

            VerticalDivider()

            // 右栏：设备信息面板
            DeviceInfoPanel(
                viewModel = viewModel,
                modifier = Modifier.fillMaxHeight().weight(1F)
            )
        }
    }
}


/**
 * 设备信息面板。
 */
@Composable
private fun DeviceInfoPanel(
    viewModel: GenericPageViewModel,
    modifier: Modifier = Modifier
) {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager
    val toastManager: ToastManager = globalStateManager.toastManager

    val selectedDevice: ADBDevice? by logicManager.selectedDeviceFlow.collectAsStateWithLifecycle()

    val device = selectedDevice
    // 占位控件：未选中设备
    if (device == null) {
        PlaceHolder(
            type = PlaceHolderType.Info,
            info = "请选择设备",
            modifier = modifier
        )
        return
    }

    // 占位控件：设备未就绪
    if (device.getState() != DeviceState.ONLINE) {
        PlaceHolder(
            type = PlaceHolderType.Warning,
            info = "设备未就绪",
            detail = "当前状态：${device.getState().name}",
            modifier = modifier
        )
        return
    }


    Column(
        modifier = modifier.padding(Dimens.Layout.Padding)
    ) {
        Column(
            modifier = Modifier
                .weight(1F)
                .verticalScroll(rememberScrollState())
        ) {
            BaseInfoPanel(viewModel)

            HorizontalDivider()

            FocusInfoPanel(
                viewModel = viewModel,
                modifier = Modifier.padding(vertical = Dimens.Layout.Space)
            )
        }

        HorizontalDivider()

        ControlPanel(viewModel)
    }
}


/**
 * 基本信息面板。
 */
@Composable
private fun BaseInfoPanel(
    viewModel: GenericPageViewModel,
    modifier: Modifier = Modifier
) {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager
    val selectedDevice: ADBDevice? by logicManager.selectedDeviceFlow.collectAsStateWithLifecycle()

    val device = selectedDevice ?: return

    // 品牌
    val brand by produceState(initialValue = "-", device) {
        value = viewModel.getSelectedExecutor().getBrand(device.getSN())
            .ifBlank { "-" }
    }
    // 型号
    val model by produceState(initialValue = "-", device) {
        value = viewModel.getSelectedExecutor().getModel(device.getSN())
            .ifBlank { "-" }
    }
    // 系统版本
    val osVersion by produceState(initialValue = AndroidVersion.UNKNOWN, device) {
        val rawValue = viewModel.getSelectedExecutor().getOSVersion(device.getSN())
        value = AndroidVersion.fromVersion(rawValue)
    }

    Column {
        Text("基本信息")
        InfoRow("序号：", device.getSN())
        InfoRow("品牌：", brand)
        InfoRow("型号：", model)
        InfoRow("系统：", osVersion.standardName)
    }
}


/**
 * 焦点信息面板。
 */
@Composable
private fun FocusInfoPanel(
    viewModel: GenericPageViewModel,
    modifier: Modifier = Modifier
) {
    // 焦点信息
    val focusInfo: FocusInfo by viewModel.focusInfoFlow.collectAsStateWithLifecycle()
    // 焦点信息刷新状态
    val focusInfoRefreshState: Boolean by viewModel.focusInfoRefreshStateFlow.collectAsStateWithLifecycle()
    // 焦点信息自动刷新间隔
    val focusInfoRefreshInterval: Duration? by viewModel.focusInfoRefreshIntervalFlow.collectAsStateWithLifecycle()


    DisposableEffect(Unit) {
        if (viewModel.lastFocusInfoAutoRefreshState) {
            viewModel.setFocusInfoAutoRefresh(true)
        }

        onDispose {
            // 页面关闭时，取消自动刷新，避免后台继续刷新导致资源浪费。
            viewModel.setFocusInfoAutoRefresh(false)
        }
    }


    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("焦点信息", modifier = Modifier.weight(1F))

            Checkbox(
                checked = (focusInfoRefreshInterval != null),
                onCheckedChange = {
                    viewModel.setFocusInfoAutoRefresh(it)
                    viewModel.lastFocusInfoAutoRefreshState = it
                },
                modifier = Modifier.size(Dimens.Icon.Normal)
            )
            Spacer(Modifier.size(Dimens.Layout.SpaceSmall))
            Text("自动刷新")

            Spacer(Modifier.size(Dimens.Layout.Space))

            // 手动刷新按钮或加载中动画
            if (focusInfoRefreshState) {
                CircularProgressIndicator(modifier = Modifier.size(Dimens.Icon.Normal))
            } else {
                IconButton(
                    modifier = Modifier.size(Dimens.Icon.Normal),
                    onClick = { viewModel.refreshFocusInfo() }
                ) {
                    Icon(
                        imageVector = Icons.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.Icon.Normal)
                    )
                }
            }
        }

        Text("屏幕 ID：# ${focusInfo.displayID}")
        MultiLineInfoRow("前台包名：", focusInfo.activityPackage)
        val activityFullName = if (focusInfo.activityClass.startsWith(".")) {
            "${focusInfo.activityPackage}${focusInfo.activityClass}"
        } else {
            focusInfo.activityPackage
        }
        MultiLineInfoRow("Activity：", activityFullName)
        MultiLineInfoRow("Window：", focusInfo.windowName)
    }
}

/**
 * 快捷控制面板。
 */
@Composable
private fun ControlPanel(
    viewModel: GenericPageViewModel,
    modifier: Modifier = Modifier
) {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager
    val toastManager: ToastManager = globalStateManager.toastManager

    val selectedDevice: ADBDevice? by logicManager.selectedDeviceFlow.collectAsStateWithLifecycle()
    val device = selectedDevice ?: return

    val taskScope = rememberCoroutineScope()
    // 任务执行失败消息。存在内容时弹窗提示用户，并在弹窗关闭后清空。
    var taskError: String? by remember { mutableStateOf(null) }
    // 任务执行状态：切换 Root 身份。
    var rootExecuting: Boolean by remember { mutableStateOf(false) }


    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
    ) {
        Text("快捷操作")
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall)) {
            XOutlinedButton(
                onClick = {
                    viewModel.startCast()
                }
            ) { Text("远程控制") }

            XOutlinedButton(
                onClick = {
                    // TODO
                }
            ) { Text("截屏") }

            XOutlinedButton(
                onClick = {
                    logicManager.selectedExecutorFlow.value.openShell(device.getSN())
                }
            ) { Text("打开 Shell") }

            XOutlinedButton(
                onClick = {
                    if (device is LocalDevice) {
                        val state = device.startRemoteControl()
                        globalStateManager.toastManager.show("启动远程调试 -> $state")
                    }
                }
            ) { Text("开启远程调试") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall)) {
            APPOutlinedButton(
                text = "Root",
                icon = Icons.Refresh,
                loading = rootExecuting,
                onClick = {
                    taskScope.launch {
                        try {
                            rootExecuting = true
                            viewModel.getSelectedExecutor().root(device.getSN())
                            toastManager.show("Root -> ${"成功"}")
                        } catch (e: Exception) {
                            val message = e.message ?: getString(Res.string.error_unknown)
                            taskError = message
                        } finally {
                            rootExecuting = false
                        }
                    }
                }
            )

            XOutlinedButton(
                onClick = {
                    runBlocking {
                        runCatching {
                            viewModel.getSelectedExecutor().remount(device.getSN())
                            globalStateManager.toastManager.show("Remount -> ${"成功"}")
                        }.onFailure {
                            globalStateManager.toastManager.show("Remount -> ${it.message}")
                        }
                    }
                }
            ) { Text("Remount") }

            XOutlinedButton(
                onClick = {
                    runBlocking {
                        runCatching {
                            viewModel.getSelectedExecutor().openSettings(device.getSN())
                            globalStateManager.toastManager.show("打开系统设置 -> 成功")
                        }.onFailure {
                            globalStateManager.toastManager.show("打开系统设置 -> ${it.message}")
                        }
                    }
                }
            ) { Text("系统设置") }

            XOutlinedButton(
                onClick = {
                    runBlocking {
                        runCatching {
                            viewModel.getSelectedExecutor().openDevelopmentSettings(device.getSN())
                            globalStateManager.toastManager.show("打开开发者模式 -> 成功")
                        }.onFailure {
                            globalStateManager.toastManager.show("打开开发者模式 -> ${it.message}")
                        }
                    }
                }
            ) { Text("开发者模式") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            XOutlinedButton(
                onClick = {
                    runBlocking {
                        viewModel.getSelectedExecutor().reboot(device.getSN())
                    }
                }
            ) { Text("重启") }

            XOutlinedButton(
                onClick = {
                    runBlocking {
                        viewModel.getSelectedExecutor().reboot(device.getSN(), "recovery")
                    }
                }
            ) { Text("Recovery") }

            XOutlinedButton(
                onClick = {
                    runBlocking {
                        viewModel.getSelectedExecutor().reboot(device.getSN(), "bootloader")
                    }
                }
            ) { Text("Bootloader") }
        }
    }


    val errorMessage = taskError
    if (errorMessage != null) {
        Dialog(
            onDismissRequest = { taskError = null }
        ) {
            Surface(
                shape = RoundedCornerShape(Dimens.Layout.DialogCorner)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                    modifier = Modifier.padding(Dimens.Layout.DialogPadding)
                ) {
                    Text("错误消息")

                    Text(errorMessage)

                    XOutlinedButton(
                        modifier = Modifier.align(Alignment.End),
                        onClick = { taskError = null }
                    ) { Text(stringResource(Res.string.button_close)) }
                }
            }
        }
    }
}
