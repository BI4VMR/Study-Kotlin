package net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * 按钮（描边）。
 *
 * 使用基础控件组装而成的按钮，内容可以和边缘完全贴合或自定义间距，解决原生 Material 控件强制设置最小尺寸的问题。
 *
 * @param onClick 点击回调。
 * @param modifier 外部修改器。
 * @param enabled 是否启用；禁用时不响应输入，并使用 Material3 的禁用配色。
 * @param contentPadding 容器与内容之间的留白。
 * @param content 按钮内容，处于 [RowScope] 中。
 */
@Composable
fun XOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    // 复用 Material3 的默认配色与描边，保持与系统按钮一致（含禁用状态）。
    val colors = ButtonDefaults.outlinedButtonColors()
    val containerColor = if (enabled) colors.containerColor else colors.disabledContainerColor
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor
    val border = ButtonDefaults.outlinedButtonBorder(enabled)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(border, shape)
            .border(width = 2.dp, color = colors.contentColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalTextStyle provides MaterialTheme.typography.bodyMedium
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}
