package net.bi4vmr.study.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import javax.swing.GroupLayout

/**
 * 示例：Window。
 */
@Composable
fun WindowDemos(
    onClose: () -> Unit
) {
    var windowStateShowState: Boolean by remember { mutableStateOf(false) }

    Window(
        onCloseRequest = onClose,
        title = "示例：Window"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { windowStateShowState = true }
            ) { Text("Window 状态") }
        }
    }


    if (windowStateShowState) {
        WindowState { windowStateShowState = false }
    }
}


/**
 * Window 状态。
 */
@Composable
fun WindowState(
    onClose: () -> Unit
) {
    val state: WindowState = rememberWindowState(
        size = DpSize(Dp.Unspecified,Dp.Unspecified),
        position = WindowPosition.Absolute(0.dp,0.dp))

    var visible: Boolean by remember { mutableStateOf(true) }
    var alwaysOnTop: Boolean by remember { mutableStateOf(false) }
    var focusable: Boolean by remember { mutableStateOf(false) }
    var u: Boolean by remember { mutableStateOf(false) }
    var tr: Boolean by remember { mutableStateOf(false) }


    /*
     * AWT 的 Frame.setUndecorated() 只允许在窗口尚未显示（isDisplayable == false）时调用，
     * 窗口一旦显示，Compose 再次更新 undecorated 就会抛出 IllegalComponentStateException。
     *
     * 因此不能把 undecorated 直接绑定到可变状态，需要在值变化时销毁并重建窗口：
     * key(u) 会让旧的 Window 离开组合（被 dispose），再按新的 undecorated 值创建新窗口。
     * 复用同一个 WindowState 可以保留窗口的尺寸、位置等属性。
     */
    key(u, tr) {
        Window(
            title = "Window 状态",
            state = state,
            visible = visible,
            transparent = tr,
            undecorated = u,
            alwaysOnTop = alwaysOnTop,
            onCloseRequest = onClose
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LaunchedEffect(state.placement) {
                    println("Window placement changed: ${state.placement}")
                }
                LaunchedEffect(state.isMinimized) {
                    println("Window isMinimized changed: ${state.isMinimized}")
                }
                Text("尺寸：${state.size.width} x ${state.size.height}")
                Text("位置：${state.position.x} x ${state.position.y}")
                Text("状态：${state.placement}")
                Text("min：${state.isMinimized}")
                Switch(
                    checked = visible,
                    onCheckedChange = { visible = it }
                )
                Switch(
                    checked = alwaysOnTop,
                    onCheckedChange = { alwaysOnTop = it }
                )
                Switch(
                    checked = focusable,
                    onCheckedChange = { focusable = it }
                )
                Switch(
                    checked = u,
                    onCheckedChange = { u = it }
                )

                Switch(
                    checked = tr,
                    onCheckedChange = { tr = it }
                )
            }
        }
    }
}
