package net.bi4vmr.androidtoolkit.ui.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.task.FileTransferTask
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.core.task.isFinished
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton

/**
 * 弹窗：文件传输任务。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@Composable
fun FileTransferTaskDialog(
    task: FileTransferTask,
    onDismiss: () -> Unit
) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(shape = RoundedCornerShape(Dimens.Layout.DialogCorner)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                modifier = Modifier.width(420.dp).padding(Dimens.Layout.DialogPadding)
            ) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = task.detail,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                TaskProgress(task)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.Space, Alignment.End),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!state.isFinished()) {
                        XOutlineButton(onClick = task::cancel) {
                            Text("取消任务")
                        }
                    }

                    XOutlineButton(onClick = onDismiss) {
                        Text("关闭")
                    }
                }
            }
        }
    }
}
