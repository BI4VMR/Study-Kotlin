package net.bi4vmr.androidtoolkit.ui.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.task.FolderTransferFile
import net.bi4vmr.androidtoolkit.core.task.FolderTransferTask
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.core.task.isFinished
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XLinearProgressIndicator
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton
import java.util.*

/**
 * 窗口：目录传输任务进度。
 *
 * 在通用任务进度窗口的基础上，额外显示子文件列表以及每个文件节点的进度信息。
 *
 * ```text
 * ┌───────────────────────────────────┐
 * │ 标题                        状态   │
 * │ 描述...                            │
 * │                                   │
 * │      -------- 总进度条 --------    │
 * │ 已完成 X/Y 个文件           百分比  │
 * │ [错误提示]                         │
 * │                                   │
 * │ 子文件列表                 X/Y     │
 * │ ┌───────────────────────────────┐ │
 * │ │ 文件名                   状态  │ │
 * │ │ -------- 文件进度条 --------   │ │
 * │ │ 已传输 / 总大小         百分比  │ │
 * │ └───────────────────────────────┘ │
 * │                                   │
 * │                  [取消]  [后台运行] │
 * └───────────────────────────────────┘
 * ```
 */
@Composable
fun FolderTransferDialog(
    task: FolderTransferTask,
    onDismiss: () -> Unit
) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()
    val progress: Float by task.progress.collectAsStateWithLifecycle()
    val progressHint: String by task.progressHint.collectAsStateWithLifecycle()
    val progressAuxHint: String by task.progressAuxHint.collectAsStateWithLifecycle()
    val errorHint: String by task.errorHint.collectAsStateWithLifecycle()
    val files: List<FolderTransferFile> by task.files.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(shape = RoundedCornerShape(Dimens.Layout.DialogCorner)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                modifier = Modifier.width(520.dp).padding(Dimens.Layout.DialogPadding)
            ) {
                /* 标题与状态 */
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = task.title,
                        modifier = Modifier.weight(1F)
                    )
                    Text(text = stateText(state))
                }

                /* 描述 */
                Text(
                    text = task.detail,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                /* 总体进度与提示信息 */
                val barColor =
                    if (state == TaskState.FAILED) MaterialTheme.colorScheme.error else ProgressIndicatorDefaults.linearColor
                if (progress in 0F..1F) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = barColor,
                        drawStopIndicator = {}
                    )
                } else {
                    XLinearProgressIndicator(
                        running = (state == TaskState.RUNNING),
                        trackColor = barColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = progressHint,
                        modifier = Modifier.weight(1F)
                    )
                    Text(
                        text = progressAuxHint,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1F)
                    )
                }

                /* 错误提示 */
                if (errorHint.isNotBlank()) {
                    Text(
                        text = errorHint,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider()

                /* 子文件列表标题 */
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "子文件列表",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1F)
                    )
                }

                /* 子文件列表 */
                if (files.isEmpty()) {
                    val emptyHint = when {
                        state == TaskState.SUCCESS -> "没有需要传输的文件"
                        state.isFinished() -> "无可显示的文件"
                        else -> "等待传输文件..."
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) {
                        Text(
                            text = emptyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)
                    ) {
                        itemsIndexed(
                            items = files,
                            key = { _, file -> file.path }
                        ) { index, file ->
                            FolderTransferFileItem(file)
                            if (index != files.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }

                /* 控制按钮 */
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
                        val text = if (state.isFinished()) "关闭" else "后台运行"
                        Text(text)
                    }
                }
            }
        }
    }
}

/**
 * 子文件节点。
 */
@Composable
private fun FolderTransferFileItem(file: FolderTransferFile) {
    val isError = (file.state == TaskState.FAILED)
    val barColor =
        if (isError) MaterialTheme.colorScheme.error else ProgressIndicatorDefaults.linearColor

    Column(verticalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.File,
                contentDescription = null,
                modifier = Modifier.size(Dimens.Icon.Small)
            )
            Text(
                text = file.path,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1F)
            )
            Text(
                text = fileStateText(file.state),
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        /* 等待中的文件仅显示占位提示 */
        if (file.state == TaskState.INIT) {
            Text(
                text = "等待传输",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }

        /* 单个文件的进度条 */
        val fileProgress = file.progress
        if (fileProgress in 0F..1F) {
            LinearProgressIndicator(
                progress = { fileProgress },
                modifier = Modifier.fillMaxWidth(),
                color = barColor,
                drawStopIndicator = {}
            )
        } else {
            XLinearProgressIndicator(
                running = (file.state == TaskState.RUNNING),
                trackColor = barColor,
                modifier = Modifier.fillMaxWidth()
            )
        }

        /* 单个文件的进度提示 */
        Row(modifier = Modifier.fillMaxWidth()) {
            val totalText = if (file.size >= 0) formatBytes(file.size) else "-"
            Text(
                text = "${formatBytes(file.transferredSize)} / $totalText",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1F)
            )
            Text(
                text = formatPercent(file.progress),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1F)
            )
        }
    }
}

private fun stateText(state: TaskState): String = when (state) {
    TaskState.INIT -> "初始化"
    TaskState.RUNNING -> "正在执行"
    TaskState.SUCCESS -> "成功"
    TaskState.FAILED -> "失败"
    TaskState.CANCELED -> "已取消"
}

private fun fileStateText(state: TaskState): String = when (state) {
    TaskState.INIT -> "等待"
    TaskState.RUNNING -> "传输中"
    TaskState.SUCCESS -> "已完成"
    TaskState.FAILED -> "失败"
    TaskState.CANCELED -> "已取消"
}

private fun formatPercent(progress: Float): String {
    if (progress !in 0F..1F) return "- %"
    val percentText = String.format(Locale.US, "%.2f", progress * 100)
        .trimEnd('0')
        .trimEnd('.')
    return "$percentText %"
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 0) return "-"
    if (bytes < 1024) return "$bytes B"

    val units = arrayOf("KiB", "MiB", "GiB", "TiB", "PiB")
    var value = bytes.toDouble() / 1024
    var index = 0
    while (value >= 1024 && index < units.lastIndex) {
        value /= 1024
        index++
    }

    val valueText = String.format(Locale.US, "%.2f", value)
        .trimEnd('0')
        .trimEnd('.')
    return "$valueText ${units[index]}"
}
