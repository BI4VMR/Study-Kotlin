package net.bi4vmr.androidtoolkit.ui.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import net.bi4vmr.androidtoolkit.res.Res
import net.bi4vmr.androidtoolkit.res.app_name
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.res.common_ic_app
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 页面：关于。
 */
@Composable
fun AboutPage() {
    val uriHandler = LocalUriHandler.current

    Column(
        verticalArrangement = Arrangement.spacedBy(
            Dimens.Layout.Space,
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(Res.drawable.common_ic_app),
            contentDescription = null,
            modifier = Modifier.size(128.dp)
        )
        Text(
            text = stringResource(Res.string.app_name),
            fontSize = Dimens.Text.Normal,
            fontWeight = FontWeight.Bold
        )
        Text("版本号：-")

        Spacer(Modifier.height(Dimens.Layout.Space))

        Text(
            text = "点击访问【源码仓库】",
            fontSize = Dimens.Text.Normal,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://github.com/bi4vmr/androidtoolkit")
            }
        )

        Spacer(Modifier.height(Dimens.Layout.Space))

        // TODO Not implemented yet
        OutlinedButton(onClick = { }) {
            Text("导出日志", fontSize = Dimens.Text.Button)
        }
    }
}
