@file:OptIn(kotlinx.coroutines.FlowPreview::class)

package net.bi4vmr.androidtoolkit.app

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import dev.nucleusframework.composenativetray.tray.api.Tray
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.runBlocking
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
        visible = mainWindowVisible,
        onCloseRequest = {
            // 退出前同步保存一次，避免防抖期间退出时丢失最后的尺寸。
            runBlocking {
                val size = mainWindowState.size
                LogicManager.saveWindowSizeNow(
                    size.width.value.roundToInt(),
                    size.height.value.roundToInt()
                )
            }
            exitApplication()
        }
    ) {
        val f = LocalDensity.current.density
        println("fontScale -> $f")
        // 限制拖拽时窗口最小尺寸
        LaunchedEffect(Unit) {
            window.minimumSize =
                Dimension((MIN_WINDOW_WIDTH * f).toInt(), (MIN_WINDOW_HEIGHT * f).toInt())
                    .also { println("Dimension -> $it") }
        }

        // 监听窗口尺寸变化并持久化；防抖，避免拖拽过程中频繁写入配置文件。
        LaunchedEffect(mainWindowState) {
            snapshotFlow { mainWindowState.size }
                // 500ms 内没有新的尺寸才发出最终值
                .debounce(500.milliseconds)
                .collect { size ->
                    LogicManager.setWindowSize(
                        size.width.value.roundToInt(),
                        size.height.value.roundToInt()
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
