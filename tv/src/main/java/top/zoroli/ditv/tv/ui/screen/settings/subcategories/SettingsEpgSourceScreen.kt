package top.zoroli.ditv.tv.ui.screen.settings.subcategories

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.LocalTextStyle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import top.zoroli.ditv.core.data.entities.epgsource.EpgSource
import top.zoroli.ditv.core.data.entities.epgsource.EpgSourceList
import top.zoroli.ditv.core.data.utils.Constants
import top.zoroli.ditv.core.data.utils.Globals
import top.zoroli.ditv.tv.ui.material.Drawer
import top.zoroli.ditv.tv.ui.material.DrawerPosition
import top.zoroli.ditv.tv.ui.material.LocalPopupManager
import top.zoroli.ditv.tv.ui.material.SimplePopup
import top.zoroli.ditv.tv.ui.rememberChildPadding
import top.zoroli.ditv.tv.ui.screen.components.AppScreen
import top.zoroli.ditv.tv.ui.screen.push.PushContent
import top.zoroli.ditv.tv.ui.screen.settings.settingsVM
import top.zoroli.ditv.tv.ui.theme.MyTvTheme
import top.zoroli.ditv.tv.ui.utils.clickableNoIndication
import top.zoroli.ditv.tv.ui.utils.focusOnLaunched
import top.zoroli.ditv.tv.ui.utils.gridColumns
import top.zoroli.ditv.tv.ui.utils.handleKeyEvents
import top.zoroli.ditv.tv.ui.utils.ifElse
import top.zoroli.ditv.tv.ui.utils.saveFocusRestorer
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SettingsEpgSourceScreen(
    modifier: Modifier = Modifier,
    currentEpgSourceProvider: () -> EpgSource = { EpgSource() },
    epgSourceListProvider: () -> EpgSourceList = { EpgSourceList() },
    onSetCurrent: (EpgSource) -> Unit = {},
    onDelete: (EpgSource) -> Unit = {},
    onClearCache: (EpgSource) -> Unit = {},
    onAdd: (EpgSource) -> Unit = {},
    onBackPressed: () -> Unit = {},
) {
    val epgSourceList = Constants.EPG_SOURCE_LIST + epgSourceListProvider()

    val childPadding = rememberChildPadding()
    val listState = rememberLazyListState()
    val firstItemFocusRequester = remember { FocusRequester() }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    AppScreen(
        modifier = modifier,
        header = { Text("设置 / 节目单 / 自定义节目单") },
        canBack = true,
        onBackPressed = onBackPressed,
    ) {
        LazyColumn(
            modifier = Modifier
                .ifElse(
                    settingsVM.uiFocusOptimize,
                    Modifier.saveFocusRestorer { firstItemFocusRequester }
                )
                .padding(top = 10.dp),
            state = listState,
            contentPadding = childPadding.copy(top = 10.dp).paddingValues,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(epgSourceList) { index, epgSource ->
                EpgSourceItem(
                    modifier = Modifier
                        .ifElse(
                            index == 0,
                            Modifier
                                .focusRequester(firstItemFocusRequester)
                                .onFocusChanged { isFirstItemFocused = it.isFocused },
                        ),
                    epgSourceProvider = { epgSource },
                    isSelectedProvider = { currentEpgSourceProvider() == epgSource },
                    onSetCurrent = { onSetCurrent(epgSource) },
                    onDelete = { onDelete(epgSource) },
                    onClearCache = { onClearCache(epgSource) },
                )
            }

            item {
                var addActionsVisible by remember { mutableStateOf(false) }

                ListItem(
                    modifier = Modifier.handleKeyEvents(onSelect = { addActionsVisible = true }),
                    headlineContent = { Text("添加其他节目单") },
                    selected = false,
                    onClick = {},
                )

                SimplePopup(
                    visibleProvider = { addActionsVisible },
                    onDismissRequest = { addActionsVisible = false },
                ) {
                    EpgSourceAddActions(
                        onDismissRequest = { addActionsVisible = false },
                        onAdd = { source ->
                            onAdd(source)
                            addActionsVisible = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun EpgSourceItem(
    modifier: Modifier = Modifier,
    epgSourceProvider: () -> EpgSource = { EpgSource() },
    isSelectedProvider: () -> Boolean = { false },
    onSetCurrent: () -> Unit = {},
    onDelete: () -> Unit = {},
    onClearCache: () -> Unit = {},
) {
    val epgSource = epgSourceProvider()
    val isSelected = isSelectedProvider()

    val popupManager = LocalPopupManager.current
    val focusRequester = remember { FocusRequester() }

    var actionsVisible by remember { mutableStateOf(false) }

    ListItem(
        modifier = modifier
            .focusRequester(focusRequester)
            .handleKeyEvents(
                onSelect = {
                    popupManager.push(focusRequester, true)
                    actionsVisible = true
                },
                onLongSelect = {
                    popupManager.push(focusRequester, true)
                    actionsVisible = true
                },
            ),
        headlineContent = { Text(epgSource.name) },
        supportingContent = { Text(epgSource.url) },
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                }
            }
        },
        selected = false,
        onClick = {},
    )

    SimplePopup(
        visibleProvider = { actionsVisible },
        onDismissRequest = { actionsVisible = false },
    ) {
        SettingsEpgSourceActions(
            epgSourceProvider = { epgSource },
            onDismissRequest = { actionsVisible = false },
            onSetCurrent = {
                onSetCurrent()
                actionsVisible = false
            },
            onDelete = {
                onDelete()
                actionsVisible = false
            },
            onClearCache = {
                onClearCache()
                actionsVisible = false
            },
        )
    }
}

@Composable
private fun SettingsEpgSourceActions(
    modifier: Modifier = Modifier,
    currentEpgSourceProvider: () -> EpgSource = { EpgSource() },
    epgSourceProvider: () -> EpgSource = { EpgSource() },
    onDismissRequest: () -> Unit = {},
    onSetCurrent: () -> Unit = {},
    onDelete: () -> Unit = {},
    onClearCache: () -> Unit = {},
) {
    val currentEpgSource = currentEpgSourceProvider()
    val epgSource = epgSourceProvider()

    Drawer(
        modifier = modifier.width(5.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                epgSource.name,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SettingsEpgSourceActionItem(
                    title = "设为当前",
                    imageVector = Icons.Outlined.Add,
                    onSelected = onSetCurrent,
                    disabled = currentEpgSource == epgSource,
                    modifier = Modifier.focusOnLaunched(),
                )
            }

            item {
                SettingsEpgSourceActionItem(
                    title = "删除",
                    imageVector = Icons.Outlined.DeleteOutline,
                    onSelected = onDelete,
                )
            }

            item {
                SettingsEpgSourceActionItem(
                    title = "清除缓存",
                    imageVector = Icons.Outlined.ClearAll,
                    onSelected = onClearCache,
                )
            }

            item {
                SettingsEpgSourceActionItem(
                    title = "返回",
                    imageVector = Icons.Outlined.ArrowBackIosNew,
                    onSelected = onDismissRequest,
                )
            }
        }
    }
}

@Composable
private fun SettingsEpgSourceActionItem(
    modifier: Modifier = Modifier,
    title: String,
    imageVector: ImageVector,
    onSelected: () -> Unit = {},
    disabled: Boolean = false,
) {
    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .ifElse(
                !disabled,
                Modifier.handleKeyEvents(onSelect = onSelected),
            ),
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(0.1f),
        ),
        selected = false,
        onClick = {},
        leadingContent = { Icon(imageVector, contentDescription = null) },
        headlineContent = { Text(title) },
        enabled = !disabled,
    )
}

@Composable
private fun EpgSourceAddActions(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onAdd: (EpgSource) -> Unit = {},
) {
    var manualAddVisible by remember { mutableStateOf(false) }
    var filePickVisible by remember { mutableStateOf(false) }
    var qrVisible by remember { mutableStateOf(false) }

    Drawer(
        modifier = modifier.width(5.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                "添加其他节目单",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                EpgSourceAddActionItem(
                    title = "扫码添加",
                    imageVector = Icons.Outlined.QrCode,
                    onSelected = { qrVisible = true },
                    modifier = Modifier.focusOnLaunched(),
                )
            }

            item {
                EpgSourceAddActionItem(
                    title = "手动添加",
                    imageVector = Icons.Outlined.Edit,
                    onSelected = { manualAddVisible = true },
                )
            }

            item {
                EpgSourceAddActionItem(
                    title = "选择文件",
                    imageVector = Icons.Outlined.Folder,
                    onSelected = { filePickVisible = true },
                )
            }

            item {
                EpgSourceAddActionItem(
                    title = "返回",
                    imageVector = Icons.Outlined.ArrowBackIosNew,
                    onSelected = onDismissRequest,
                )
            }
        }
    }

    SimplePopup(
        visibleProvider = { qrVisible },
        onDismissRequest = { qrVisible = false },
    ) {
        PushContent()
    }

    SimplePopup(
        visibleProvider = { manualAddVisible },
        onDismissRequest = { manualAddVisible = false },
    ) {
        EpgSourceManualAddContent(
            onDismissRequest = { manualAddVisible = false },
            onAdd = onAdd,
        )
    }

    SimplePopup(
        visibleProvider = { filePickVisible },
        onDismissRequest = { filePickVisible = false },
    ) {
        EpgSourceFilePickContent(
            onDismissRequest = { filePickVisible = false },
            onAdd = onAdd,
        )
    }
}

@Composable
private fun EpgSourceAddActionItem(
    modifier: Modifier = Modifier,
    title: String,
    imageVector: ImageVector,
    onSelected: () -> Unit = {},
) {
    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .handleKeyEvents(onSelect = onSelected),
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(0.1f),
        ),
        selected = false,
        onClick = {},
        leadingContent = { Icon(imageVector, contentDescription = null) },
        headlineContent = { Text(title) },
    )
}

@Composable
private fun EpgSourceManualAddContent(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onAdd: (EpgSource) -> Unit = {},
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    Drawer(
        modifier = modifier.width(7.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                "手动添加节目单",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EpgAddField(
                label = "名称（可选）",
                value = name,
                placeholder = "留空则以当前时间命名",
                keyboardType = KeyboardType.Text,
                onValueChange = { name = it },
            )

            EpgAddField(
                label = "链接",
                value = url,
                placeholder = "节目单链接（支持 xml、xml.gz）",
                keyboardType = KeyboardType.Uri,
                onValueChange = { url = it },
            )

            EpgAddActionsRow(
                onCancel = onDismissRequest,
                onConfirm = {
                    val trimmedUrl = url.trim()
                    if (trimmedUrl.isNotEmpty()) {
                        val finalName = name.trim().ifBlank {
                            "添加于${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(System.currentTimeMillis())}"
                        }
                        onAdd(EpgSource(name = finalName, url = trimmedUrl))
                    }
                },
            )
        }
    }
}

@Composable
private fun EpgSourceFilePickContent(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onAdd: (EpgSource) -> Unit = {},
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var filePath by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            fileName = queryDisplayName(context, uri)
            val dst = java.io.File(
                Globals.fileDir,
                "epg_source_local_${System.currentTimeMillis()}.${fileName.substringAfterLast('.', "xml")}"
            )
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dst.outputStream().use { output -> input.copyTo(output) }
                }
                filePath = dst.absolutePath
            }.onFailure {
                filePath = uri.toString()
            }
        }
    }

    Drawer(
        modifier = modifier.width(7.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                "选择文件",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EpgAddFileField(
                label = "文件（xml / xml.gz）",
                fileName = fileName,
                placeholder = "点击唤起系统文件选择器",
                onSelect = {
                    launcher.launch(
                        arrayOf("text/xml", "application/xml", "application/octet-stream")
                    )
                },
            )

            EpgAddField(
                label = "名称（可选）",
                value = name,
                placeholder = "留空则以当前时间命名",
                keyboardType = KeyboardType.Text,
                onValueChange = { name = it },
            )

            EpgAddActionsRow(
                onCancel = onDismissRequest,
                onConfirm = {
                    if (filePath.isNotEmpty()) {
                        val finalName = name.trim().ifBlank {
                            "添加于${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(System.currentTimeMillis())}"
                        }
                        onAdd(EpgSource(name = finalName, url = filePath))
                    }
                },
            )
        }
    }
}

private fun queryDisplayName(context: android.content.Context, uri: android.net.Uri): String {
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index) else ""
            } else {
                ""
            }
        } ?: ""
    }.getOrDefault("")
}

@Composable
private fun EpgAddField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    placeholder: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            label,
            fontSize = 13.sp,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusable()
                .onFocusChanged { focused = it.isFocused }
                .background(colorScheme.surface, RoundedCornerShape(10.dp))
                .ifElse(
                    focused,
                    Modifier.padding(start = 11.dp, top = 9.dp, bottom = 9.dp, end = 11.dp),
                    Modifier.padding(12.dp),
                ),
            textStyle = TextStyle(
                color = colorScheme.onSurface,
                fontSize = 16.sp,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Done,
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            fontSize = 16.sp,
                            color = colorScheme.onSurfaceVariant.copy(0.5f),
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
private fun EpgAddFileField(
    modifier: Modifier = Modifier,
    label: String,
    fileName: String,
    placeholder: String,
    onSelect: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            label,
            fontSize = 13.sp,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .handleKeyEvents(onSelect = onSelect)
                .clickableNoIndication { onSelect() }
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .background(colorScheme.surface, RoundedCornerShape(10.dp))
                .padding(12.dp),
        ) {
            if (fileName.isEmpty()) {
                Text(
                    placeholder,
                    fontSize = 16.sp,
                    color = colorScheme.onSurfaceVariant.copy(0.5f),
                )
            } else {
                Text(
                    fileName,
                    fontSize = 16.sp,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EpgAddActionsRow(
    modifier: Modifier = Modifier,
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EpgAddActionButton(
            title = "取消",
            containerColor = colorScheme.surfaceVariant,
            contentColor = colorScheme.onSurface,
            onSelect = onCancel,
        )
        Spacer(Modifier.width(12.dp))
        EpgAddActionButton(
            title = "添加",
            containerColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            onSelect = onConfirm,
        )
    }
}

@Composable
private fun EpgAddActionButton(
    modifier: Modifier = Modifier,
    title: String,
    containerColor: Color,
    contentColor: Color,
    onSelect: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    val resolvedContainerColor = remember(focused, containerColor, contentColor) {
        if (focused) colorScheme.onSurface else containerColor
    }
    val resolvedContentColor = remember(focused, containerColor, contentColor) {
        if (focused) colorScheme.surface else contentColor
    }

    CompositionLocalProvider(
        LocalContentColor provides resolvedContentColor,
        LocalTextStyle provides MaterialTheme.typography.labelLarge,
    ) {
        Box(
            modifier = modifier
                .handleKeyEvents(onSelect = onSelect)
                .clickableNoIndication { onSelect() }
                .onFocusChanged { focused = it.isFocused }
                .focusable()
                .background(resolvedContainerColor, CircleShape)
                .padding(horizontal = 22.dp, vertical = 8.dp),
        ) {
            Text(title)
        }
    }
}

@Preview
@Composable
private fun EpgSourceItemPreview() {
    MyTvTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            EpgSourceItem(
                epgSourceProvider = { EpgSource.EXAMPLE },
            )


            EpgSourceItem(
                epgSourceProvider = { EpgSource.EXAMPLE },
                isSelectedProvider = { true },
            )

            EpgSourceItem(
                modifier = Modifier.focusOnLaunched(),
                epgSourceProvider = { EpgSourceList.EXAMPLE.first() },
                isSelectedProvider = { true },
            )
        }
    }
}

@Preview
@Composable
private fun SettingsEpgSourceActionsPreview() {
    MyTvTheme {
        SettingsEpgSourceActions()
    }
}

@Preview(device = "id:Android TV (720p)")
@Composable
private fun SettingsEpgSourceScreenPreview() {
    MyTvTheme {
        SettingsEpgSourceScreen(
            currentEpgSourceProvider = { EpgSourceList.EXAMPLE.first() },
            epgSourceListProvider = { EpgSourceList.EXAMPLE },
        )
    }
}