@file:OptIn(kotlinx.coroutines.FlowPreview::class)

package net.bi4vmr.androidtoolkit.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.nucleusframework.composenativetray.tray.api.Tray
import kotlinx.coroutines.flow.debounce
import net.bi4vmr.androidtoolkit.base.constants.ConfigDefaults
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.App
import net.bi4vmr.androidtoolkit.ui.Res
import net.bi4vmr.androidtoolkit.ui.app_name
import net.bi4vmr.androidtoolkit.ui.common_ic_app
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.awt.Dimension
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/**
 * 应用程序入口。
 *
 * 调试命令：
 *
 * `./gradlew :androidtoolkit:app:run --console=plain`
 */
fun main() = application {
    /* 读取上次保存的窗口尺寸、位置等信息 */
    val savedSize = LogicManager.getSavedWindowSizeSync()
    val initSize = DpSize(savedSize.first.dp, savedSize.second.dp)

    val savedPosition = LogicManager.getSavedWindowPositionSync()
    val initPosition =
        // 用户未自行拖动窗口时，默认在屏幕中央显示。
        if (savedPosition.first < 0 || savedPosition.second < 0)
            WindowPosition(Alignment.Center)
        else
            WindowPosition.Absolute(savedPosition.first.dp, savedPosition.second.dp)

    val savedMaximized = LogicManager.getSavedWindowMaximizedSync()

    val mainWindowState = rememberWindowState(
        size = initSize,
        position = initPosition,
        placement = if (savedMaximized) WindowPlacement.Maximized else WindowPlacement.Floating
    )
    var mainWindowVisible by remember { mutableStateOf(true) }


    Window(
        title = stringResource(Res.string.app_name),
        icon = painterResource(Res.drawable.common_ic_app),
        state = mainWindowState,
        // 可见性，不可见时窗口和任务栏图标均隐藏，可通过系统托盘图标恢复显示。
        visible = mainWindowVisible,
        // 关闭回调
        onCloseRequest = {
            saveWindowState(
                size = mainWindowState.size,
                position = mainWindowState.position,
                placement = mainWindowState.placement,
                sync = true
            )

            exitApplication()
        }
    ) {
        val density = LocalDensity.current.density

        // 限制拖拽时窗口的最小尺寸
        LaunchedEffect(Unit) {
            // Java AWT 的 `minimumSize` 单位是像素，需要将 DP 转换为像素。
            val width: Int = (ConfigDefaults.INTERNAL_WINDOW_WIDTH * density).toInt()
            val height: Int = (ConfigDefaults.INTERNAL_WINDOW_HEIGHT * density).toInt()
            window.minimumSize = Dimension(width, height)
        }

        // 监听窗口尺寸等属性变化并持久化
        LaunchedEffect(mainWindowState) {
            snapshotFlow {
                Triple(
                    mainWindowState.size,
                    mainWindowState.position,
                    mainWindowState.placement,
                )
            }
                // 0.5 秒内没有新数据再发给下游，防止拖拽过程中高频调用持久化接口。
                .debounce(500.milliseconds)
                .collect { triple ->
                    saveWindowState(
                        size = triple.first,
                        position = triple.second,
                        placement = triple.third
                    )
                }
        }


        App()
    }


    Tray(
        icon = painterResource(Res.drawable.common_ic_app),
        tooltip = stringResource(Res.string.app_name),
        primaryAction = { mainWindowVisible = !mainWindowVisible }
    )
}


// 持久化窗口状态
private fun saveWindowState(size: DpSize, position: WindowPosition, placement: WindowPlacement, sync: Boolean = false) {
    val maximized = (placement == WindowPlacement.Maximized)
    LogicManager.saveWindowMaximized(maximized, sync)

    // 仅存储悬浮状态下的窗口尺寸和位置
    if (placement != WindowPlacement.Floating) return

    if (size.width.isSpecified && size.height.isSpecified) {
        LogicManager.saveWindowSize(
            size.width.value.roundToInt(),
            size.height.value.roundToInt(),
            sync
        )
    }

    if (position.x.isSpecified && position.y.isSpecified) {
        LogicManager.saveWindowPosition(
            position.x.value.roundToInt(),
            position.y.value.roundToInt(),
            sync
        )
    }
}
