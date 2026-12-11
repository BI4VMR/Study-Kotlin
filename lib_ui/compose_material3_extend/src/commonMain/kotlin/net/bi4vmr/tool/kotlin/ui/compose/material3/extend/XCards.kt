package net.bi4vmr.tool.kotlin.ui.compose.material3.extend

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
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
 * @param[verticalArrangement] 内容垂直对齐规则。默认居中。
 * @param[horizontalAlignment] 内容水平对齐规则。默认居中。
 * @param[contentPadding] 容器与内容之间的空白区域。默认无间隙。
 * @param[content] 卡片内容。布局容器为 [Column]。
 */
@Composable
fun XCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    style: XCardStyle = XCardDefaults.style(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Center,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable (ColumnScope.() -> Unit)
) {
    val backgroundColor = if (selected) style.selectedBackgroundColor else style.backgroundColor
    val borderWidth = if (selected) style.selectedBorderWidth else style.borderWidth
    val borderColor = if (selected) style.selectedBorderColor else style.borderColor

    val clickableModifier = onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier


    Column(
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        modifier = modifier
            .clip(style.shape)
            .background(backgroundColor)
            .border(width = borderWidth, color = borderColor, shape = style.shape)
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
