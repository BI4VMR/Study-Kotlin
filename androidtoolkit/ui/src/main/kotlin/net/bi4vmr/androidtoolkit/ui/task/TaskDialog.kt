package net.bi4vmr.androidtoolkit.ui.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.core.task.isFinished
import net.bi4vmr.androidtoolkit.res.*
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XLinearProgressIndicator
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton
import org.jetbrains.compose.resources.stringResource

/**
 * 窗口：任务进度。
 *
 * 通用任务进度窗口。
 *
 * ```text
 * ┌───────────────────────┐
 * │ 标题              状态 │
 * │ 描述...                │
 * │                       │
 * │   ----- 进度条 -----   │
 * │ 进度提示    辅助提示     │
 * │ [错误提示]              │
 * │           [取消]  关闭  │
 * └───────────────────────┘
 * ```
 *
 * @param[task] 任务信息。
 * @param[onDismiss] 窗口关闭回调。
 */
@Composable
fun TaskDialog(
    task: TaskInfo,
    onDismiss: () -> Unit
) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()
    val progress: Float by task.progress.collectAsStateWithLifecycle()
    val progressHint: String by task.progressHint.collectAsStateWithLifecycle()
    val progressAuxHint: String by task.progressAuxHint.collectAsStateWithLifecycle()
    val errorHint: String by task.errorHint.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(shape = RoundedCornerShape(Dimens.Layout.DialogCorner)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
                modifier = Modifier.width(420.dp).padding(Dimens.Layout.DialogPadding)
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

                    val stateText = when (state) {
                        TaskState.INIT -> stringResource(Res.string.generic_task_state_init)
                        TaskState.RUNNING -> stringResource(Res.string.generic_task_state_running)
                        TaskState.SUCCESS -> stringResource(Res.string.generic_task_state_success)
                        TaskState.FAILED -> stringResource(Res.string.generic_task_state_failed)
                        TaskState.CANCELED -> stringResource(Res.string.generic_task_state_canceled)
                    }
                    Text(text = stateText)
                }

                /* 描述 */
                Text(
                    text = task.detail,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                /* 进度与提示信息 */
                val barColor =
                    if (state == TaskState.FAILED) MaterialTheme.colorScheme.error else ProgressIndicatorDefaults.linearColor
                if (progress in 0F..1F) {
                    /* 有进度任务 */
                    // 原版进度条在未更新进度时没有动画，因此任务是否运行都可以复用该控件。
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = barColor,
                        // 清除默认的轨道末端圆点样式
                        drawStopIndicator = {}
                    )
                } else {
                    /* 无进度任务 */
                    val running = (state == TaskState.RUNNING)
                    XLinearProgressIndicator(
                        running = running,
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
