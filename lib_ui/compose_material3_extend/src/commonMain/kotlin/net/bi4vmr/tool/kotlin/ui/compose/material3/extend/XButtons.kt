package net.bi4vmr.tool.kotlin.ui.compose.material3.extend

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 按钮（基本）。
 *
 * 由基础控件组装而成的按钮，内容可以和边缘完全贴合或自定义间距，解决原生 Material 控件强制设置最小尺寸的问题。
 *
 * 本控件需要自定义样式，无特殊需求时推荐使用其他具有默认样式的组件。
 *
 * @param[style] 样式。
 * @param[onClick] 点击事件回调。
 * @param[modifier] Modifier。
 * @param[enabled] 是否启用。默认为启用，响应交互事件；若设为禁用，则不响应交互事件，并使用禁用配色。
 * @param[horizontalArrangement] 内容水平对齐规则。默认居中。
 * @param[verticalAlignment] 内容垂直对齐规则。默认居中。
 * @param[contentPadding] 容器与内容之间的空白区域。默认水平间隙为 `8 dp`；垂直间隙为 `4 dp`。
 * @param[content] 按钮内容。布局容器为 [Row]。
 */
@Composable
fun XBasicButton(
    style: XButtonStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    // 鼠标悬停状态
    val isHovered: Boolean by interactionSource.collectIsHoveredAsState()

    val backgroundColor: Color = if (enabled) style.backgroundColor else style.disableBackgroundColor
    val borderColor: Color =
        if (enabled) {
            if (isHovered) style.hoverBorderColor else style.borderColor
        } else {
            style.disableBorderColor
        }
    val contentColor: Color = if (enabled) style.contentColor else style.disableContentColor


    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = verticalAlignment,
            modifier = modifier
                .clip(style.shape)
                .background(backgroundColor)
                .border(width = style.borderWidth, color = borderColor, shape = style.shape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    onClick = onClick
                )
                .padding(contentPadding),
            content = content
        )
    }
}


/**
 * 按钮（文本）。
 *
 * 仅显示内容，无描边与背景。
 *
 * @param[onClick] 点击事件回调。
 * @param[modifier] Modifier。
 * @param[enabled] 是否启用。默认为启用，响应交互事件；若设为禁用，则不响应交互事件，并使用禁用配色。
 * @param[horizontalArrangement] 内容水平对齐规则。默认居中。
 * @param[verticalAlignment] 内容垂直对齐规则。默认居中。
 * @param[contentPadding] 容器与内容之间的空白区域。默认水平间隙为 `8 dp`；垂直间隙为 `4 dp`。
 * @param[style] 样式。默认为 [XButtonDefaults.text]。
 * @param[content] 按钮内容。布局容器为 [Row]。
 **/
@Composable
fun XTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    style: XButtonStyle = XButtonDefaults.text(),
    content: @Composable RowScope.() -> Unit
) {
    XBasicButton(
        style = style,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
        content = content
    )
}


/**
 * 按钮（描边）。
 *
 * 显示内容与描边，无背景。
 *
 * @param[onClick] 点击事件回调。
 * @param[modifier] Modifier。
 * @param[enabled] 是否启用。默认为启用，响应交互事件；若设为禁用，则不响应交互事件，并使用禁用配色。
 * @param[horizontalArrangement] 内容水平对齐规则。默认居中。
 * @param[verticalAlignment] 内容垂直对齐规则。默认居中。
 * @param[contentPadding] 容器与内容之间的空白区域。默认水平间隙为 `8 dp`；垂直间隙为 `4 dp`。
 * @param[style] 样式。默认为 [XButtonDefaults.outline]。
 * @param[content] 按钮内容。布局容器为 [Row]。
 */
@Composable
fun XOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    style: XButtonStyle = XButtonDefaults.outline(),
    content: @Composable RowScope.() -> Unit
) {
    XBasicButton(
        style = style,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
        content = content
    )
}


/**
 * 按钮（实心）。
 *
 * 显示内容与背景，无描边。
 *
 * @param[onClick] 点击事件回调。
 * @param[modifier] Modifier。
 * @param[enabled] 是否启用。默认为启用，响应交互事件；若设为禁用，则不响应交互事件，并使用禁用配色。
 * @param[horizontalArrangement] 内容水平对齐规则。默认居中。
 * @param[verticalAlignment] 内容垂直对齐规则。默认居中。
 * @param[contentPadding] 容器与内容之间的空白区域。默认水平间隙为 `8 dp`；垂直间隙为 `4 dp`。
 * @param[style] 样式。默认为 [XButtonDefaults.solid]。
 * @param[content] 按钮内容。布局容器为 [Row]。
 */
@Composable
fun XSolidButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    style: XButtonStyle = XButtonDefaults.solid(),
    content: @Composable RowScope.() -> Unit
) {
    XBasicButton(
        style = style,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
        content = content
    )
}


/**
 * 按钮默认样式。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
object XButtonDefaults {

    /**
     * 获取默认样式（文本按钮）。
     *
     * @param[shape] 形状。
     * @param[backgroundColor] 背景颜色。
     * @param[borderColor] 描边颜色。
     * @param[borderWidth] 描边宽度。
     * @return 卡片样式。
     */
    @Composable
    fun text(
        shape: Shape = MaterialTheme.shapes.medium,
        backgroundColor: Color = Color.Transparent,
        disableBackgroundColor: Color = Color.Transparent,
        borderColor: Color = Color.Transparent,
        disableBorderColor: Color = Color.Transparent,
        hoverBorderColor: Color = Color.Transparent,
        borderWidth: Dp = Dp(0F),
        contentColor: Color = MaterialTheme.colorScheme.onBackground,
        disableContentColor: Color = contentColor.copy(alpha = 0.4F)
    ): XButtonStyle =
        XButtonStyle(
            shape = shape,
            backgroundColor = backgroundColor,
            disableBackgroundColor = disableBackgroundColor,
            borderColor = borderColor,
            disableBorderColor = disableBorderColor,
            hoverBorderColor = hoverBorderColor,
            borderWidth = borderWidth,
            contentColor = contentColor,
            disableContentColor = disableContentColor
        )

    /**
     * 获取默认样式（描边按钮）。
     *
     * @param[shape] 形状。
     * @param[backgroundColor] 背景颜色。
     * @param[borderColor] 描边颜色。
     * @param[borderWidth] 描边宽度。
     * @return 卡片样式。
     */
    @Composable
    fun outline(
        shape: Shape = MaterialTheme.shapes.medium,
        backgroundColor: Color = Color.Transparent,
        disableBackgroundColor: Color = Color.Transparent,
        borderColor: Color = MaterialTheme.colorScheme.outline,
        disableBorderColor: Color = MaterialTheme.colorScheme.outlineVariant,
        hoverBorderColor: Color = MaterialTheme.colorScheme.primary,
        borderWidth: Dp = Dp(2F),
        contentColor: Color = MaterialTheme.colorScheme.onBackground,
        disableContentColor: Color = contentColor.copy(alpha = 0.4F)
    ): XButtonStyle =
        XButtonStyle(
            shape = shape,
            backgroundColor = backgroundColor,
            disableBackgroundColor = disableBackgroundColor,
            borderColor = borderColor,
            disableBorderColor = disableBorderColor,
            hoverBorderColor = hoverBorderColor,
            borderWidth = borderWidth,
            contentColor = contentColor,
            disableContentColor = disableContentColor
        )

    /**
     * 获取默认样式（实心按钮）。
     *
     * @param[shape] 形状。
     * @param[backgroundColor] 背景颜色。
     * @param[borderColor] 描边颜色。
     * @param[borderWidth] 描边宽度。
     * @return 卡片样式。
     */
    @Composable
    fun solid(
        shape: Shape = MaterialTheme.shapes.medium,
        backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
        disableBackgroundColor: Color = backgroundColor.copy(alpha = 0.4F),
        borderColor: Color = Color.Transparent,
        disableBorderColor: Color = Color.Transparent,
        hoverBorderColor: Color = Color.Transparent,
        borderWidth: Dp = Dp(0F),
        contentColor: Color = MaterialTheme.colorScheme.onBackground,
        disableContentColor: Color = contentColor.copy(alpha = 0.4F)
    ): XButtonStyle =
        XButtonStyle(
            shape = shape,
            backgroundColor = backgroundColor,
            disableBackgroundColor = disableBackgroundColor,
            borderColor = borderColor,
            disableBorderColor = disableBorderColor,
            hoverBorderColor = hoverBorderColor,
            borderWidth = borderWidth,
            contentColor = contentColor,
            disableContentColor = disableContentColor
        )
}


/**
 * 按钮样式。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Immutable
data class XButtonStyle(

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
     * 背景颜色（禁用状态）。
     */
    val disableBackgroundColor: Color,

    /**
     * 描边颜色。
     */
    val borderColor: Color,

    /**
     * 描边颜色（禁用状态）。
     */
    val disableBorderColor: Color,

    /**
     * 描边颜色（鼠标悬停状态）。
     */
    val hoverBorderColor: Color,

    /**
     * 描边宽度。
     */
    val borderWidth: Dp,

    /**
     * 内容颜色。
     *
     * 影响 Text、Icon 等子节点的颜色。
     */
    val contentColor: Color,

    /**
     * 内容颜色（禁用状态）。
     */
    val disableContentColor: Color
)
