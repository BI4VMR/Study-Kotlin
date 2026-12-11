package net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 卡片。
 *
 * @param[modifier] Modifier。
 * @param[selected] 选中状态。默认为未选中。
 * @param[onClick] 点击事件回调。默认为空值，此时不响应点击事件。
 * @param[style] 样式。默认为 [XCardDefaults.style]。
 * @param[contentPadding] 容器与内容之间的空白区域。默认无间隙。
 * @param[content] 卡片内容。
 */
@Composable
fun XCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    style: XCardStyle = XCardDefaults.style(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable (ColumnScope.() -> Unit)
) {
    val clickableModifier = onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier

    Column(
        modifier = modifier
            .clip(style.shape)
            .background(
                if (selected) style.selectedBackgroundColor else style.backgroundColor
            )
            .border(
                width = if (selected) style.selectedBorderWidth else style.borderWidth,
                color = if (selected) style.selectedBorderColor else style.borderColor,
                shape = style.shape
            )
            .then(clickableModifier)
            .padding(contentPadding),
        content = content
    )
}


/**
 * 卡片默认样式。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object XCardDefaults {

    /**
     * 获取默认样式。
     *
     * @param[shape] 形状。
     * @param[backgroundColor] 背景颜色。
     * @param[selectedBackgroundColor] 背景颜色（选中状态）。
     * @param[borderColor] 描边颜色。
     * @param[selectedBorderColor] 描边颜色（选中状态）。
     * @param[borderWidth] 描边宽度。
     * @param[selectedBorderWidth] 描边宽度（选中状态）。
     * @return 卡片样式。
     */
    @Composable
    fun style(
        shape: Shape = MaterialTheme.shapes.medium,
        backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
        selectedBackgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
        borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
        selectedBorderColor: Color = MaterialTheme.colorScheme.primary,
        borderWidth: Dp = Dp(2F),
        selectedBorderWidth: Dp = Dp(2F)
    ): XCardStyle =
        XCardStyle(
            shape = shape,
            backgroundColor = backgroundColor,
            selectedBackgroundColor = selectedBackgroundColor,
            borderColor = borderColor,
            selectedBorderColor = selectedBorderColor,
            borderWidth = borderWidth,
            selectedBorderWidth = selectedBorderWidth
        )
}


/**
 * 卡片样式。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Immutable
data class XCardStyle(

    /**
     * 形状。
     *
     * 影响卡片裁切和描边。
     */
    val shape: Shape,

    /**
     * 背景颜色。
     */
    val backgroundColor: Color,

    /**
     * 背景颜色（选中状态）。
     */
    val selectedBackgroundColor: Color,

    /**
     * 描边颜色。
     */
    val borderColor: Color,

    /**
     * 描边颜色（选中状态）。
     */
    val selectedBorderColor: Color,

    /**
     * 描边宽度。
     */
    val borderWidth: Dp,

    /**
     * 描边宽度（选中状态）。
     */
    val selectedBorderWidth: Dp
)
