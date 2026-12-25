package net.bi4vmr.androidtoolkit.ui.files

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.runBlocking
import net.bi4vmr.androidtoolkit.res.Dimens
import net.bi4vmr.androidtoolkit.res.icon.Icons
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import java.awt.datatransfer.StringSelection

/**
 * 文件上下文菜单。
 *
 * 文件列表表项的上下文菜单，右键点击文件表项显示。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NodeContextMenu(
    node: FileNode,
    menuPopState: Boolean,
    onDismissRequest: () -> Unit,
    onRename: () -> Unit = {},
    onDelete: () -> Unit = {},
    onNewFolder: () -> Unit = {}
) {
    val uiScope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    DropdownMenu(
        expanded = menuPopState,
        onDismissRequest = onDismissRequest
    ) {
        val itemModifier = Modifier.height(36.dp)

        @Composable
        fun MenuIcon(image: ImageVector) {
            Icon(
                imageVector = image,
                contentDescription = null,
                modifier = Modifier.size(Dimens.Icon.Normal)
            )
        }

        DropdownMenuItem(
            text = { Text("复制名称") },
            leadingIcon = { MenuIcon(Icons.Copy) },
            modifier = itemModifier,
            onClick = {
                runBlocking {
                    clipboard.setClipEntry(
                        ClipEntry(
                            StringSelection(node.name)
                        )
                    )
                }

                onDismissRequest()
            }
        )

        DropdownMenuItem(
            text = { Text("复制路径") },
            leadingIcon = { MenuIcon(Icons.Copy) },
            modifier = itemModifier,
            onClick = {
                runBlocking {
                    clipboard.setClipEntry(
                        ClipEntry(
                            StringSelection(node.path)
                        )
                    )
                }

                onDismissRequest()
            }
        )

        HorizontalDivider()

        DropdownMenuItem(
            text = { Text("重命名") },
            leadingIcon = { MenuIcon(Icons.Edit) },
            modifier = itemModifier,
            onClick = {
                onRename()
                onDismissRequest()
            }
        )

        DropdownMenuItem(
            text = { Text("删除") },
            leadingIcon = { MenuIcon(Icons.Delete) },
            modifier = itemModifier,
            onClick = {
                onDismissRequest()
            }
        )

        HorizontalDivider()

        DropdownMenuItem(
            text = { Text("新建目录") },
            leadingIcon = { MenuIcon(Icons.NewFolder) },
            modifier = itemModifier,
            onClick = {
                onDismissRequest()
            }
        )

        DropdownMenuItem(
            text = { Text("保存") },
            leadingIcon = { MenuIcon(Icons.Save) },
            modifier = itemModifier,
            onClick = {
                onDismissRequest()
            }
        )

        DropdownMenuItem(
            text = { Text("另存为") },
            leadingIcon = { MenuIcon(Icons.SaveAs) },
            modifier = itemModifier,
            onClick = {
                onDismissRequest()
            }
        )

        DropdownMenuItem(
            text = { Text("上传文件") },
            leadingIcon = { MenuIcon(Icons.Upload) },
            modifier = itemModifier,
            onClick = {
                onDismissRequest()
            }
        )

        DropdownMenuItem(
            text = { Text("上传目录") },
            leadingIcon = { MenuIcon(Icons.Upload) },
            modifier = itemModifier,
            onClick = {
                onDismissRequest()
            }
        )
    }
}
