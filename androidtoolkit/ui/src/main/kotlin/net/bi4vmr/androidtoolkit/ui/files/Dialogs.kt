package net.bi4vmr.androidtoolkit.ui.files

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import net.bi4vmr.androidtoolkit.res.Dimens
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XSolidButton

/**
 * 嵌入式窗口：文件下载确认。
 */
@Composable
fun FilePullDialog(
    node: FileNode,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(Dimens.Layout.DialogCorner)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                modifier = Modifier.padding(Dimens.Layout.DialogPadding)
            ) {
                val title = if (node.getType() == FileNodeType.DIRECTORY) "下载目录" else "下载文件"
                Text(title)

                Text("是否下载 ${node.path} 到本地？")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.Space, Alignment.End),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    XSolidButton(
                        onClick = onConfirm
                    ) { Text(text = "下载") }

                    XOutlineButton(
                        onClick = { onDismiss() }
                    ) { Text(text = "取消") }
                }
            }
        }
    }
}


/**
 * 嵌入式窗口：符号链接操作选择。
 */
@Composable
fun LinkResolveDialog(
    node: FileNode,
    viewModel: FilesPageViewModel,
    onDismiss: () -> Unit
) {
    var loading: Boolean by remember { mutableStateOf(false) }
    var targetNode: FileNode? by remember { mutableStateOf(null) }
    var errorInfo: String by remember { mutableStateOf("") }

    // 窗口开启时自动查询符号链接目标
    LaunchedEffect(Unit) {
        loading = true
        runCatching {
            viewModel.resolveSymbolLink(node)
        }
            .onSuccess { target ->
                // 检查目标类型是否受支持
                if (target.getType() == FileNodeType.DIRECTORY || target.getType() == FileNodeType.FILE) {
                    targetNode = target
                } else {
                    errorInfo = "链接目标不是目录或文件。"
                }
                loading = false
            }
            .onFailure {
                errorInfo = it.message ?: "未知错误"
                loading = false
            }
    }

    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(Dimens.Layout.DialogCorner)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                modifier = Modifier.padding(Dimens.Layout.DialogPadding)
            ) {
                Text("符号链接")

                if (loading) {
                    Text("正在解析符号链接目标...")
                } else {
                    if (errorInfo.isBlank()) {
                        Text("类型：${targetNode?.getType()}\n路径：${targetNode?.path}")
                    } else {
                        Text("解析失败：\n$errorInfo")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.Space, Alignment.End),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val localTargetNode = targetNode
                    if (localTargetNode != null) {
                        val folder = localTargetNode.getType() == FileNodeType.DIRECTORY
                        val text = if (folder) "进入目录" else "下载文件"
                        XSolidButton(
                            onClick = {
                                if (folder) {
                                    viewModel.goToPath(localTargetNode.path)
                                } else {
                                    viewModel.pullNode(localTargetNode)
                                }
                                onDismiss()
                            }
                        ) { Text(text) }
                    }

                    XOutlineButton(
                        onClick = { onDismiss() }
                    ) { Text(text = "取消") }
                }
            }
        }
    }
}
