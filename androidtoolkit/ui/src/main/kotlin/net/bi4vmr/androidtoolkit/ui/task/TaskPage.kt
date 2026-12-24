package net.bi4vmr.androidtoolkit.ui.task

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.core.task.FileTransferTask
import net.bi4vmr.androidtoolkit.core.task.FolderTransferTask
import net.bi4vmr.androidtoolkit.core.task.ScreenRecordTask
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.core.task.TransferDirection
import net.bi4vmr.androidtoolkit.core.task.isFinished
import net.bi4vmr.androidtoolkit.res.Dimens
import net.bi4vmr.androidtoolkit.res.icon.Icons
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.component.StatePanel
import net.bi4vmr.androidtoolkit.ui.component.StatePanelType
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XLinearProgressIndicator
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton

/**
 * 页面：后台任务。
 */
@Composable
fun TaskPage() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager

    val tasks: List<TaskInfo> by logicManager.tasksFlow.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "共 ${tasks.size} 个任务",
            modifier = Modifier.padding(horizontal = Dimens.Layout.Space, vertical = Dimens.Layout.SpaceSmall)
        )

        HorizontalDivider()

        if (tasks.isEmpty()) {
            StatePanel(StatePanelType.Info, "暂无任务")
            return@Column
        }

        LazyColumn(Modifier.weight(1F).fillMaxWidth()) {
            // 最新任务在上方
            items(tasks.asReversed(), key = { it.id }) { task ->
                TaskListItem(task = task, onClick = { logicManager.setForegroundTask(task) })
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun TaskListItem(task: TaskInfo, onClick: () -> Unit) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()
    val progress: Float by task.progress.collectAsStateWithLifecycle()
    val progressHint: String by task.progressHint.collectAsStateWithLifecycle()
    val progressAuxHint: String by task.progressAuxHint.collectAsStateWithLifecycle()
    val errorHint: String by task.errorHint.collectAsStateWithLifecycle()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.Space),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.Layout.Space, vertical = Dimens.Layout.SpaceSmall)
    ) {
        val icon = when (task) {
            is FileTransferTask -> when (task.direction) {
                TransferDirection.PULL -> Icons.Download
                TransferDirection.PUSH -> Icons.Upload
            }

            is FolderTransferTask -> when (task.direction) {
                TransferDirection.PULL -> Icons.Download
                TransferDirection.PUSH -> Icons.Upload
            }

            is ScreenRecordTask -> Icons.ScreenRecord
        }
        Icon(icon, contentDescription = null, modifier = Modifier.size(Dimens.Icon.Large))

        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
            modifier = Modifier.weight(1F)
        ) {
            Text(task.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = task.detail,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
            }
        }
    }
}
