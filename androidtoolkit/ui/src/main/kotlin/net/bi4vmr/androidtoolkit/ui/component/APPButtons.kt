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
