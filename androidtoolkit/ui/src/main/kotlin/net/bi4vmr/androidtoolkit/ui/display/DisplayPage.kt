package net.bi4vmr.androidtoolkit.ui.display

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.Res
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.androidtoolkit.ui.component.APPOutlinedButton
import net.bi4vmr.androidtoolkit.ui.component.APPRecordButton
import net.bi4vmr.androidtoolkit.ui.component.DeviceSelectPanel
import net.bi4vmr.androidtoolkit.ui.component.InfoRow
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolder
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolderType
import net.bi4vmr.androidtoolkit.ui.component.RecordButtonState
import net.bi4vmr.androidtoolkit.ui.component.SegmentedTab
import net.bi4vmr.androidtoolkit.ui.component.SegmentedTabRow
import net.bi4vmr.androidtoolkit.ui.component.ToastManager
import net.bi4vmr.androidtoolkit.ui.component.ToastType
import net.bi4vmr.androidtoolkit.ui.component.XOutlinedButton
import net.bi4vmr.androidtoolkit.ui.component.XOutlinedTextField
import net.bi4vmr.androidtoolkit.ui.displayselectpanel_title
import net.bi4vmr.androidtoolkit.ui.error_unknown
import net.bi4vmr.tool.kotlin.external.adb.common.model.ActivityInfo
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplayDensity
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplayInfo
import net.bi4vmr.tool.kotlin.external.adb.common.model.DisplaySize
import net.bi4vmr.tool.kotlin.external.adb.common.model.WindowInfo
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * 显示管理页面。
 */
@Composable
fun DisplayPage() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current

    val viewModel: DisplayPageViewModel = viewModel { DisplayPageViewModel(globalStateManager) }

    val displays: List<DisplayInfo> by viewModel.displaysFlow.collectAsStateWithLifecycle()
    val selectedDisplay: DisplayInfo? by viewModel.selectedDisplayFlow.collectAsStateWithLifecycle()


    DisposableEffect(Unit) {
        onDispose {
            // 页面关闭时，取消自动刷新，避免后台继续刷新导致资源浪费。
            viewModel.setActivitiesAutoRefresh(false)
            viewModel.setWindowsAutoRefresh(false)
        }
    }


    BoxWithConstraints(Modifier.fillMaxSize()) {
        // 侧边栏占据整个面板的 40%，且最大不超过 350 dp。
        val panelWidth = (maxWidth * 0.4F).coerceIn(200.dp, 350.dp)

        Row(modifier = Modifier.fillMaxSize()) {
            // 左栏：设备与屏幕列表
            Column(Modifier.fillMaxHeight().width(panelWidth)) {
                // 设备选择面板
                DeviceSelectPanel(modifier = Modifier.weight(0.5F))

                HorizontalDivider()

                // 屏幕选择面板
                DisplaySelectPanel(
                    viewModel = viewModel,
                    displays = displays,
                    selectedDisplay = selectedDisplay,
                    onSelect = { viewModel.selectDisplay(it) },
                    modifier = Modifier.weight(0.5F)
                )
            }

            VerticalDivider()

            // 右栏：屏幕详情
            val display = selectedDisplay

            // 占位控件：未选中设备
            if (display == null) {
                PlaceHolder(
                    type = PlaceHolderType.Info,
                    info = "请选择设备"
                )
                return@Row
            }

            Column(Modifier.fillMaxHeight().weight(1F)) {
                DisplayDetailPanel(
                    viewModel = viewModel,
                    display = display,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}


@Composable
private fun DisplaySelectPanel(
    viewModel: DisplayPageViewModel,
    displays: List<DisplayInfo>,
    selectedDisplay: DisplayInfo?,
    onSelect: (DisplayInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
        modifier = modifier.padding(Dimens.Layout.Padding)
    ) {
        // 标题栏
        Row {
            Text(
                text = stringResource(Res.string.displayselectpanel_title),
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(Modifier.weight(1F))

            // 刷新按钮
            IconButton(
                modifier = Modifier.size(Dimens.Icon.Normal),
                onClick = { viewModel.refreshDisplays() }
            ) {
                Icon(Icons.Refresh, null, Modifier.size(Dimens.Icon.Normal))
            }
        }


        if (displays.isEmpty()) {
            PlaceHolder(
                type = PlaceHolderType.Info,
                info = "请选择设备"
            )
            return@Column
        }

        Box(Modifier.weight(1F).fillMaxWidth()) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(displays, key = { it.id }) { display ->
                    DisplayListItem(
                        display = display,
                        selected = (display == selectedDisplay),
                        onClick = onSelect
                    )
                }
            }
        }
    }
}


/**
 * 屏幕列表表项。
 */
@Composable
private fun DisplayListItem(
    display: DisplayInfo,
    selected: Boolean,
    onClick: (display: DisplayInfo) -> Unit
) {
    val shape = CardDefaults.shape
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .clickable { onClick(display) }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(Dimens.Layout.Space)
        ) {
            val icon = if (display.isMirrorDevice()) Icons.ScreenCast else Icons.Screen
            Icon(icon, null, modifier = Modifier.size(Dimens.Icon.Small))
            Spacer(Modifier.width(Dimens.Layout.Space))
            Text("# ${display.id}")
            Spacer(Modifier.weight(1F))
            Text("${display.width} × ${display.height}")
        }
    }
}


/**
 * 屏幕详情面板。
 */
@Composable
private fun DisplayDetailPanel(
    viewModel: DisplayPageViewModel,
    display: DisplayInfo,
    modifier: Modifier = Modifier
) {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager
    val toastManager: ToastManager = globalStateManager.toastManager
    val taskScope = rememberCoroutineScope()

    var tabs: Tabs by remember { mutableStateOf(Tabs.BASE) }

    Column(modifier.padding(Dimens.Layout.Padding)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SegmentedTabRow {
                Tabs.entries.forEach { tab ->
                    SegmentedTab(
                        selected = (tab == tabs),
                        onClick = { tabs = tab }
                    ) {
                        Text(text = stringResource(tab.titleRes), maxLines = 1)
                    }
                }
            }
        }

        Spacer(Modifier.width(Dimens.Layout.Space))

        Column(Modifier.weight(1F)) {
            when (tabs) {
                Tabs.BASE -> BaseInfo(viewModel, display)

                Tabs.ACTIVITIES -> ActivityInfo(viewModel)

                Tabs.WINDOWS -> WindowInfo(viewModel)
            }
        }

        HorizontalDivider()

        /* 底栏：快捷操作 */
        Text("快捷操作")
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.Space)) {
            // 任务执行状态：截图。
            var screenshotExecuting: Boolean by remember { mutableStateOf(false) }

            APPOutlinedButton(
                text = "远程控制",
                icon = Icons.ScreenCast,
                onClick = { viewModel.startCast() }
            )

            APPOutlinedButton(
                text = "截屏",
                icon = Icons.ScreenShot,
                onClick = {
                    taskScope.launch {
                        try {
                            screenshotExecuting = true
                            viewModel.screenshot()
                            toastManager.show("截图 -> ${"成功"}")
                        } catch (e: Exception) {
                            val message = e.message ?: getString(Res.string.error_unknown)
                            toastManager.show("截图 -> ${"失败"}\n$message", ToastType.ERROR)
                        } finally {
                            screenshotExecuting = false
                        }
                    }
                }
            )

            val recordState: RecordButtonState by viewModel.recordStateFlow.collectAsStateWithLifecycle()
            APPRecordButton(
                state = recordState,
                onClick = {
                    viewModel.toggleScreenRecord { file, error ->
                        if (error != null) {
                            val message = error.message ?: "未知错误"
                            toastManager.show("录像 -> 失败\n$message", ToastType.ERROR)
                        } else {
                            toastManager.show("录像 -> 成功\n${file?.absolutePath}", ToastType.SUCCESS)
                        }
                    }
                }
            )
        }
    }
}


/**
 * 基本信息面板。
 */
@Composable
private fun BaseInfo(
    viewModel: DisplayPageViewModel,
    display: DisplayInfo,
    modifier: Modifier = Modifier
) {
    val toastManager: ToastManager = viewModel.globalStateManager.toastManager

    val size: DisplaySize? by viewModel.sizeInfoFlow.collectAsStateWithLifecycle()
    val density: DisplayDensity? by viewModel.densityInfoFlow.collectAsStateWithLifecycle()

    var widthInput by remember(size) { mutableStateOf(size?.getWidth()?.toString() ?: "") }
    var widthInvalid: Boolean by remember(size) { mutableStateOf(false) }
    var heightInput by remember(size) { mutableStateOf(size?.getHeight()?.toString() ?: "") }
    var heightInvalid: Boolean by remember(size) { mutableStateOf(false) }
    var densityInput by remember(density) { mutableStateOf(density?.getDensity()?.toString() ?: "") }
    var densityInvalid: Boolean by remember(density) { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
        modifier = modifier.verticalScroll(rememberScrollState())
    ) {
        InfoRow("屏幕 ID", display.id)
        InfoRow("物理 ID", display.uniqueID.ifEmpty { "-" })
        InfoRow("分辨率", "${display.width} x ${display.height}")
        InfoRow("所属设备", display.sn.ifEmpty { "-" })

        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space)) {
            /* 分辨率 */
            val currentSize = size
            if (currentSize == null) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("无法获取分辨率信息", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                Row {
                    Text("分辨率")
                    Spacer(Modifier.weight(1F))
                    Text("${currentSize.getWidth()} x ${currentSize.getHeight()} | ")
                    Text(if (currentSize.hasOverride()) "用户设置" else "系统默认")
                }
                Row {
                    XOutlinedTextField(
                        value = widthInput,
                        onValueChange = { widthInput = it.filter(Char::isDigit) },
                        label = { Text("宽度") },
                        singleLine = true,
                        isError = widthInvalid,
                        modifier = Modifier.width(120.dp)
                    )
                    Text(" x ", Modifier.padding(horizontal = Dimens.Layout.SpaceSmall))
                    XOutlinedTextField(
                        value = heightInput,
                        onValueChange = { heightInput = it.filter(Char::isDigit) },
                        label = { Text("高度") },
                        singleLine = true,
                        isError = heightInvalid,
                        modifier = Modifier.width(120.dp)
                    )

                    XOutlinedButton(
                        onClick = {
                            val widthNumber = widthInput.toIntOrNull()
                            if (widthNumber == null) {
                                widthInvalid = true
                                toastManager.show("尺寸必须为整数！", ToastType.ERROR)
                                return@XOutlinedButton
                            }

                            val heightNumber = heightInput.toIntOrNull()
                            if (heightNumber == null) {
                                heightInvalid = true
                                toastManager.show("尺寸必须为整数！", ToastType.ERROR)
                                return@XOutlinedButton
                            }

                            viewModel.setDisplaySize(widthNumber, heightNumber) { error ->
                                if (error != null) {
                                    toastManager.show("修改失败！\n${error.message}", ToastType.ERROR)
                                } else {
                                    toastManager.show("修改成功！", ToastType.SUCCESS)
                                }
                            }
                        },
                        enabled = widthInput != currentSize.getWidth().toString() ||
                                heightInput != currentSize.getHeight().toString()
                    ) {
                        Text("修改")
                    }
                    Spacer(Modifier.width(Dimens.Layout.Space))
                    XOutlinedButton(
                        onClick = {
                            viewModel.resetDisplaySize { error ->
                                if (error != null) {
                                    toastManager.show("还原失败！\n${error.message}", ToastType.ERROR)
                                } else {
                                    toastManager.show("还原成功！", ToastType.SUCCESS)
                                }
                            }
                        },
                        enabled = currentSize.hasOverride(),
                    ) {
                        Text("还原")
                    }
                }
            }

            /* 像素密度 */
            val currentDensity = density
            if (currentDensity == null) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("无法获取分辨率信息", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                Row {
                    Text("像素密度")
                    Spacer(Modifier.weight(1F))
                    Text("${currentDensity.getDensity()} | ")
                    Text(if (currentDensity.hasOverride()) "用户设置" else "系统默认")
                }

                Row {
                    XOutlinedTextField(
                        value = densityInput,
                        onValueChange = { densityInput = it.filter(Char::isDigit) },
                        label = { Text("密度") },
                        singleLine = true,
                        isError = densityInvalid,
                        modifier = Modifier.width(120.dp)
                    )

                    XOutlinedButton(
                        onClick = {
                            val densityNumber = densityInput.toIntOrNull()
                            if (densityNumber == null) {
                                densityInvalid = true
                                toastManager.show("密度必须为整数！", ToastType.ERROR)
                                return@XOutlinedButton
                            }

                            viewModel.setDisplayDensity(densityNumber) { error ->
                                if (error != null) {
                                    toastManager.show("修改失败！\n${error.message}", ToastType.ERROR)
                                } else {
                                    toastManager.show("修改成功！", ToastType.SUCCESS)
                                }
                            }
                        },
                        enabled = densityInput != currentDensity.getDensity().toString()
                    ) {
                        Text("修改")
                    }
                    Spacer(Modifier.width(Dimens.Layout.Space))
                    XOutlinedButton(
                        onClick = {
                            viewModel.resetDisplayDensity { error ->
                                if (error != null) {
                                    toastManager.show("还原失败！\n${error.message}", ToastType.ERROR)
                                } else {
                                    toastManager.show("还原成功！", ToastType.SUCCESS)
                                }
                            }
                        },
                        enabled = currentDensity.hasOverride(),
                    ) {
                        Text("还原")
                    }
                }
            }
        }
    }
}

/**
 * Activity 信息面板。
 */
@Composable
private fun ActivityInfo(
    viewModel: DisplayPageViewModel
) {
    val activities by viewModel.activitiesFlow.collectAsStateWithLifecycle()
    // Activity 列表刷新状态
    val refreshState by viewModel.activitiesRefreshStateFlow.collectAsStateWithLifecycle()
    // Activity 列表是否自动刷新
    var autoRefresh by remember { mutableStateOf(viewModel.isActivitiesAutoRefresh()) }

    Column {
        RefreshHeader(
            title = "Activity 列表",
            autoRefresh = autoRefresh,
            onAutoRefreshChange = {
                autoRefresh = it
                viewModel.setActivitiesAutoRefresh(it)
            },
            refreshing = refreshState,
            onRefresh = { viewModel.refreshActivities() }
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            modifier = Modifier.weight(1F)
        ) {
            items(activities, key = { it.hash }) { activity ->
                ActivityListItem(activity)
            }
        }
    }
}


@Composable
private fun ActivityListItem(activity: ActivityInfo) {
    ComponentCard(
        displayID = activity.displayID,
        title = activity.componentName,
        subtitle = activity.taskAffinity,
        extra = "Task ${activity.taskID}  ·  User ${activity.userID}  ·  ${if (activity.resumed) "Resumed" else ""}"
    )
}

/**
 * Window 信息面板。
 */
@Composable
private fun WindowInfo(
    viewModel: DisplayPageViewModel
) {
    val windows by viewModel.windowsFlow.collectAsStateWithLifecycle()
    // Window 列表刷新状态
    val refreshState by viewModel.windowsRefreshStateFlow.collectAsStateWithLifecycle()
    // Window 列表是否自动刷新
    var autoRefresh by remember { mutableStateOf(viewModel.isWindowsAutoRefresh()) }

    Column {
        RefreshHeader(
            title = "Window 列表",
            autoRefresh = autoRefresh,
            onAutoRefreshChange = {
                autoRefresh = it
                viewModel.setWindowsAutoRefresh(it)
            },
            refreshing = refreshState,
            onRefresh = { viewModel.refreshWindows() }
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            modifier = Modifier.weight(1F)
        ) {
            items(windows, key = { it.hash }) { window ->
                WindowListItem(window)
            }
        }
    }
}

/**
 * 列表标题栏：标题、自动刷新开关与手动刷新按钮。
 */
@Composable
private fun RefreshHeader(
    title: String,
    autoRefresh: Boolean,
    onAutoRefreshChange: (Boolean) -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(title, modifier = Modifier.weight(1F))

        Checkbox(
            checked = autoRefresh,
            onCheckedChange = onAutoRefreshChange,
            modifier = Modifier.size(Dimens.Icon.Normal)
        )
        Spacer(Modifier.size(Dimens.Layout.SpaceSmall))
        Text("自动刷新")

        Spacer(Modifier.size(Dimens.Layout.Space))

        // 手动刷新按钮或加载中动画
        if (refreshing) {
            CircularProgressIndicator(modifier = Modifier.size(Dimens.Icon.Normal))
        } else {
            IconButton(
                modifier = Modifier.size(Dimens.Icon.Normal),
                onClick = onRefresh
            ) {
                Icon(
                    imageVector = Icons.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.Icon.Normal)
                )
            }
        }
    }
}

@Composable
private fun WindowListItem(window: WindowInfo) {
    ComponentCard(
        displayID = window.displayID,
        title = window.title,
        subtitle = window.packageName.ifEmpty { "-" },
        extra = "${if (window.visible == true) "可见" else "不可见"}  ·  User ${window.userID}  ·  ${window.hash}"
    )
}

@Composable
private fun ComponentCard(displayID: String, title: String, subtitle: String, extra: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(Dimens.Layout.Padding)
        ) {
            Text(
                "#${displayID.ifEmpty { "?" }}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(40.dp)
            )
            Column(Modifier.weight(1F)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(Dimens.Layout.Space))
            Text(
                extra,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
