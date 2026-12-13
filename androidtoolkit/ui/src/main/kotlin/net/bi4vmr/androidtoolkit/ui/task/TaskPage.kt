package net.bi4vmr.androidtoolkit.ui.task

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.core.task.FileTransferTask
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.core.task.TaskState
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolder
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolderType

/**
 * 页面：后台任务。
 */
@Composable
fun TaskPage() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager

    val tasks: List<TaskInfo> by logicManager.tasksFlow.collectAsStateWithLifecycle()
    var shownTask: TaskInfo? by remember { mutableStateOf(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "共 ${tasks.size} 个任务",
            modifier = Modifier.padding(horizontal = Dimens.Layout.Space, vertical = Dimens.Layout.SpaceSmall)
        )

        HorizontalDivider()

        if (tasks.isEmpty()) {
            PlaceHolder(PlaceHolderType.Info, "暂无任务")
            return@Column
        }

        LazyColumn(Modifier.weight(1F).fillMaxWidth()) {
            // 最新任务在上方
            items(tasks.asReversed(), key = { it.id }) { task ->
                TaskListItem(task = task, onClick = { shownTask = task })
                HorizontalDivider()
            }
        }
    }

    shownTask?.let { task ->
        TaskDialog(task = task, onDismiss = { shownTask = null })
    }
}

@Composable
private fun TaskListItem(task: TaskInfo, onClick: () -> Unit) {
    val state: TaskState by task.state.collectAsStateWithLifecycle()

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
                FileTransferTask.Direction.PULL -> Icons.Download
                FileTransferTask.Direction.PUSH -> Icons.Upload
            }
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
            TaskProgress(task)
        }

        if (!state.isFinished) {
            IconButton(onClick = task::cancel) { Icon(Icons.Close, contentDescription = "取消") }
        }
    }
}
