package net.bi4vmr.androidtoolkit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.core.task.FileTransferTask
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.ui.about.AboutPage
import net.bi4vmr.androidtoolkit.ui.apps.AppsPage
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.Pages
import net.bi4vmr.androidtoolkit.ui.component.ToastHost
import net.bi4vmr.androidtoolkit.ui.display.ADBCastWindow
import net.bi4vmr.androidtoolkit.ui.display.CastRecord
import net.bi4vmr.androidtoolkit.ui.display.DisplayPage
import net.bi4vmr.androidtoolkit.ui.files.FilesPage
import net.bi4vmr.androidtoolkit.ui.generic.GenericPage
import net.bi4vmr.androidtoolkit.ui.setting.SettingPage
import net.bi4vmr.androidtoolkit.ui.task.FileTransferTaskDialog
import net.bi4vmr.androidtoolkit.ui.task.TaskDialog
import net.bi4vmr.androidtoolkit.ui.task.TaskPage
import net.bi4vmr.androidtoolkit.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

// 全局状态管理
val LocalGlobalStateManager = staticCompositionLocalOf { GlobalStateManager() }


/**
 * 应用主界面。
 */
@Composable
fun App() {
    val globalStateManager: GlobalStateManager = remember { GlobalStateManager() }
    val logicManager: LogicManager = globalStateManager.logicManager

    CompositionLocalProvider(LocalGlobalStateManager provides globalStateManager) {
        AppTheme(globalStateManager) {
            Surface {
                /* 根容器 */
                Row {
                    var currentPage: Pages by remember { mutableStateOf(Pages.GENERAL) }

                    /* 左栏：导航栏 */
                    NavigationRail {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = Dimens.Layout.Padding)
                        ) {
                            Pages.entries.forEach { page ->
                                NavigationRailItem(
                                    selected = (currentPage == page),
                                    icon = {
                                        Icon(
                                            imageVector = page.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(Dimens.Icon.Large)
                                        )
                                    },
                                    label = { Text(stringResource(page.titleRes)) },
                                    onClick = { currentPage = page }
                                )
                            }
                        }
                    }

                    VerticalDivider()

                    /* 右栏：选中的页面 */
                    when (currentPage) {
                        Pages.GENERAL -> GenericPage()
                        Pages.DISPLAY -> DisplayPage()
                        Pages.APP -> AppsPage()
                        Pages.FILE -> FilesPage()
                        Pages.TASK -> TaskPage()
                        Pages.SETTING -> SettingPage()
                        Pages.ABOUT -> AboutPage()
                    }
                }

                /* 全局消息气泡层 */
                ToastHost(globalStateManager.toastManager)
            }

            /* 前台任务窗口 */
            val foregroundTask: TaskInfo? by logicManager.foregroundTaskFlow.collectAsStateWithLifecycle()
            foregroundTask?.let { task ->
                when (task) {
                    is FileTransferTask -> {
                        FileTransferTaskDialog(task = task, onDismiss = { logicManager.setForegroundTask(null) })
                    }
                    else -> TaskDialog(task = task, onDismiss = { logicManager.setForegroundTask(null) })
                }
            }

            /* 配对申请确认：多个申请按顺序逐个展示 */
            val pendingPairings by globalStateManager.logicManager.pendingPairingsFlow.collectAsState()
            val pending = pendingPairings.firstOrNull()
            pending?.let { p ->
                AlertDialog(
                    onDismissRequest = { p.reject() },
                    title = { Text("配对申请") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("设备名称：${p.getClientName()}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "客户端证书指纹：${p.getClientFingerprint()}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text("配对码：${p.getSASCode()}", style = MaterialTheme.typography.headlineMedium)
                            Text("请核对客户端显示的配对码，仅在两端完全一致时批准；不一致说明通信可能被劫持。")
                        }
                    },
                    confirmButton = { TextButton(onClick = { p.approve() }) { Text("批准") } },
                    dismissButton = { TextButton(onClick = { p.reject() }) { Text("拒绝") } }
                )
            }


            /* 全局窗口管理 */
            globalStateManager.windowManager.windows.forEach { record ->
                key(record.id) {
                    if (record is CastRecord) {
                        ADBCastWindow(globalStateManager, record)
                    }
                }
            }
        }
    }
}
