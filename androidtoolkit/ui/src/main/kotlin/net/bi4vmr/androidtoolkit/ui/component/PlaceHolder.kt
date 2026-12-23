package net.bi4vmr.androidtoolkit.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import net.bi4vmr.androidtoolkit.res.Dimens
import net.bi4vmr.androidtoolkit.res.icon.Icons

/**
 * 组件：状态面板。
 */
@Composable
fun StatePanel(
    type: StatePanelType,
    info: String,
    detail: String? = null,
    modifier: Modifier = Modifier,
    extras: @Composable BoxScope.() -> Unit = {}
) {
    val icon = when (type) {
        StatePanelType.Info -> Icons.Info
        StatePanelType.Warning -> Icons.Warning
        StatePanelType.Error -> Icons.Error
    }
    val color = when (type) {
        StatePanelType.Info -> MaterialTheme.colorScheme.onSurfaceVariant
        StatePanelType.Warning -> Color.Yellow
        StatePanelType.Error -> MaterialTheme.colorScheme.onError
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space, Alignment.CenterVertically),
        modifier = modifier.fillMaxSize().padding(Dimens.Layout.Padding)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(Dimens.Icon.Large)
        )

        Text(
            text = info,
            color = color,
            style = MaterialTheme.typography.titleMedium
        )

        if (detail != null) {
            Text(text = detail)
        }

        Box(content = extras)
    }
}


/**
 * 状态面板类型。
 */
enum class StatePanelType {
    Info, Warning, Error;
}
