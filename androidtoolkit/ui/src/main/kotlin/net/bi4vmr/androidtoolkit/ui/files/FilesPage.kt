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
import net.bi4vmr.androidtoolkit.core.LogicManager
import net.bi4vmr.androidtoolkit.res.Dimens
import net.bi4vmr.androidtoolkit.res.Res
import net.bi4vmr.androidtoolkit.res.icon.Icons
import net.bi4vmr.androidtoolkit.res.state_loading
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager
import net.bi4vmr.androidtoolkit.ui.LocalGlobalStateManager
import net.bi4vmr.androidtoolkit.ui.component.DirectorySelectWindow
import net.bi4vmr.androidtoolkit.ui.component.FileSelectWindow
import net.bi4vmr.androidtoolkit.ui.component.StatePanel
import net.bi4vmr.androidtoolkit.ui.component.StatePanelType
import net.bi4vmr.tool.kotlin.common.format.data.DataSizeUtil
import net.bi4vmr.tool.kotlin.external.adb.common.enums.DeviceState
import net.bi4vmr.tool.kotlin.external.adb.common.enums.FileNodeType
import net.bi4vmr.tool.kotlin.external.adb.common.model.ADBDevice
import net.bi4vmr.tool.kotlin.external.adb.common.model.FileNode
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlineButton
import net.bi4vmr.tool.kotlin.ui.compose.material3.extend.XOutlinedTextField
import org.jetbrains.compose.resources.stringResource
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
    var selectedToolbar: ToolbarTab? by remember { mutableStateOf(null) }

    /* 根容器 */
    Column(modifier = Modifier.fillMaxWidth()) {
        val device = selectedDevice
        if (device == null) {
            /* 状态面板：未选中设备 */
            StatePanel(
                type = StatePanelType.Info,
                info = "请选择设备",
                modifier = Modifier
                    .weight(1F)
                    .fillMaxWidth()
            )
        } else if (device.getState() != DeviceState.ONLINE) {
            /* 状态面板：设备未就绪 */
            StatePanel(
                type = StatePanelType.Warning,
                info = "设备未就绪",
                detail = "当前状态：${device.getState().name}",
                modifier = Modifier
                    .weight(1F)
                    .fillMaxWidth()
            )
        } else {
            /* 设备就绪：显示页面内容 */
            // 导航栏
            NavigationBar(viewModel)

            HorizontalDivider()

            // 文件列表
            FileList(
                viewModel = viewModel,
                modifier = Modifier
                    .weight(1F)
                    .fillMaxWidth()
            )
        }

        HorizontalDivider()

        // 底部工具面板
        when (selectedToolbar) {
            ToolbarTab.UPLOAD -> FileUploader(viewModel)
            else -> Unit
        }

        Row {
            XOutlineButton(
                onClick = { }
            ) {
                Text("设备选择器")
            }

            XOutlineButton(
                onClick = {
                    selectedToolbar = if (selectedToolbar == ToolbarTab.UPLOAD) {
                        // 当前已经打开该面板，再次点击 Tab 将其关闭。
                        null
                    } else {
                        ToolbarTab.UPLOAD
                    }
                }
            ) {
                Text("文件上传工具")
            }
        }
    }


    /* 窗口管理 */
    // 文件下载确认
    val filePullDialogState: FileNode? by viewModel.filePullDialogStateFlow.collectAsStateWithLifecycle()
    val filePullDialogStateLocal = filePullDialogState
    if (filePullDialogStateLocal != null) {
        FilePullDialog(
            node = filePullDialogStateLocal,
            onConfirm = {
                viewModel.pullNode(filePullDialogStateLocal)
                viewModel.closeFilePullDialog()
            },
            onDismiss = { viewModel.closeFilePullDialog() }
        )
    }

    // 符号链接操作选择
    val linkResolveDialogState: FileNode? by viewModel.linkResolveDialogStateFlow.collectAsStateWithLifecycle()
    val linkResolveDialogStateLocal = linkResolveDialogState
    if (linkResolveDialogStateLocal != null) {
        LinkResolveDialog(
            node = linkResolveDialogStateLocal,
            viewModel = viewModel,
            onDismiss = { viewModel.closeLinkResolveDialog() }
        )
    }
}


/**
 * 导航栏。
 */
@Composable
private fun NavigationBar(
    viewModel: FilesPageViewModel
) {
    val naviState: NavigationState by viewModel.navigationStateFlow.collectAsStateWithLifecycle()
    val currentFolder: String by viewModel.currentFolderFlow.collectAsStateWithLifecycle()
    // var editMode: Boolean by remember { mutableStateOf(false) }


    @Composable
    fun NaviIcon(
        imageVector: ImageVector,
        enabled: Boolean = true,
        onClick: () -> Unit
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(Dimens.Icon.Large)
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(Dimens.Icon.Normal)
            )
        }
    }


    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.Layout.SpaceSmall),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.Layout.Space, vertical = Dimens.Layout.SpaceSmall)
    ) {
        /* 导航按钮 */
        // 根目录
        NaviIcon(Icons.Home) { viewModel.goHome() }
        // 返回
        NaviIcon(
            imageVector = Icons.Back_2,
            enabled = naviState.canBack
        ) { viewModel.goBack() }
        // 前进
        NaviIcon(
            imageVector = Icons.Forward_2,
            enabled = naviState.canForward
        ) { viewModel.goForward() }
        // 父级目录
        NaviIcon(
            imageVector = Icons.Up,
            enabled = naviState.canUp
        ) { viewModel.goUp() }
        // 刷新
        NaviIcon(Icons.Refresh) { viewModel.refreshFolderContent() }

        /* 路径显示 */
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .weight(1F)
                .height(36.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
        ) {
            // if (editMode) {
            PathEditor(
                path = currentFolder,
                onConfirm = {
                    viewModel.goToPath(it)
                    // editMode = false
                },
                onCancel = {
                    // editMode = false
                }
            )
            // } else {
            // Breadcrumb(
            //     path = currentFolder,
            //     onNavigate = {},
            //     onBlankClick = {
            //         // editMode = true
            //     }
            // )
            // }
        }

        // IconButton(onClick = { editMode = !editMode }) {
        //     if (editMode) {
        //         Icon(Icons.Close, contentDescription = "切换为导航模式")
        //     } else {
        //         Icon(Icons.Add, contentDescription = "切换为编辑模式")
        //     }
        // }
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
 * 文件列表。
 */
@Composable
private fun FileList(
    viewModel: FilesPageViewModel,
    modifier: Modifier = Modifier
) {
    val state: ListState by viewModel.listStateFlow.collectAsStateWithLifecycle()

    when (state) {
        ListState.LOADING -> {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(Dimens.Layout.Space))
                Text(
                    text = stringResource(Res.string.state_loading),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        ListState.ERROR -> {
            val info = viewModel.listErrorInfo?.message
            StatePanel(StatePanelType.Error, "无法打开目录", info)
        }
        ListState.SUCCESS -> {
            val folderContent: List<FileNode> by viewModel.folderContentFlow.collectAsStateWithLifecycle()

            if (folderContent.isEmpty()) {
                StatePanel(StatePanelType.Info, "目录为空")
                return
            }

            val selectedNode: FileNode? by viewModel.selectedNodeFlow.collectAsStateWithLifecycle()
            var createFolderDialogState: Boolean by remember { mutableStateOf(false) }
            var pendingDeleteNode: FileNode? by remember { mutableStateOf(null) }
            var pendingRenameNode: FileNode? by remember { mutableStateOf(null) }

            Column(modifier) {
                FileHeader()
                HorizontalDivider()
                LazyColumn(Modifier.weight(1F).fillMaxWidth()) {
                    items(folderContent, key = { it.path }) { file ->
                        FileListItem(
                            file = file,
                            // 刷新后文件大小等属性可能发生变化，选中状态只关心文件路径是否一致。
                            selected = (file.path == selectedNode?.path),
                            // 单击动作：选中当前节点
                            onClick = { viewModel.selectNode(file) },
                            // 双击动作：进入目录或下载文件
                            onDoubleClick = { viewModel.goToNode(file) },
                            onCreateFolder = { createFolderDialogState = true },
                            onRename = { pendingRenameNode = file },
                            onDelete = { pendingDeleteNode = file }
                        )
                    }
                }
            }

            if (createFolderDialogState) {
                CreateFolderDialog(
                    onConfirm = { name ->
                        createFolderDialogState = false
                        // scope.launch { viewModel.createFolder(name) }
                    },
                    onDismiss = { createFolderDialogState = false }
                )
            }

            pendingRenameNode?.let { node ->
                RenameDialog(
                    initialName = node.name,
                    onConfirm = { name ->
                        pendingRenameNode = null
                        // scope.launch { viewModel.renameFile(node, name) }
                    },
                    onDismiss = { pendingRenameNode = null }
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
                            // scope.launch { viewModel.deleteFile(node) }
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
 * 重命名窗口。
 */
@Composable
private fun RenameDialog(
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name: String by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("重命名") },
        text = {
            XOutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("文件名称") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && name.trim() != initialName,
                onClick = { onConfirm(name) }
            ) {
                Text("确定")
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
        Text("大小", style = style, modifier = Modifier.width(100.dp))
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
    onRename: () -> Unit,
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
        // Box(
        //     Modifier
        //         .offset { IntOffset(menuPosition.x.roundToInt(), menuPosition.y.roundToInt()) }
        //         .size(0.dp)
        // ) {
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
                    leadingIcon = { MenuIcon(Icons.Copy) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )

                DropdownMenuItem(
                    text = { Text("复制路径") },
                    leadingIcon = { MenuIcon(Icons.Copy) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text("重命名") },
                    leadingIcon = { MenuIcon(Icons.Edit) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        onRename()
                    }
                )

                DropdownMenuItem(
                    text = { Text("删除") },
                    leadingIcon = { MenuIcon(Icons.Delete) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        onDelete()
                    }
                )

                HorizontalDivider()

                DropdownMenuItem(
                    text = { Text("新建目录") },
                    leadingIcon = { MenuIcon(Icons.NewFolder) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        onCreateFolder()
                    }
                )

                DropdownMenuItem(
                    text = { Text("保存") },
                    leadingIcon = { MenuIcon(Icons.Save) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )

                DropdownMenuItem(
                    text = { Text("另存为") },
                    leadingIcon = { MenuIcon(Icons.SaveAs) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )

                DropdownMenuItem(
                    text = { Text("上传文件") },
                    leadingIcon = { MenuIcon(Icons.Upload) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )

                DropdownMenuItem(
                    text = { Text("上传目录") },
                    leadingIcon = { MenuIcon(Icons.Upload) },
                    modifier = itemModifier,
                    onClick = {
                        expanded = false
                        // TODO
                    }
                )
            }
        // }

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
            Text(text = size, modifier = Modifier.width(100.dp))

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
                onValueChange = {
                    viewModel.setUploaderLocalPath(it)
                },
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
                onValueChange = {
                    viewModel.setUploaderRemotePath(it)
                },
                modifier = Modifier.weight(1F),
            )
            Spacer(Modifier.width(Dimens.Layout.Space))
            XOutlineButton(
                onClick = {
                    viewModel.pushFileByUploader()
                }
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
