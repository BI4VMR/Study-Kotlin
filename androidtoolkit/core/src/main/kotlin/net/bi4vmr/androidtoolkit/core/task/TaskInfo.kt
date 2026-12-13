package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow

data class TaskInfo(
    val title : String,
    val job: Job = Job(),
    // 当前进度
    val progress: MutableStateFlow<Int> = MutableStateFlow(0),
)

sealed class Listener{


}
