package net.bi4vmr.androidtoolkit.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding.XOutlinedButton

/**
 * 按钮（描边）。
 *
 * 应用通用按钮样式，首端为图标，末端为文本， [loading] 状态下将会禁用交互且显示加载动画。
 *
 * @param onClick 点击回调。
 * @param modifier 外部修改器。
 * @param enabled 是否启用；禁用时不响应输入，并使用 Material3 的禁用配色。
 * @param contentPadding 容器与内容之间的留白。
 */
@Composable
fun APPOutlinedButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
) {
    XOutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !loading,
        contentPadding = contentPadding
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimens.Icon.Small)
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.Icon.Small)
            )
        }

        Spacer(Modifier.width(Dimens.Layout.SpaceSmall))

        Text(text = text)
    }
}

/**
 * 录制按钮状态。
 */
sealed interface RecordButtonState {

    /**
     * 空闲：可开始录制。
     */
    data object Idle : RecordButtonState

    /**
     * 录制中。
     *
     * @param[seconds] 已录制的时长（单位：秒）。
     */
    data class Recording(val seconds: Int = 0) : RecordButtonState

    /**
     * 正在保存文件。
     */
    data object Saving : RecordButtonState
}

/**
 * 录制按钮（描边）。
 *
 * 基于 [APPOutlinedButton] 封装，根据 [state] 切换显示内容：
 *
 * - [RecordButtonState.Idle]：显示 [text]，点击开始录制。
 * - [RecordButtonState.Recording]：显示已录制秒数，点击停止录制。
 * - [RecordButtonState.Saving]：显示加载动画与“正在保存”，禁用交互。
 *
 * @param state 当前状态。
 * @param onClick 点击回调，由调用者根据 [state] 决定开始或停止录制。
 */
@Composable
fun APPRecordButton(
    state: RecordButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "录屏",
    icon: ImageVector = Icons.ScreenRecord,
    enabled: Boolean = true
) {
    val label = when (state) {
        RecordButtonState.Idle -> text
        is RecordButtonState.Recording -> "停止 %02d:%02d".format(state.seconds / 60, state.seconds % 60)
        RecordButtonState.Saving -> "正在保存"
    }

    APPOutlinedButton(
        text = label,
        icon = if (state is RecordButtonState.Recording) Icons.ScreenRecordStop else icon,
        onClick = onClick,
        modifier = modifier,
        loading = (state == RecordButtonState.Saving),
        enabled = enabled
    )
}
