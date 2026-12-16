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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import kotlinx.coroutines.launch
import top.zoroli.ditv.core.data.entities.channel.ChannelGroupList.Companion.channelList
import top.zoroli.ditv.core.data.entities.iptvsource.IptvSource
import top.zoroli.ditv.core.data.entities.iptvsource.IptvSourceList
import top.zoroli.ditv.core.data.repositories.iptv.IptvRepository
import top.zoroli.ditv.core.data.utils.Constants
import top.zoroli.ditv.core.data.utils.Globals
import top.zoroli.ditv.tv.ui.material.CircularProgressIndicator
import top.zoroli.ditv.tv.ui.material.Drawer
import top.zoroli.ditv.tv.ui.material.DrawerPosition
import top.zoroli.ditv.tv.ui.material.LocalPopupManager
import top.zoroli.ditv.tv.ui.material.SimplePopup
import top.zoroli.ditv.tv.ui.material.Tag
import top.zoroli.ditv.tv.ui.material.TagDefaults
import top.zoroli.ditv.tv.ui.rememberChildPadding
import top.zoroli.ditv.tv.ui.screen.components.AppScaffoldHeaderBtn
import top.zoroli.ditv.tv.ui.screen.components.AppScreen
import top.zoroli.ditv.tv.ui.screen.push.PushContent
import top.zoroli.ditv.tv.ui.theme.MyTvTheme
import top.zoroli.ditv.tv.ui.utils.clickableNoIndication
import top.zoroli.ditv.tv.ui.utils.focusOnLaunched
import top.zoroli.ditv.tv.ui.utils.gridColumns
import top.zoroli.ditv.tv.ui.utils.handleKeyEvents
import top.zoroli.ditv.tv.ui.utils.ifElse
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SettingsIptvSourceScreen(
    modifier: Modifier = Modifier,
    currentIptvSourceProvider: () -> IptvSource = { IptvSource() },
    iptvSourceListProvider: () -> IptvSourceList = { IptvSourceList() },
    onSetCurrent: (IptvSource) -> Unit = {},
    onDelete: (IptvSource) -> Unit = {},
    onClearCache: (IptvSource) -> Unit = {},
    onAdd: (IptvSource) -> Unit = {},
    onBackPressed: () -> Unit = {},
) {
    val iptvSourceList = IptvSourceList(Constants.IPTV_SOURCE_LIST + iptvSourceListProvider())

    val coroutineScope = rememberCoroutineScope()
    val iptvSourceDetails = remember { mutableStateMapOf<Int, IptvSourceDetail>() }

    suspend fun refreshAll() {
        if (iptvSourceDetails.values.any { it == IptvSourceDetail.Loading }) return

        iptvSourceDetails.clear()
        iptvSourceList.forEach { source ->
            iptvSourceDetails[source.hashCode()] = IptvSourceDetail.Loading
        }

        iptvSourceList.forEach { iptvSource ->
            try {
                val channelGroupList = IptvRepository(iptvSource).getChannelGroupList(0)
                iptvSourceDetails[iptvSource.hashCode()] = IptvSourceDetail.Ready(
                    channelGroupCount = channelGroupList.size,
                    channelCount = channelGroupList.channelList.size,
                    lineCount = channelGroupList.channelList.sumOf { it.lineList.size },
                )
            } catch (_: Exception) {
                iptvSourceDetails[iptvSource.hashCode()] = IptvSourceDetail.Error
            }
        }
    }

    AppScreen(
        modifier = modifier,
        header = { Text("设置 / 直播源 / 自定义直播源") },
        headerExtra = {
            AppScaffoldHeaderBtn(
                title = "刷新全部",
                imageVector = Icons.Default.Refresh,
                onSelect = {
                    coroutineScope.launch {
                        refreshAll()
                    }
                },
            )
        },
        canBack = true,
        onBackPressed = onBackPressed,
    ) {
        SettingsIptvSourceContent(
            currentIptvSourceProvider = currentIptvSourceProvider,
            iptvSourceListProvider = { iptvSourceList },
            iptvSourceDetailsProvider = { iptvSourceDetails },
            onSetCurrent = onSetCurrent,
            onDelete = onDelete,
            onClearCache = onClearCache,
            onAdd = onAdd,
        )
    }
}

@Composable
private fun SettingsIptvSourceContent(
    modifier: Modifier = Modifier,
    currentIptvSourceProvider: () -> IptvSource = { IptvSource() },
    iptvSourceListProvider: () -> IptvSourceList = { IptvSourceList() },
    iptvSourceDetailsProvider: () -> Map<Int, IptvSourceDetail> = { emptyMap() },
    onSetCurrent: (IptvSource) -> Unit = {},
    onDelete: (IptvSource) -> Unit = {},
    onClearCache: (IptvSource) -> Unit = {},
    onAdd: (IptvSource) -> Unit = {},
) {
    val iptvSourceList = iptvSourceListProvider()

    val childPadding = rememberChildPadding()

    LazyColumn(
        modifier = modifier.padding(top = 10.dp),
        contentPadding = childPadding.copy(top = 10.dp).paddingValues,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(iptvSourceList) { iptvSource ->
            IptvSourceItem(
                iptvSourceProvider = { iptvSource },
                iptvSourceDetailProvider = {
                    iptvSourceDetailsProvider()[iptvSource.hashCode()] ?: IptvSourceDetail.None
                },
                isSelectedProvider = { currentIptvSourceProvider() == iptvSource },
                onSetCurrent = { onSetCurrent(iptvSource) },
                onDelete = { onDelete(iptvSource) },
                onClearCache = { onClearCache(iptvSource) },
            )
        }

        item {
            var addActionsVisible by remember { mutableStateOf(false) }

            ListItem(
                modifier = Modifier.handleKeyEvents(onSelect = { addActionsVisible = true }),
                headlineContent = { Text("添加其他直播源") },
                selected = false,
                onClick = {},
            )

            SimplePopup(
                visibleProvider = { addActionsVisible },
                onDismissRequest = { addActionsVisible = false },
            ) {
                IptvSourceAddActions(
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

@Composable
private fun IptvSourceItem(
    modifier: Modifier = Modifier,
    iptvSourceProvider: () -> IptvSource = { IptvSource() },
    iptvSourceDetailProvider: () -> IptvSourceDetail = { IptvSourceDetail.Loading },
    isSelectedProvider: () -> Boolean = { false },
    onSetCurrent: () -> Unit = {},
    onDelete: () -> Unit = {},
    onClearCache: () -> Unit = {},
) {
    val iptvSource = iptvSourceProvider()
    val iptvSourceDetail = iptvSourceDetailProvider()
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
        headlineContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(iptvSource.name)

                Tag(
                    if (iptvSource.isLocal) "本地" else "远程",
                    colors = TagDefaults.colors(
                        containerColor = LocalContentColor.current.copy(0.1f)
                    ),
                )

                if (!iptvSource.transformJs.isNullOrEmpty()) {
                    Tag(
                        "转换JS",
                        colors = TagDefaults.colors(
                            containerColor = LocalContentColor.current.copy(0.1f)
                        ),
                    )
                }
            }
        },
        supportingContent = {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(iptvSource.url)

                if (iptvSourceDetail is IptvSourceDetail.Ready) {
                    Text(
                        listOf(
                            "共${iptvSourceDetail.channelGroupCount}个分组",
                            "${iptvSourceDetail.channelCount}个频道",
                            "${iptvSourceDetail.lineCount}条线路"
                        ).joinToString("，")
                    )
                }
            }
        },
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                }

                when (iptvSourceDetail) {
                    is IptvSourceDetail.Loading -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 3.dp,
                        color = LocalContentColor.current,
                        trackColor = MaterialTheme.colorScheme.surface.copy(0.1f),
                    )

                    is IptvSourceDetail.Error -> Icon(
                        Icons.Default.Error,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )

                    else -> Unit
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
        SettingsIptvSourceActions(
            iptvSourceProvider = { iptvSource },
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
private fun SettingsIptvSourceActions(
    modifier: Modifier = Modifier,
    currentIptvSourceProvider: () -> IptvSource = { IptvSource() },
    iptvSourceProvider: () -> IptvSource = { IptvSource() },
    onDismissRequest: () -> Unit = {},
    onSetCurrent: () -> Unit = {},
    onDelete: () -> Unit = {},
    onClearCache: () -> Unit = {},
) {
    val currentIptvSource = currentIptvSourceProvider()
    val iptvSource = iptvSourceProvider()

    Drawer(
        modifier = modifier.width(5.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                iptvSource.name,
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
                SettingsIptvSourceActionItem(
                    title = "设为当前",
                    imageVector = Icons.Outlined.Add,
                    onSelected = onSetCurrent,
                    disabled = currentIptvSource == iptvSource,
                    modifier = Modifier.focusOnLaunched(),
                )
            }

            item {
                SettingsIptvSourceActionItem(
                    title = "删除",
                    imageVector = Icons.Outlined.DeleteOutline,
                    onSelected = onDelete,
                )
            }

            item {
                SettingsIptvSourceActionItem(
                    title = "清除缓存",
                    imageVector = Icons.Outlined.ClearAll,
                    onSelected = onClearCache,
                )
            }

            item {
                SettingsIptvSourceActionItem(
                    title = "返回",
                    imageVector = Icons.Outlined.ArrowBackIosNew,
                    onSelected = onDismissRequest,
                )
            }
        }
    }
}

@Composable
private fun SettingsIptvSourceActionItem(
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
private fun IptvSourceAddActions(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onAdd: (IptvSource) -> Unit = {},
) {
    val context = LocalContext.current

    var manualAddVisible by remember { mutableStateOf(false) }
    var filePickVisible by remember { mutableStateOf(false) }
    var qrVisible by remember { mutableStateOf(false) }

    Drawer(
        modifier = modifier.width(5.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                "添加其他直播源",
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
                IptvSourceAddActionItem(
                    title = "扫码添加",
                    imageVector = Icons.Outlined.QrCode,
                    onSelected = { qrVisible = true },
                    modifier = Modifier.focusOnLaunched(),
                )
            }

            item {
                IptvSourceAddActionItem(
                    title = "手动添加",
                    imageVector = Icons.Outlined.Edit,
                    onSelected = { manualAddVisible = true },
                )
            }

            item {
                IptvSourceAddActionItem(
                    title = "选择文件",
                    imageVector = Icons.Outlined.Folder,
                    onSelected = { filePickVisible = true },
                )
            }

            item {
                IptvSourceAddActionItem(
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
        IptvSourceManualAddContent(
            onDismissRequest = { manualAddVisible = false },
            onAdd = onAdd,
        )
    }

    SimplePopup(
        visibleProvider = { filePickVisible },
        onDismissRequest = { filePickVisible = false },
    ) {
        IptvSourceFilePickContent(
            onDismissRequest = { filePickVisible = false },
            onAdd = onAdd,
        )
    }
}

@Composable
private fun IptvSourceAddActionItem(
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
private fun IptvSourceManualAddContent(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onAdd: (IptvSource) -> Unit = {},
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    Drawer(
        modifier = modifier.width(7.gridColumns()),
        onDismissRequest = onDismissRequest,
        position = DrawerPosition.Center,
        header = {
            Text(
                "手动添加直播源",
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
            AddField(
                label = "名称（可选）",
                value = name,
                placeholder = "留空则以当前时间命名",
                keyboardType = KeyboardType.Text,
                onValueChange = { name = it },
            )

            AddField(
                label = "链接",
                value = url,
                placeholder = "直播源链接（支持 m3u、txt）",
                keyboardType = KeyboardType.Uri,
                onValueChange = { url = it },
            )

            AddActionsRow(
                onCancel = onDismissRequest,
                onConfirm = {
                    val trimmedUrl = url.trim()
                    if (trimmedUrl.isNotEmpty()) {
                        val finalName = name.trim().ifBlank {
                            "添加于${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(System.currentTimeMillis())}"
                        }
                        onAdd(IptvSource(name = finalName, url = trimmedUrl))
                    }
                },
            )
        }
    }
}

@Composable
private fun IptvSourceFilePickContent(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit = {},
    onAdd: (IptvSource) -> Unit = {},
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var filePath by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            fileName = runCatching { queryDisplayName(context, uri) }.getOrDefault("")
            // 复制到应用私有目录，持久化访问，落库为本地文件路径
            val dst = java.io.File(
                Globals.fileDir,
                "iptv_source_local_${System.currentTimeMillis()}.${fileName.substringAfterLast('.', "txt")}"
            )
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dst.outputStream().use { output -> input.copyTo(output) }
                }
                filePath = dst.absolutePath
            }.onFailure {
                // 复制失败则直接引用 content uri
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
            AddFileField(
                label = "文件（m3u / txt）",
                fileName = fileName,
                placeholder = "点击唤起系统文件选择器",
                onSelect = {
                    launcher.launch(arrayOf("text/plain", "audio/x-mpegurl", "application/octet-stream"))
                },
            )

            AddField(
                label = "名称（可选）",
                value = name,
                placeholder = "留空则以当前时间命名",
                keyboardType = KeyboardType.Text,
                onValueChange = { name = it },
            )

            AddActionsRow(
                onCancel = onDismissRequest,
                onConfirm = {
                    if (filePath.isNotEmpty()) {
                        val finalName = name.trim().ifBlank {
                            "添加于${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(System.currentTimeMillis())}"
                        }
                        onAdd(IptvSource(name = finalName, url = filePath, isLocal = true))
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
private fun AddField(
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
private fun AddFileField(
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
private fun AddActionsRow(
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
        AddActionButton(
            title = "取消",
            containerColor = colorScheme.surfaceVariant,
            contentColor = colorScheme.onSurface,
            onSelect = onCancel,
        )
        Spacer(Modifier.width(12.dp))
        AddActionButton(
            title = "添加",
            containerColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            onSelect = onConfirm,
        )
    }
}

@Composable
private fun AddActionButton(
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

private sealed interface IptvSourceDetail {
    data object None : IptvSourceDetail
    data object Loading : IptvSourceDetail
    data object Error : IptvSourceDetail
    data class Ready(
        val channelGroupCount: Int,
        val channelCount: Int,
        val lineCount: Int,
    ) : IptvSourceDetail
}

@Preview
@Composable
private fun SettingsIptvSourceItemPreview() {
    MyTvTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            IptvSourceItem(
                iptvSourceProvider = { IptvSource.EXAMPLE },
            )

            IptvSourceItem(
                iptvSourceProvider = { IptvSource.EXAMPLE },
                iptvSourceDetailProvider = { IptvSourceDetail.Ready(10, 100, lineCount = 1000) },
            )

            IptvSourceItem(
                iptvSourceProvider = { IptvSource.EXAMPLE },
                iptvSourceDetailProvider = { IptvSourceDetail.Error },
            )

            IptvSourceItem(
                iptvSourceProvider = { IptvSource.EXAMPLE },
                isSelectedProvider = { true },
            )

            IptvSourceItem(
                modifier = Modifier.focusOnLaunched(),
                iptvSourceProvider = { IptvSource.EXAMPLE },
                iptvSourceDetailProvider = { IptvSourceDetail.Error },
                isSelectedProvider = { true },
            )
        }
    }
}

@Preview
@Composable
private fun SettingsIptvSourceActionsPreview() {
    MyTvTheme {
        SettingsIptvSourceActions()
    }
}

@Preview(device = "id:Android TV (720p)")
@Composable
private fun SettingsIptvSourceScreenPreview() {
    MyTvTheme {
        SettingsIptvSourceScreen(
            currentIptvSourceProvider = { IptvSourceList.EXAMPLE.first() },
            iptvSourceListProvider = { IptvSourceList.EXAMPLE },
            onSetCurrent = {},
        )
    }
}