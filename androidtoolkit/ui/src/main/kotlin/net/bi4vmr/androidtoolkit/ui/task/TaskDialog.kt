package net.bi4vmr.androidtoolkit.ui.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.task.FileTransferTask
import net.bi4vmr.androidtoolkit.core.task.ScreenRecordTask
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.core.task.isFinished
import net.bi4vmr.androidtoolkit.ui.common.Dimens

/**
 * 窗口：任务进度。
 *
 * 监听任务状态并展示进度，仅能通过按钮关闭。关闭窗口不会影响任务执行，可在任务页面再次打开。
 */
@Composable
fun TaskDialog(
    task: TaskInfo,
    onDismiss: () -> Unit
) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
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
                        TextButton(onClick = task::cancel) {
                            Text(if (task is ScreenRecordTask) "停止录制" else "取消任务")
                        }
                    }
                    Button(onClick = onDismiss) { Text(if (state.isFinished()) "关闭" else "后台运行") }
                }
            }
        }
    }
}

/**
 * 任务进度条与状态文本，在弹窗与任务列表中复用。
 */
@Composable
fun TaskProgress(task: TaskInfo, modifier: Modifier = Modifier) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()
    val progress: Double by task.progress.collectAsStateWithLifecycle()

    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
        modifier = modifier
    ) {
        when {
            state == TaskState.RUNNING && progress.isNaN() ->
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

            state == TaskState.INIT ->
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

            else -> LinearProgressIndicator(
                progress = { if (progress.isNaN()) 0F else progress.toFloat().coerceIn(0F, 1F) },
                color = if (state == TaskState.FAILED) MaterialTheme.colorScheme.error else ProgressIndicatorDefaults.linearColor,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = stateText(task, state, progress),
            style = MaterialTheme.typography.bodySmall,
            color = if (state == TaskState.FAILED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun stateText(task: TaskInfo, state: TaskState, progress: Double): String = when (state) {
    TaskState.INIT -> "等待中"
    TaskState.SUCCESS -> "已完成"
    TaskState.CANCELED -> "已取消"
    TaskState.FAILED -> "失败"
    TaskState.RUNNING -> {
        val percent = if (progress.isNaN()) "" else "%.1f%%".format(progress * 100)
        when (task) {
            is FileTransferTask -> {
                val done: Long by task.transferredSize.collectAsStateWithLifecycle()
                val total: Long by task.totalSize.collectAsStateWithLifecycle()
                val sizeText = if (total > 0) "${formatSize(done)} / ${formatSize(total)}" else formatSize(done)
                "$percent  $sizeText".trim()
            }

            is ScreenRecordTask -> {
                val phase: ScreenRecordTask.Phase by task.phase.collectAsStateWithLifecycle()
                val seconds: Int by task.duration.collectAsStateWithLifecycle()
                val time = "%02d:%02d".format(seconds / 60, seconds % 60)
                if (phase == ScreenRecordTask.Phase.RECORDING) "正在录制  $time" else "正在保存  $time"
            }
            else -> "-"
        }
    }
}

internal fun formatSize(size: Long): String {
    if (size < 1024) return "$size B"
    val units = arrayOf("KB", "MB", "GB", "TB")
    var value = size.toDouble()
    var index = -1
    while (value >= 1024 && index < units.lastIndex) {
        value /= 1024
        index++
    }
    return "%.1f %s".format(value, units[index])
}
