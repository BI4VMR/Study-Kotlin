package net.bi4vmr.androidtoolkit.ui.files

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.common.Dimens
import net.bi4vmr.androidtoolkit.ui.common.icon.Icons
import net.bi4vmr.androidtoolkit.ui.component.DirectorySelectWindow
import net.bi4vmr.androidtoolkit.ui.component.FileSelectWindow
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolder
import net.bi4vmr.androidtoolkit.ui.component.PlaceHolderType
import net.bi4vmr.tool.kotlin.common.format.data.DataSizeUtil
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.ADBDevice
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlinedTextField
import kotlin.math.roundToInt

/**
 * 文件管理页面。
 */
@Composable
fun FilesPage() {
    val globalStateManager: GlobalStateManager = LocalGlobalStateManager.current
    val logicManager: LogicManager = globalStateManager.logicManager

    val viewModel: FilesPageViewModel = viewModel { FilesPageViewModel(globalStateManager) }

    val selectedDevice: ADBDevice? by logicManager.selectedDeviceFlow.collectAsStateWithLifecycle()

    val currentPath: String by viewModel.currentPathFlow.collectAsStateWithLifecycle()
    val listState: FilesPageViewModel.ListState by viewModel.listStateFlow.collectAsStateWithLifecycle()
    val canGoBack: Boolean by viewModel.canGoBackFlow.collectAsStateWithLifecycle()
    val canGoForward: Boolean by viewModel.canGoForwardFlow.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()


    Column(modifier = Modifier.fillMaxWidth()) {
        val device = selectedDevice
        // 占位控件：未选中设备
        if (device == null) {
            PlaceHolder(
                type = PlaceHolderType.Info,
                info = "请选择设备。"
            )
            return@Column
        }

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
                        viewModel.pullFileNode(file)
                    }

                    FileNodeType.DIRECTORY -> {
                        viewModel.navigateTo(file.path)
                    }

                    FileNodeType.LINK -> {
                        scope.launch { viewModel.openSymbolLink(file) }
                    }
                    /* 其他类型：不支持任何操作 */
                    else -> Unit
                }
            },
            modifier = Modifier.weight(1F).fillMaxWidth()
        )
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
            Icon(Icons.Up, contentDescription = "上级目录")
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
    modifier: Modifier = Modifier
) {
    when (state) {
        FilesPageViewModel.ListState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is FilesPageViewModel.ListState.Error -> PlaceHolder(PlaceHolderType.Info, "无法打开目录：${state.path}")
        is FilesPageViewModel.ListState.Success -> {
            if (state.files.isEmpty()) {
                PlaceHolder(PlaceHolderType.Info, "目录为空")
                return
            }

            val selectedNode: FileNode? by viewModel.selectedNodeFlow.collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            var createFolderDialogState: Boolean by remember { mutableStateOf(false) }
            var pendingDeleteNode: FileNode? by remember { mutableStateOf(null) }

            Column(modifier) {
                FileHeader()
                HorizontalDivider()
                LazyColumn(Modifier.weight(1F).fillMaxWidth()) {
                    items(state.files, key = { it.path }) { file ->
                        FileListItem(
                            file = file,
                            // 刷新后文件大小等属性可能发生变化，选中状态只关心文件路径是否一致。
                            selected = (file.path == selectedNode?.path),
                            onClick = { viewModel.selectNode(file) },
                            onDoubleClick = { onOpen(file) },
                            onCreateFolder = { createFolderDialogState = true },
                            onDelete = { pendingDeleteNode = file }
                        )
                    }
                }

                HorizontalDivider()

                FileUploader(viewModel)
            }

            if (createFolderDialogState) {
                CreateFolderDialog(
                    onConfirm = { name ->
                        createFolderDialogState = false
                        scope.launch { viewModel.createFolder(name) }
                    },
                    onDismiss = { createFolderDialogState = false }
                )
            }

            pendingDeleteNode?.let { node ->
                val message = if (node.getType() == FileNodeType.DIRECTORY) {
                    "确定删除目录「${node.name}」及其内部全部内容吗？删除后无法恢复。"
                } else {
                    "确定删除「${node.name}」吗？删除后无法恢复。"
                }
                AlertDialog(
                    onDismissRequest = { pendingDeleteNode = null },
                    title = { Text("删除") },
                    text = { Text(message) },
                    confirmButton = {
                        TextButton(onClick = {
                            pendingDeleteNode = null
                            scope.launch { viewModel.deleteFile(node) }
                        }) {
                            Text("删除", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingDeleteNode = null }) {
                            Text("取消")
                        }
                    }
                )
            }
        }
    }
}


/**
 * 新建文件夹窗口。
 */
@Composable
private fun CreateFolderDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name: String by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建文件夹") },
        text = {
            XOutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("文件夹名称") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name) }
            ) {
                Text("创建")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}


/**
 * 文件列表标题。
 */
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
    onDoubleClick: () -> Unit,
    onCreateFolder: () -> Unit,
    onDelete: () -> Unit
) {
    val icon: ImageVector = when (file.getType()) {
        FileNodeType.FILE -> Icons.File
        FileNodeType.DIRECTORY -> Icons.Folder
        FileNodeType.LINK -> Icons.Link
        else -> Icons.File
    }

    val size: String =
        if (file.getType() == FileNodeType.FILE) {
            if (file.size >= 0L) {
                runCatching {
                    DataSizeUtil.formatBytes(
                        input = file.size.toDouble(),
                        dropTrailingZeros = true
                    )
                }.getOrNull() ?: "? B"
            } else {
                "-"
            }
        } else {
            "-"
        }

    var expanded by remember { mutableStateOf(false) }
    var menuPosition by remember { mutableStateOf(Offset.Zero) }

    Box {
        // 零尺寸锚点，放在鼠标点击处，菜单将紧贴该点弹出。
        Box(
            Modifier
                .offset { IntOffset(menuPosition.x.roundToInt(), menuPosition.y.roundToInt()) }
                .size(0.dp)
        ) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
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
                    leadingIcon = {MenuIcon(Icons.Copy)  },
                    enabled = false,
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("复制路径") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Copy,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon.Normal)
                        )
                    },
                    enabled = false,
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text("重命名") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon.Normal)
                        )
                    },
                    enabled = false,
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // 执行重命名
                    }
                )
                DropdownMenuItem(
                    text = { Text("删除") },
                    leadingIcon = {MenuIcon(Icons.Delete)  },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        onDelete()
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text("新建目录") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Folder,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon.Normal)
                        )
                    },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        onCreateFolder()
                    }
                )
                DropdownMenuItem(
                    text = { Text("下载") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Download,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon.Normal)
                        )
                    },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )
                DropdownMenuItem(
                    text = { Text("下载（指定目录）") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Save,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon.Normal)
                        )
                    },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )

                DropdownMenuItem(
                    text = { Text("上传") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon.Normal)
                        )
                    },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                // 放在 padding 之前，使坐标相对于整行而非内容区。
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                menuPosition = event.changes.first().position
                                expanded = true
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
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
}


/**
 * 文件上传面板。
 */
@Composable
private fun FileUploader(
    viewModel: FilesPageViewModel
) {
    val localPathInput: String by viewModel.uploaderLocalPathInputFlow.collectAsStateWithLifecycle()
    val remotePathInput: String by viewModel.uploaderRemotePathInputFlow.collectAsStateWithLifecycle()

    var fileSelectDialogState: Boolean by remember { mutableStateOf(false) }
    var directorySelectDialogState: Boolean by remember { mutableStateOf(false) }


    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
        modifier = Modifier.padding(Dimens.Layout.PaddingSmall)
    ) {
        Text("文件上传工具")

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("本地路径")
            Spacer(Modifier.width(Dimens.Layout.Space))
            XOutlinedTextField(
                value = localPathInput,
                onValueChange = { viewModel.setUploaderLocalPath(it) },
                modifier = Modifier.weight(1F)
            )
            Spacer(Modifier.width(Dimens.Layout.Space))
            XOutlineButton(
                onClick = { fileSelectDialogState = true }
            ) {
                Text("选择文件")
            }
            Spacer(Modifier.width(Dimens.Layout.Space))
            XOutlineButton(
                onClick = { directorySelectDialogState = true }
            ) {
                Text("选择目录")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("目标路径")
            Spacer(Modifier.width(Dimens.Layout.Space))
            XOutlinedTextField(
                value = remotePathInput,
                onValueChange = { viewModel.setUploaderRemotePath(it) },
                modifier = Modifier.weight(1F),
            )
            Spacer(Modifier.width(Dimens.Layout.Space))
            XOutlineButton(
                onClick = { viewModel.pushFileByUploader() }
            ) { Text("上传") }
        }
    }


    if (fileSelectDialogState) {
        FileSelectWindow(
            title = "选择本地文件",
            onConfirm = { path ->
                viewModel.setUploaderLocalPath(path.absolutePath)
            },
            onDismiss = { fileSelectDialogState = false },
        )
    }

    if (directorySelectDialogState) {
        DirectorySelectWindow(
            title = "选择本地目录",
            onConfirm = { path ->
                viewModel.setUploaderLocalPath(path.absolutePath)
            },
            onDismiss = { directorySelectDialogState = false },
        )
    }
}
