@file:OptIn(ExperimentalUuidApi::class)

package net.bi4vmr.androidtoolkit.core.task

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import net.bi4vmr.tool.kotlin.common.format.general.NumberUtil
import net.bi4vmr.tool.kotlin.external.adb.common.callback.ADBFolderTransferListener
import java.util.*
import kotlin.uuid.ExperimentalUuidApi

/**
 * 任务：目录传输。
 *
 * 组合 ADB 目录传输监听器与全局通用任务接口，记录任务状态。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
class FolderTransferTask(

    /**
     * 传输方向。
     */
    val direction: TransferDirection,

    /**
     * 设备序列号。
     */
    val sn: String,

    /**
     * 设备侧路径。
     */
    val remotePath: String,

    /**
     * 本地侧路径。
     */
    val localPath: String
) : ADBFolderTransferListener(), TaskInfo {

    override val title: String = when (direction) {
        TransferDirection.PULL -> "下载"
        TransferDirection.PUSH -> "上传"
    }

    override val detail: String = when (direction) {
        TransferDirection.PULL -> "$sn:$remotePath -> $localPath"
        TransferDirection.PUSH -> "$localPath -> $sn:$remotePath"
    }

    private val _state: MutableStateFlow<TaskState> = MutableStateFlow(TaskState.INIT)

    override val state: StateFlow<TaskState> = _state

    private val _progress: MutableStateFlow<Float> = MutableStateFlow(0F)

    override val progress: StateFlow<Float> = _progress

    private val _progressHint: MutableStateFlow<String> = MutableStateFlow("")

    override val progressHint: StateFlow<String> = _progressHint

    private val _progressAuxHint: MutableStateFlow<String> = MutableStateFlow("")

    override val progressAuxHint: StateFlow<String> = _progressAuxHint

    private val _errorHint: MutableStateFlow<String> = MutableStateFlow("")

    override val errorHint: StateFlow<String> = _errorHint

    /**
     * 文件数量。
     */
    private var totalCount: Int = 0

    /**
     * 已传输数量。
     */
    private var transferredCount: Int = 0

    /**
     * 全局进度。
     *
     * 以文件数量计数，值在 `[0, 1]` 之间。
     */
    private var progressValue: Float = 0F

    /**
     * Flow：子文件列表（内部）。
     *
     * @see[files]
     */
    private val _files: MutableStateFlow<List<FolderTransferFile>> = MutableStateFlow(emptyList())

    /**
     * Flow：子文件列表。
     */
    val files: StateFlow<List<FolderTransferFile>> = _files


    override fun onStart(total: Int, files: List<String>) {
        totalCount = total
        _files.value = files.map { path -> FolderTransferFile(path = path) }
        _state.value = TaskState.RUNNING
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun onProgress(index: Int, progress: Float) {
        // TODO 测试最后一个文件
        _progress.value = progress
    }

    override fun onEnd() {
        _progress.value = 1F
        updateProgressHint()
        updateProgressAuxHint()
    }

    override fun onFileStart(index: Int, path: String, size: Long) {
        val snapshot = _files.value
        var index = snapshot.indexOfFirst { it.path == path && it.state == TaskState.INIT }
        if (index < 0) {
            index = snapshot.indexOfFirst { it.path == path }
        }
        val targetIndex = if (index >= 0) index else snapshot.size

        _files.update { list ->
            if (targetIndex < list.size) {
                list.mapIndexed { i, file ->
                    if (i == targetIndex) {
                        file.copy(
                            size = size,
                            transferredSize = 0L,
                            progress = 0F,
                            state = TaskState.RUNNING
                        )
                    } else {
                        file
                    }
                }
            } else {
                list + FolderTransferFile(
                    path = path,
                    size = size,
                    transferredSize = 0L,
                    progress = 0F,
                    state = TaskState.RUNNING
                )
            }
        }
    }

    override fun onFileProgress(index: Int, transferredSize: Long, progress: Float) {
        if (index !in _files.value.indices) return

        _files.update { list ->
            if (index !in list.indices) return@update list
            list.mapIndexed { i, file ->
                if (i == index) {
                    file.copy(transferredSize = transferredSize, progress = progress, state = TaskState.RUNNING)
                } else {
                    file
                }
            }
        }

        // val delta = transferredSize - currentFileTransferred
        // if (delta != 0L) {
        //     _transferredSize.update { it + delta }
        //     currentFileTransferred = transferredSize
        // }
    }

    override fun onFileEnd(index: Int) {
        if (index !in _files.value.indices) return

        // val file = _files.value[index]
        // val finalSize = if (file.size >= 0) file.size else currentFileTransferred
        // val delta = finalSize - currentFileTransferred
        // if (delta != 0L) {
        //     _transferredSize.update { it + delta }
        //     currentFileTransferred = finalSize
        // }

        _files.update { list ->
            if (index !in list.indices) return@update list
            list.mapIndexed { i, item ->
                if (i == index) {
                    item.copy(
                        transferredSize = 0,
                        progress = 1F,
                        state = TaskState.SUCCESS
                    )
                } else {
                    item
                }
            }
        }
    }

    override fun updateState(state: TaskState) {
        _state.value = state

        // 任务结束时，同步更新尚未结束的文件节点状态。
        if (state.isFinished()) {
            _files.update { list ->
                list.map { file ->
                    when {
                        file.state == TaskState.SUCCESS -> file
                        state == TaskState.SUCCESS && file.state == TaskState.RUNNING ->
                            file.copy(progress = 1F, state = TaskState.SUCCESS)

                        state == TaskState.SUCCESS -> file
                        else -> file.copy(state = state)
                    }
                }
            }
        }

        updateProgressHint()
    }

    override fun updateErrorHint(message: String) {
        _state.value = TaskState.FAILED
        _errorHint.value = message

        _files.update { list ->
            list.map { file ->
                if (file.state == TaskState.SUCCESS) file else file.copy(state = TaskState.FAILED)
            }
        }
        updateProgressHint()
    }

    override fun cancel() {
        if (_state.value.isFinished()) return
        notifyCancel()
    }

    /**
     * 更新主要进度文本。
     *
     * 格式：`<已传输文件数> / <总文件数>`。
     */
    private fun updateProgressHint() {
        _progressHint.value = "$transferredCount / $totalCount"
    }

    /**
     * 更新辅助进度文本。
     *
     * 格式：`<百分比>`。
     */
    private fun updateProgressAuxHint() {
        val progressValue = progress.value
        if (progressValue in 0F..1F) {
            val percent = (progressValue * 100)
            val percentText = String.format(Locale.US, "%.2f", percent)
            val trimmed = NumberUtil.trimTrailingZeros(percentText)
            _progressAuxHint.value = "$trimmed %"
        } else {
            _progressAuxHint.value = "- %"
        }
    }
}
