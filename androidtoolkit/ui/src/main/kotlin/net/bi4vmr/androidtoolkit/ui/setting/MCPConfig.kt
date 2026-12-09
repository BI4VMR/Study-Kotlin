package net.bi4vmr.androidtoolkit.ui.setting

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager

/**
 * MCP 服务端配置。
 */
@Composable
fun MCPConfig() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current

    SettingSection("MCP 服务") {
        SettingColumn(label = "服务控制") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("当前状态")
                // Text("$serverState")
                OutlinedButton(
                    // enabled = (serverState == ServerState.INIT),
                    onClick = {
                        // TODO
                    }) {
                    Text("启动")
                }
                OutlinedButton(
                    // enabled = (serverState == ServerState.RUNNING),
                    onClick = {
                        // TODO
                    }) {
                    Text("停止")
                }

                Checkbox(
                    checked = true,
                    onCheckedChange = { new ->
                        globalStateManager.logicManager.saveProxyStartOnInit(new)
                    })
                Text("自动启动")
            }

            // serverError?.let { Text("转发器启动失败：${it.message}", color = Color.Red) }
        }
    }
}
