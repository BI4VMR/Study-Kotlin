package net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/**
 * 输入框（描边）。
 *
 * 使用 [BasicTextField] 与 Material3 的装饰器组装而成的输入框，可以自定义内容与边缘的间距、取消原生
 * Material 控件强制设置的 56dp 最小高度与 16dp 内边距，解决输入框间距过大的问题。
 *
 * @param value 当前文本。
 * @param onValueChange 文本变化回调。
 * @param modifier 外部修改器。
 * @param enabled 是否启用；禁用时不响应输入，并使用 Material3 的禁用配色。
 * @param readOnly 是否只读；只读时仍可获得焦点，但无法修改文本。
 * @param singleLine 是否单行显示。
 * @param isError 是否处于错误状态，错误时使用 Material3 的错误配色。
 * @param textStyle 文本样式。
 * @param keyboardOptions 键盘配置。
 * @param keyboardActions 键盘动作回调。
 * @param visualTransformation 文本视觉转换，例如密码遮罩。
 * @param label 标签，显示在边框上方。
 * @param placeholder 占位提示，文本为空时显示。
 * @param leadingIcon 前置图标。
 * @param trailingIcon 后置图标。
 * @param contentPadding 容器与内容之间的留白。
 * @param colors Material3 的输入框配色。
 * @param shape 边框形状。
 * @param interactionSource 交互源，可用于观察焦点等状态。
 */
@Composable
fun XOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    isError: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    shape: Shape = RoundedCornerShape(6.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    // 复用 Material3 的配色，保持与系统输入框一致（含禁用、错误状态）。
    val focused by interactionSource.collectIsFocusedAsState()
    val textColor = when {
        !enabled -> colors.disabledTextColor
        isError -> colors.errorTextColor
        focused -> colors.focusedTextColor
        else -> colors.unfocusedTextColor
    }
    val cursorColor = if (isError) colors.errorCursorColor else colors.cursorColor

    CompositionLocalProvider(LocalTextSelectionColors provides colors.textSelectionColors) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle.merge(TextStyle(color = textColor)),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(cursorColor),
            decorationBox = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = singleLine,
                    visualTransformation = visualTransformation,
                    interactionSource = interactionSource,
                    isError = isError,
                    label = label,
                    placeholder = placeholder,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    colors = colors,
                    contentPadding = contentPadding,
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = shape
                        )
                    }
                )
            }
        )
    }
}
