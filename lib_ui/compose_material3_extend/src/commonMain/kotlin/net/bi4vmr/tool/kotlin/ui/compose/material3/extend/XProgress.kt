package net.bi4vmr.tool.kotlin.ui.compose.material3.extend

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 线性进度条（无具体进度）。
 *
 * 原版无具体进度的进度条不支持暂停动画，本类扩展了暂停动画的样式，此时透明度低于原版进度条。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Composable
fun XLinearProgressIndicator(
    running: Boolean,
    modifier: Modifier = Modifier,
    color: Color = ProgressIndicatorDefaults.linearColor,
    trackColor: Color = ProgressIndicatorDefaults.linearTrackColor,
    notRunningAlpha: Float = 0.1F
) {
    if (running) {
        LinearProgressIndicator(
            color = color,
            trackColor = trackColor,
            modifier = modifier
        )
    } else {
        Canvas(
            modifier = modifier
                // 跟随 LinearProgressIndicatorTokens.Height 的默认值
                .height(4.dp)
        ) {
            val barHeight = size.height
            val radius = CornerRadius(barHeight / 2F, barHeight / 2F)

            drawRoundRect(
                color = trackColor,
                alpha = notRunningAlpha,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius
            )
        }
    }
}
