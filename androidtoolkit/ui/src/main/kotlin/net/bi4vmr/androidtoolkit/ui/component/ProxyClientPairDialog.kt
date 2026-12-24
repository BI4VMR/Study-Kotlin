package net.bi4vmr.androidtoolkit.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.PairRequest

/**
 * 嵌入式窗口：代理客户端配对请求。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Composable
fun ProxyClientPairDialog(request: PairRequest) {
    AlertDialog(
        onDismissRequest = { request.reject() },
        title = { Text("配对申请") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("设备名称：${request.getClientName()}", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "客户端证书指纹：${request.getClientFingerprint()}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("配对码：${request.getSASCode()}", style = MaterialTheme.typography.headlineMedium)
                Text("请核对客户端显示的配对码，仅在两端完全一致时批准；不一致说明通信可能被劫持。")
            }
        },
        confirmButton = { TextButton(onClick = { request.approve() }) { Text("批准") } },
        dismissButton = { TextButton(onClick = { request.reject() }) { Text("拒绝") } }
    )
}
