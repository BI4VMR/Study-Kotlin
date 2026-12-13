package net.bi4vmr.androidtoolkit.ui.files

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.core.task.TaskInfo
import net.bi4vmr.androidtoolkit.ui.task.TaskDialog
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolder
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolderType
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlinedTextField

/**
 * 文件管理页面。
 */
@Composable
fun FilesPage() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager

    val viewModel: FilesPageViewModel = viewModel { FilesPageViewModel(logicManager) }

    val currentPath: String by viewModel.currentPathFlow.collectAsStateWithLifecycle()
    val listState: FilesPageViewModel.ListState by viewModel.listStateFlow.collectAsStateWithLifecycle()
    val canGoBack: Boolean by viewModel.canGoBackFlow.collectAsStateWithLifecycle()
    val canGoForward: Boolean by viewModel.canGoForwardFlow.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var shownTask: TaskInfo? by remember { mutableStateOf(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        NavigationBar(
            path = currentPath,
            canGoBack = canGoBack,
            canGoForward = canGoForward,
            onGoHome = viewModel::goHome,
            onBack = viewModel::goBack,
            onForward = viewModel::goForward,
            onUp = viewModel::goUp,
            onRefresh = viewModel::refresh,
            onNavigate = viewModel::navigateTo
        )

        HorizontalDivider()

        FileList(
            viewModel = viewModel,
            state = listState,
            onOpen = { file ->
                when (file.getType()) {
                    FileNodeType.FILE -> {
                        scope.launch { viewModel.pullFile(file)?.let { shownTask = it } }
                    }

                    FileNodeType.DIRECTORY -> {
                        viewModel.navigateTo(file.path)
                    }

                    FileNodeType.LINK -> {
                        scope.launch { viewModel.openSymbolLink(file)?.let { shownTask = it } }
                    }

                    else -> Unit
                }
            },
            onTaskCreated = { shownTask = it },
            modifier = Modifier.weight(1F).fillMaxWidth()
        )
    }

    shownTask?.let { task ->
        TaskDialog(task = task, onDismiss = { shownTask = null })
    }
}


/**
 * 导航栏。
 */
@Composable
private fun NavigationBar(
    path: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onGoHome: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onUp: () -> Unit,
    onRefresh: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var editMode: Boolean by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = Dimens.Layout.Space, vertical = Dimens.Layout.SpaceSmall)
    ) {
        IconButton(onClick = onGoHome) {
            Icon(Icons.Home, contentDescription = "主页")
        }
        IconButton(onClick = onBack, enabled = canGoBack) {
            Icon(Icons.Back, contentDescription = "后退")
        }
        IconButton(onClick = onForward, enabled = canGoForward) {
            Icon(Icons.Forward, contentDescription = "前进")
        }
        IconButton(onClick = onUp, enabled = (path != FilesPageViewModel.ROOT)) {
            Icon(Icons.Back_2, contentDescription = "上级目录")
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Refresh, contentDescription = "刷新")
        }

        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .weight(1F)
                .height(36.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
        ) {
            if (editMode) {
                PathEditor(
                    path = path,
                    onConfirm = {
                        onNavigate(it)
                        editMode = false
                    },
                    onCancel = { editMode = false }
                )
            } else {
                Breadcrumb(
                    path = path,
                    onNavigate = onNavigate,
                    onBlankClick = { editMode = true }
                )
            }
        }

        IconButton(onClick = { editMode = !editMode }) {
            if (editMode) {
                Icon(Icons.Close, contentDescription = "切换为导航模式")
            } else {
                Icon(Icons.Add, contentDescription = "切换为编辑模式")
            }
        }
    }
}

/**
 * 面包屑模式：每一级目录均可点击跳转，点击空白处切换为编辑模式。
 */
@Composable
private fun Breadcrumb(path: String, onNavigate: (String) -> Unit, onBlankClick: () -> Unit) {
    val segments: List<String> = path.split("/").filter { it.isNotEmpty() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxSize().clickable(onClick = onBlankClick)
            .padding(horizontal = Dimens.Layout.SpaceSmall)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            BreadcrumbItem(text = "/", current = segments.isEmpty()) { onNavigate(FilesPageViewModel.ROOT) }

            segments.forEachIndexed { index, name ->
                if (index > 0) {
                    Icon(
                        Icons.Forward_2,
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.Icon.Small)
                    )
                }
                val target = "/" + segments.subList(0, index + 1).joinToString("/")
                BreadcrumbItem(text = name, current = (index == segments.lastIndex)) { onNavigate(target) }
            }
        }
        Spacer(Modifier.weight(1F))
    }
}

@Composable
private fun BreadcrumbItem(text: String, current: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.Layout.SpaceSmall, vertical = 2.dp)
    )
}

/**
 * 编辑模式：直接输入路径，回车跳转，Esc 取消。
 */
@Composable
private fun PathEditor(path: String, onConfirm: (String) -> Unit, onCancel: () -> Unit) {
    var value: TextFieldValue by remember(path) {
        mutableStateOf(TextFieldValue(path, selection = TextRange(0, path.length)))
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    BasicTextField(
        value = value,
        onValueChange = { value = it },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { onConfirm(value.text) }),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.Layout.Space)
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Enter, Key.NumPadEnter -> {
                        onConfirm(value.text)
                        true
                    }

                    Key.Escape -> {
                        onCancel()
                        true
                    }

                    else -> false
                }
            }
    )
}


/**
 * 文件列表：双击目录进入。
 */
@Composable
private fun FileList(
    viewModel: FilesPageViewModel,
    state: FilesPageViewModel.ListState,
    onOpen: (FileNode) -> Unit,
    onTaskCreated: (TaskInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        FilesPageViewModel.ListState.NoDevice -> PlaceHolder(PlaceHolderType.Info, "请先选择设备")
        FilesPageViewModel.ListState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is FilesPageViewModel.ListState.Error -> PlaceHolder(PlaceHolderType.Info, "无法打开目录：${state.path}")
        is FilesPageViewModel.ListState.Success -> {
            if (state.files.isEmpty()) {
                PlaceHolder(PlaceHolderType.Info, "目录为空")
                return
            }

            var selected: String? by remember(state) { mutableStateOf(null) }

            Column(modifier) {
                FileHeader()
                HorizontalDivider()
                LazyColumn(Modifier.weight(1F).fillMaxWidth()) {
                    items(state.files, key = { it.path }) { file ->
                        SelectionContainer {
                            FileListItem(
                                file = file,
                                selected = (file.path == selected),
                                onClick = { selected = file.path },
                                onDoubleClick = { onOpen(file) }
                            )
                        }
                    }
                }

                HorizontalDivider()
                Row {
                    var uploadInput by remember { mutableStateOf("") }

                    Text("上传本地文件路径（目标路径跟随选中状态）：")
                    Spacer(Modifier.width(Dimens.Layout.Space))
                    XOutlinedTextField(
                        value = uploadInput,
                        onValueChange = { uploadInput = it },
                        modifier = Modifier.weight(1F),
                    )
                    Spacer(Modifier.width(Dimens.Layout.Space))
                    XOutlineButton(
                        onClick = {
                            if (uploadInput.isBlank()) return@XOutlineButton
                            val target = selected ?: return@XOutlineButton
                            val targetDir = if (!target.endsWith('/')) "$target/" else target
                            viewModel.pushFile(uploadInput, targetDir)?.let { onTaskCreated(it) }
                        }
                    ) {
                        Text("上传")
                    }
                }
            }
        }
    }
}

@Composable
private fun FileHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = Dimens.Layout.Padding, vertical = Dimens.Layout.SpaceSmall)
    ) {
        val style = MaterialTheme.typography.labelMedium
        Spacer(Modifier.width(Dimens.Icon.Small + Dimens.Layout.Space))
        Text("名称", style = style, modifier = Modifier.weight(1F))
        Text("大小", style = style, modifier = Modifier.width(75.dp))
        Text("修改时间", style = style, modifier = Modifier.width(140.dp))
    }
}


/**
 * 文件列表表项。
 */
@Composable
private fun FileListItem(
    file: FileNode,
    selected: Boolean,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit
) {
    val icon: ImageVector = when (file.getType()) {
        FileNodeType.FILE -> Icons.File
        FileNodeType.DIRECTORY -> Icons.Folder
        FileNodeType.LINK -> Icons.Link
        else -> Icons.File
    }

    val size: String = if (file.getType() == FileNodeType.FILE) {
        if (file.size >= 0L) formatSize(file.size) else "-"
    } else {
        "-"
    }


    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .combinedClickable(onClick = onClick, onDoubleClick = onDoubleClick)
            .padding(horizontal = Dimens.Layout.Padding, vertical = Dimens.Layout.PaddingSmallest)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(Dimens.Icon.Small)
        )

        Spacer(Modifier.width(Dimens.Layout.Space))

        // 名称列占据剩余空间
        Column(Modifier.weight(1F)) {
            Text(
                text = file.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // 如果是链接，显示链接目标。
            if (file.getType() == FileNodeType.LINK) {
                Text(
                    text = file.linkTarget,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 文件大小
        Text(text = size, modifier = Modifier.width(75.dp))

        // 修改时间
        Text(text = file.dateTime, modifier = Modifier.width(140.dp))
    }
}


private fun formatSize(size: Long): String {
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
