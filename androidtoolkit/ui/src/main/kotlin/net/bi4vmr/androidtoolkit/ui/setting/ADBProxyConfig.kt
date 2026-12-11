package net.bi4vmr.androidtoolkit.ui.setting

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.base.constants.ConfigDefaults
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.tool.kotlin.ui.compose.material3.nopadding.XOutlinedTextField
import net.bi4vmr.tool.kotlin.external.adb.proxy.common.model.PairedPeer
import net.bi4vmr.tool.kotlin.external.adb.proxy.server.enums.ServerState
import java.text.SimpleDateFormat
import java.util.*

/**
 * ADB 转发器配置。
 */
@Composable
fun ADBProxyConfig() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current

    val serverState: ServerState by globalStateManager.logicManager
        .adbProxyServer.stateFlow.collectAsStateWithLifecycle(ServerState.INIT)
    val proxyStartOnInit: Boolean by globalStateManager.logicManager
        .proxyStartOnInitFlow.collectAsStateWithLifecycle(false)
    val proxyInterface: String by globalStateManager.logicManager
        .proxyInterfaceFlow.collectAsStateWithLifecycle("")
    val proxyPort: Int by globalStateManager.logicManager
        .proxyPortFlow.collectAsStateWithLifecycle(0)

    val proxyTLS: Boolean by globalStateManager.logicManager.proxyTLSFlow
        .collectAsStateWithLifecycle(true)
    val serverError: Exception? by globalStateManager.logicManager
        .adbProxyServer.errorFlow.collectAsStateWithLifecycle(null)
    val pairedClients: List<PairedPeer> by globalStateManager.logicManager
        .pairedClientsFlow.collectAsStateWithLifecycle(emptyList())

    var interfaceText: String by remember(proxyInterface) { mutableStateOf(proxyInterface) }
    var portText: String by remember(proxyPort) { mutableStateOf(proxyPort.toString()) }
    var portInvalid: Boolean by remember { mutableStateOf(false) }
    var errorInfo: String by remember { mutableStateOf("") }
    var pendingRevoke: PairedPeer? by remember { mutableStateOf(null) }
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    SettingSection("ADB 转发器") {
        SettingColumn(label = "服务控制") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("当前状态")
                Text("$serverState")
                OutlinedButton(
                    enabled = (serverState == ServerState.INIT),
                    onClick = {
                        globalStateManager.logicManager.startProxyServer()
                    }) {
                    Text("启动")
                }
                OutlinedButton(
                    enabled = (serverState == ServerState.RUNNING),
                    onClick = {
                        globalStateManager.logicManager.stopProxyServer()
                    }) {
                    Text("停止")
                }

                Checkbox(
                    checked = proxyStartOnInit,
                    onCheckedChange = { new ->
                        globalStateManager.logicManager.saveProxyStartOnInit(new)
                    })
                Text("自动启动")
            }

            serverError?.let { Text("转发器启动失败：${it.message}", color = Color.Red) }
        }

        SettingColumn(label = "网络配置") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("监听地址")
                XOutlinedTextField(
                    value = interfaceText,
                    onValueChange = { new ->
                        interfaceText = new
                    },
                    singleLine = true
                )

                Text("监听端口")
                XOutlinedTextField(
                    value = portText,
                    onValueChange = { new ->
                        portInvalid = false
                        portText = new
                    },
                    singleLine = true,
                    isError = portInvalid
                )
            }
        }

        SettingColumn(label = "安全机制") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = proxyTLS,
                    onCheckedChange = { new ->
                        globalStateManager.logicManager.saveProxyTLS(new)
                    })
                Text("启用 TLS 加密")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = proxyTLS,
                    onCheckedChange = { new ->
                        globalStateManager.logicManager.saveProxyTLS(new)
                    })
                Text("启用认证")
            }

            if (!proxyTLS) {
                Text("加密已关闭：通信为明文，且任何人都可以操作本机设备。", color = Color.Red)
            }

            Text("已配对的客户端")
            if (pairedClients.isEmpty()) {
                Text("无")
            }

            Column {
                pairedClients.forEach { client ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1F)) {
                            Text("${client.name} ->", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "指纹：${client.fingerprint}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "配对时间：${timeFormat.format(Date(client.pairedTimestamp))}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = { pendingRevoke = client }) {
                            Icon(Icons.Delete, null)
                            Spacer(Modifier.width(Dimens.Layout.Space))
                            Text("删除")
                        }
                    }
                }
            }


            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 消息
                Text(
                    errorInfo,
                    color = Color.Red,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1F)
                )

                Button(onClick = {
                    /* 如果输入框为空，将其设为默认值。 */
                    if (interfaceText.isBlank()) {
                        interfaceText = ConfigDefaults.PROXY_INTERFACE
                    }
                    if (portText.isBlank()) {
                        portText = ConfigDefaults.PROXY_PORT.toString()
                    }

                    /* 检查端口号是否符合规则 */
                    val portInput = portText
                    val isNum = portInput.all { it.isDigit() }
                    if (!isNum) {
                        portInvalid = true

                        errorInfo = "端口号必须为数字"
                        return@Button
                    }

                    val portNumber = portInput.toInt()
                    if (portNumber !in 1..65535) {
                        portInvalid = true
                        errorInfo = "端口号必须在 0~65535 范围内"
                        return@Button
                    }

                    val interfaceInput = interfaceText
                    globalStateManager.logicManager.saveProxyInterface(interfaceInput)
                    globalStateManager.logicManager.saveProxyPort(portNumber)
                }) {
                    Icon(Icons.Save, null)
                    Spacer(Modifier.width(Dimens.Layout.Space))
                    Text("保存")
                }
            }

            pendingRevoke?.let { client ->
                AlertDialog(
                    onDismissRequest = { pendingRevoke = null },
                    title = { Text("删除配对记录") },
                    text = { Text("确定删除客户端「${client.name}」的配对记录吗？删除后该客户端需要重新配对才能访问转发器。") },
                    confirmButton = {
                        TextButton(onClick = {
                            globalStateManager.logicManager.revokePairedClient(client.fingerprint)
                            pendingRevoke = null
                        }) {
                            Text("删除", color = Color.Red)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingRevoke = null }) {
                            Text("取消")
                        }
                    }
                )
            }
        }
    }
}
