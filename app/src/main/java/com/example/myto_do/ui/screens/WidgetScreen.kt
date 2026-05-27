package com.example.myto_do.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myto_do.ui.theme.*
import com.example.myto_do.data.AppPreferences
import java.util.*

// 预设组件样式
data class WidgetStyle(
    val id: String,
    val name: String,
    val themeColor: Color,
    val bgColor: Color,
    val fontColor: Color,
    val borderColor: Color,
    val borderWidth: Int = 0,
    val fontSize: Int = 14,
    val isDarkTheme: Boolean = true,
    val emoji: String = "✈️",
    val bgImageUri: String? = null,
    val bgOpacity: Float = 1f,
    val items: List<WidgetTodo> = emptyList()
)

data class WidgetTodo(
    val text: String,
    val isDone: Boolean = false,
    val emoji: String = "📋"
)

val PRESET_STYLES = listOf(
    WidgetStyle(
        id = "classic",
        name = "经典简约",
        themeColor = Primary,
        bgColor = DarkSurface,
        fontColor = TextPrimary,
        borderColor = Color.Transparent,
        items = listOf(
            WidgetTodo("晨间阅读", isDone = true, emoji = "📚"),
            WidgetTodo("团队周会", isDone = false, emoji = "💼"),
            WidgetTodo("午间健身", isDone = false, emoji = "🚴"),
            WidgetTodo("每日基金收益", isDone = false, emoji = "📊"),
            WidgetTodo("系统设计面试", isDone = false, emoji = "💻"),
        )
    ),
    WidgetStyle(
        id = "warm",
        name = "温暖活力",
        themeColor = Amber,
        bgColor = Color(0xFF2A2015),
        fontColor = Color(0xFFFFE0B2),
        borderColor = Amber.copy(alpha = 0.4f),
        borderWidth = 1,
        items = listOf(
            WidgetTodo("晨间阅读", isDone = true, emoji = "📚"),
            WidgetTodo("下午茶时间", isDone = false, emoji = "☕"),
            WidgetTodo("散步 30 分钟", isDone = false, emoji = "🧘"),
            WidgetTodo("写日记", isDone = false, emoji = "📝"),
        )
    ),
    WidgetStyle(
        id = "fresh",
        name = "清新绿意",
        themeColor = Green,
        bgColor = Color(0xFF1A2A1A),
        fontColor = Color(0xFFB9F6CA),
        borderColor = Green.copy(alpha = 0.3f),
        borderWidth = 1,
        items = listOf(
            WidgetTodo("晨间阅读", isDone = true, emoji = "📚"),
            WidgetTodo("跑步 5 公里", isDone = false, emoji = "🏃"),
            WidgetTodo("健康饮食计划", isDone = true, emoji = "🍎"),
            WidgetTodo("冥想 10 分钟", isDone = false, emoji = "🧘"),
            WidgetTodo("整理桌面", isDone = false, emoji = "🔧"),
        )
    )
)


// Emoji 分类
data class EmojiCategory(val name: String, val emojis: List<String>)

val EMOJI_CATEGORIES = listOf(
    EmojiCategory("表情", listOf("😀", "😁", "😎", "😊", "🙂", "🙌", "👍", "❤️", "💙", "🔥", "⭐", "✨")),
    EmojiCategory("食物", listOf("☕", "🍚", "🍔", "🍞", "🍕", "🍩", "🍦", "🍯", "🍺", "🥤", "🍭", "🍎")),
    EmojiCategory("办公", listOf("📋", "💻", "📝", "✂️", "📊", "🔍", "📣", "✏️", "📰", "🏠", "💼", "🔑")),
    EmojiCategory("旅行", listOf("✈️", "🛷", "🚗", "🚢", "⛵", "🏖️", "🏝️", "🗻", "🌊", "☀️", "🌟", "🌋")),
    EmojiCategory("娱乐", listOf("⚽", "🎵", "🎶", "🎸", "🎮", "📸", "🎪", "🎭", "🧘", "🚴", "🏄", "⛱️")),
    EmojiCategory("物品", listOf("🖥️", "📱", "🔎", "💡", "🛑", "🔧", "🔩", "📚", "📹", "⌚️", "📎", "🛠️"))
)

// 基础颜色选项
val BG_COLORS = listOf(
    DarkSurface, Color(0xFF2A2015), Color(0xFF1A2A1A), Color(0xFF2A1A2A),
    Color(0xFF1A2030), Color(0xFF302520), Color(0xFF0D1117), Color(0xFF1C1917)
)

val FONT_COLORS = listOf(
    TextPrimary, Amber, Green, Red, Color(0xFF06B6D4), Color(0xFFEC4899),
    Color(0xFFE0E0FF), Color(0xFFFFF8E1), Color(0xFFE8F5E9)
)

val BORDER_COLORS = listOf(
    Color.Transparent, Primary.copy(alpha = 0.5f), Amber.copy(alpha = 0.5f),
    Green.copy(alpha = 0.5f), Red.copy(alpha = 0.5f), TextPrimary.copy(alpha = 0.3f),
    Color(0xFF06B6D4).copy(alpha = 0.5f), Color(0xFFEC4899).copy(alpha = 0.5f)
)

// ==================== 持久化转换 ====================

fun WidgetStyle.toData() = AppPreferences.WidgetStyleData(
    id = id, name = name,
    themeColor = themeColor.value.toLong(), bgColor = bgColor.value.toLong(),
    fontColor = fontColor.value.toLong(), borderColor = borderColor.value.toLong(),
    borderWidth = borderWidth, isDarkTheme = isDarkTheme,
    bgImageUri = bgImageUri, bgOpacity = bgOpacity,
    items = items.map { AppPreferences.WidgetItem(it.text, it.isDone, it.emoji) }
)

fun AppPreferences.WidgetStyleData.toWidgetStyle() = WidgetStyle(
    id = id, name = name,
    themeColor = Color(themeColor.toULong()), bgColor = Color(bgColor.toULong()),
    fontColor = Color(fontColor.toULong()), borderColor = Color(borderColor.toULong()),
    borderWidth = borderWidth, isDarkTheme = isDarkTheme,
    bgImageUri = bgImageUri, bgOpacity = bgOpacity,
    items = items.map { WidgetTodo(it.text, it.isDone, it.emoji) }
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetScreen(onBack: () -> Unit, prefs: com.example.myto_do.data.AppPreferences, repository: com.example.myto_do.data.TodoRepository) {
    // 当前配置状态
    val allStylesInit = remember {
        val saved = prefs.loadWidgetStyles().map { it.toWidgetStyle() }
        PRESET_STYLES + saved
    }
    var selectedStyleIndex by remember { mutableIntStateOf(prefs.loadActiveStyleIndex()) }
    var customToday by remember { mutableStateOf("My Today") }
    // 从本地加载已保存的样式
    var savedStyles by remember {
        mutableStateOf(prefs.loadWidgetStyles().map { it.toWidgetStyle() })
    }
    // 当前正在编辑的样式（独立于 savedStyles，修改不会自动创建新样式）
    var currentStyle by remember {
        val savedItems = prefs.loadActiveStyleItems()
        val baseStyle = allStylesInit.getOrElse(selectedStyleIndex) { PRESET_STYLES.first() }
        mutableStateOf(
            if (savedItems != null)
                baseStyle.copy(items = savedItems.map { WidgetTodo(it.text, it.isDone, it.emoji) })
            else baseStyle
        )
    }

    // 获取当日待办事项，转为 WidgetTodo
    val todayKey = com.example.myto_do.model.DateKey.fromDate(java.util.Date())
    val todayTodos = repository.getTodos(todayKey)
    // tag → emoji 映射
    fun tagToEmoji(tag: String) = when (tag) {
        "work" -> "💼"
        "health" -> "🧘"
        "personal" -> "📝"
        else -> "📋"
    }
    val todayWidgetItems = todayTodos.map {
        WidgetTodo(text = it.text, isDone = it.isDone, emoji = tagToEmoji(it.tag))
    }

    // 首次进入时将当日待办同步到 currentStyle（仅在没有已保存的编辑状态时）
    var itemsSynced by remember { mutableStateOf(false) }
    LaunchedEffect(todayWidgetItems) {
        if (!itemsSynced && todayWidgetItems.isNotEmpty() && prefs.loadActiveStyleItems() == null) {
            currentStyle = currentStyle.copy(items = todayWidgetItems)
            itemsSynced = true
        }
    }

    // 预览始终使用 currentStyle.items（emoji 修改会通过 onStyleUpdate 更新它）
    val previewItems = currentStyle.items.ifEmpty { todayWidgetItems }

    // 活跃配置面板
    var activeConfig by remember { mutableStateOf("") }

    // 重命名对话框状态
    var renamingStyleId by remember { mutableStateOf<String?>(null) }
    var renamingText by remember { mutableStateOf("") }

    // 从预设或已保存的样式中获取展示列表
    val allStyles = remember(savedStyles) {
        PRESET_STYLES + savedStyles
    }

    // 每当 savedStyles 变化时自动保存到本地
    LaunchedEffect(savedStyles) {
        prefs.saveWidgetStyles(savedStyles.map { it.toData() })
    }

    // 保存当前选中的样式索引
    LaunchedEffect(selectedStyleIndex) {
        prefs.saveActiveStyleIndex(selectedStyleIndex)
    }

    // 保存当前编辑样式的待办事项（emoji 变更等）
    LaunchedEffect(currentStyle.items) {
        prefs.saveActiveStyleItems(
            currentStyle.items.map { AppPreferences.WidgetItem(it.text, it.isDone, it.emoji) }
        )
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // 顶栏
        TopAppBar(
            title = {
                Text("桌面小组件", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = TextSecondary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
        )

        // 可滚动的内容区域
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // 上方：左右布局（预览 + 配置）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 左侧：小组件预览
                WidgetPreview(
                    style = currentStyle,
                    customToday = customToday,
                    items = previewItems,
                    modifier = Modifier.weight(1f)
                )

                // 右侧：配置面板
                WidgetConfigPanel(
                    style = currentStyle,
                    customToday = customToday,
                    onTodayChange = { customToday = it },
                    activeConfig = activeConfig,
                    onConfigSelected = { activeConfig = if (activeConfig == it) "" else it },
                    onStyleUpdate = { updated ->
                        currentStyle = updated
                        if (selectedStyleIndex >= PRESET_STYLES.size) {
                            val customIdx = selectedStyleIndex - PRESET_STYLES.size
                            savedStyles = savedStyles.mapIndexed { i, s ->
                                if (i == customIdx) updated else s
                            }
                        }
                    },
                    onSaveToWidget = {
                        val newStyle = currentStyle.copy(
                            id = "custom_${System.currentTimeMillis()}",
                            name = "自定义 ${savedStyles.size + 1}"
                        )
                        savedStyles = savedStyles + newStyle
                        selectedStyleIndex = PRESET_STYLES.size + savedStyles.size - 1
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 配置详情面板（展开态）
            if (activeConfig.isNotEmpty()) {
                ConfigDetailPanel(
                    activeConfig = activeConfig,
                    style = currentStyle,
                    customToday = customToday,
                    onTodayChange = { customToday = it },
                    onStyleUpdate = { updated ->
                        currentStyle = updated
                        if (selectedStyleIndex >= PRESET_STYLES.size) {
                            val customIdx = selectedStyleIndex - PRESET_STYLES.size
                            savedStyles = savedStyles.mapIndexed { i, s ->
                                if (i == customIdx) updated else s
                            }
                        }
                    },
                    onDismiss = { activeConfig = "" },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 下方：预设样式卡片轮播
            Text(
                "组件样式",
                fontSize = 14.sp,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(start = 20.dp, bottom = 10.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(allStyles) { index, style ->
                    val isCustom = index >= PRESET_STYLES.size
                    StyleCard(
                        style = style,
                        isSelected = index == selectedStyleIndex,
                        onClick = {
                            selectedStyleIndex = index
                            currentStyle = style
                            activeConfig = ""
                        },
                        onDelete = if (isCustom) {
                            {
                                val customIdx = index - PRESET_STYLES.size
                                savedStyles = savedStyles.filterIndexed { i, _ -> i != customIdx }
                                selectedStyleIndex = 0
                                currentStyle = PRESET_STYLES.first()
                                activeConfig = ""
                            }
                        } else null,
                        onRename = if (isCustom) {
                            {
                                renamingStyleId = style.id
                                renamingText = style.name
                            }
                        } else null
                    )
                }

                // 添加新卡片按钮
                item {
                    AddStyleCard(onClick = {
                        val newStyle = currentStyle.copy(
                            id = "custom_${savedStyles.size}",
                            name = "自定义 ${savedStyles.size + 1}"
                        )
                        savedStyles = savedStyles + newStyle
                        selectedStyleIndex = PRESET_STYLES.size + savedStyles.size - 1
                    })
                }
            }

            // 重命名对话框
            if (renamingStyleId != null) {
                AlertDialog(
                    onDismissRequest = { renamingStyleId = null },
                    title = { Text("修改样式名称", fontSize = 16.sp) },
                    text = {
                        OutlinedTextField(
                            value = renamingText,
                            onValueChange = { renamingText = it },
                            singleLine = true,
                            label = { Text("样式名称", fontSize = 12.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PrimaryLight,
                                unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                                cursorColor = PrimaryLight,
                                focusedLabelColor = PrimaryLight,
                                unfocusedLabelColor = TextMuted
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val id = renamingStyleId!!
                            savedStyles = savedStyles.map { s ->
                                if (s.id == id) s.copy(name = renamingText) else s
                            }
                            if (currentStyle.id == id) {
                                currentStyle = currentStyle.copy(name = renamingText)
                            }
                            renamingStyleId = null
                        }) {
                            Text("确定", color = PrimaryLight)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { renamingStyleId = null }) {
                            Text("取消", color = TextMuted)
                        }
                    },
                    containerColor = DarkSurface
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun WidgetPreview(
    style: WidgetStyle,
    customToday: String,
    items: List<WidgetTodo> = style.items,
    modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance()
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val doneCount = items.count { it.isDone }
    val totalCount = items.size
    val progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f
    val percent = (progress * 100).toInt()

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = style.bgColor,
        border = if (style.borderWidth > 0)
            androidx.compose.foundation.BorderStroke(style.borderWidth.dp, style.borderColor)
        else null
    ) {
        Box {
            // 背景图片
            if (style.bgImageUri != null) {
                coil.compose.AsyncImage(
                    model = android.net.Uri.parse(style.bgImageUri),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize().clip(RoundedCornerShape(24.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alpha = style.bgOpacity
                )
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
            // 顶部: CalNote + 日期
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CalNote",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.themeColor
                )
                Text(
                    text = "${month}/${day}",
                    fontSize = 13.sp,
                    color = style.fontColor.copy(alpha = 0.5f)
                )
            }

            // 月份
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            Text(
                text = monthNames[calendar.get(Calendar.MONTH)],
                fontSize = 12.sp,
                color = style.fontColor.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 圆环进度 + 完成数
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // 背景环
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color(0x33FFFFFF),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = size.width * 0.12f, cap = StrokeCap.Round)
                        )
                        // 进度弧
                        drawArc(
                            color = style.themeColor,
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            style = Stroke(width = size.width * 0.12f, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${doneCount}/${totalCount}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = style.themeColor
                        )
                        Text(
                            text = "${percent}%",
                            fontSize = 9.sp,
                            color = style.fontColor.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 分隔线
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x1FFFFFFF))
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 待办事项列表
            items.take(4).forEach { item ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 圆形指示器
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (item.isDone) style.themeColor else Color.Transparent)
                            .border(
                                width = if (!item.isDone) 1.5.dp else 0.dp,
                                color = if (!item.isDone) style.themeColor.copy(alpha = 0.4f) else Color.Transparent,
                                shape = RoundedCornerShape(9.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.isDone) {
                            Text("✓", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "${item.emoji} ${item.text}",
                        fontSize = 13.sp,
                        color = if (item.isDone) style.fontColor.copy(alpha = 0.4f) else style.fontColor,
                        textDecoration = if (item.isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                    )
                }
            }
            }
        }
    }
}


@Composable
fun WidgetConfigPanel(
    style: WidgetStyle,
    customToday: String,
    onTodayChange: (String) -> Unit,
    activeConfig: String,
    onConfigSelected: (String) -> Unit,
    onStyleUpdate: (WidgetStyle) -> Unit,
    onSaveToWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ConfigItem("主题", style.themeColor, activeConfig == "theme") { onConfigSelected("theme") }
        ConfigItem("编辑我的Today", style.themeColor, activeConfig == "today") { onConfigSelected("today") }
        ConfigItem("背景", style.bgColor, activeConfig == "bg") { onConfigSelected("bg") }
        ConfigItem("字体", style.fontColor, activeConfig == "font") { onConfigSelected("font") }
        ConfigItem("边框", style.borderColor, activeConfig == "border") { onConfigSelected("border") }

        Spacer(modifier = Modifier.height(4.dp))

        // 保存按钮
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(12.dp),
            color = Primary.copy(alpha = 0.15f),
            onClick = onSaveToWidget
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = PrimaryLight, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("保存到我的组件", fontSize = 12.sp, color = PrimaryLight)
            }
        }
    }
}

@Composable
fun ConfigItem(
    label: String,
    colorPreview: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) DarkSurfaceVariant else DarkSurface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 颜色预览小圆点
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorPreview)
                )
                Text(label, fontSize = 13.sp, color = TextSecondary)
            }
            Icon(
                if (isActive) Icons.Default.ExpandLess else Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ConfigDetailPanel(
    activeConfig: String,
    style: WidgetStyle,
    customToday: String,
    onTodayChange: (String) -> Unit,
    onStyleUpdate: (WidgetStyle) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 图片选择器
    val imagePicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onStyleUpdate(style.copy(bgImageUri = it.toString(), bgOpacity = 1f)) }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (activeConfig) {
                    "theme" -> "主题模式"
                    "today" -> "选择 Emoji"
                    "bg" -> "背景设置"
                    "font" -> "字体颜色"
                    "border" -> "边框颜色"
                    else -> ""
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            when (activeConfig) {
                "theme" -> {
                    // 昼夜模式切换
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThemeOption(
                            label = "暗夜模式",
                            isDark = true,
                            isActive = style.isDarkTheme,
                            onClick = {
                                onStyleUpdate(style.copy(
                                    isDarkTheme = true,
                                    bgColor = DarkSurface,
                                    fontColor = TextPrimary,
                                    themeColor = Primary
                                ))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOption(
                            label = "日间模式",
                            isDark = false,
                            isActive = !style.isDarkTheme,
                            onClick = {
                                onStyleUpdate(style.copy(
                                    isDarkTheme = false,
                                    bgColor = Color(0xFFF5F5F5),
                                    fontColor = Color(0xFF1A1A2E),
                                    themeColor = Color(0xFF6C63FF)
                                ))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                "today" -> {
                    // 编辑标题
                    OutlinedTextField(
                        value = customToday,
                        onValueChange = onTodayChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("小组件标题", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = PrimaryLight,
                            unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                            cursorColor = PrimaryLight,
                            focusedLabelColor = PrimaryLight,
                            unfocusedLabelColor = TextMuted
                        )
                    )

                    // 待办事项列表 — 点击选择要修改 emoji 的事项
                    var selectedTodoIndex by remember { mutableIntStateOf(-1) }
                    Text("点击事项更换 Emoji", fontSize = 11.sp, color = TextMuted)
                    style.items.forEachIndexed { i, item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = if (i == selectedTodoIndex) Primary.copy(alpha = 0.12f) else DarkSurfaceVariant,
                            onClick = { selectedTodoIndex = if (i == selectedTodoIndex) -1 else i }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(item.emoji, fontSize = 18.sp)
                                Text(
                                    item.text,
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (i == selectedTodoIndex) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryLight, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Emoji 选择器（选中事项后显示）
                    if (selectedTodoIndex >= 0 && selectedTodoIndex < style.items.size) {
                        val selectedItem = style.items[selectedTodoIndex]
                        var selectedCategory by remember { mutableIntStateOf(0) }

                        Text(
                            "为「${selectedItem.text}」选择 Emoji",
                            fontSize = 11.sp,
                            color = PrimaryLight
                        )

                        // Emoji 分类选择
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EMOJI_CATEGORIES.forEachIndexed { i, cat ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (i == selectedCategory) Primary.copy(alpha = 0.2f) else Color.Transparent,
                                    onClick = { selectedCategory = i }
                                ) {
                                    Text(
                                        text = cat.name,
                                        fontSize = 10.sp,
                                        color = if (i == selectedCategory) PrimaryLight else TextMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // Emoji 网格
                        val emojis = EMOJI_CATEGORIES[selectedCategory].emojis
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            emojis.take(6).forEach { emoji ->
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (emoji == selectedItem.emoji) Primary.copy(alpha = 0.15f) else Color.Transparent,
                                    onClick = {
                                        val newItems = style.items.toMutableList()
                                        newItems[selectedTodoIndex] = selectedItem.copy(emoji = emoji)
                                        onStyleUpdate(style.copy(items = newItems))
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(emoji, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            emojis.drop(6).take(6).forEach { emoji ->
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (emoji == selectedItem.emoji) Primary.copy(alpha = 0.15f) else Color.Transparent,
                                    onClick = {
                                        val newItems = style.items.toMutableList()
                                        newItems[selectedTodoIndex] = selectedItem.copy(emoji = emoji)
                                        onStyleUpdate(style.copy(items = newItems))
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(emoji, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "bg" -> {
                    // 背景色选择
                    Text("基础颜色", fontSize = 11.sp, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BG_COLORS.take(4).forEach { color ->
                            val isSelected = color == style.bgColor
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) TextPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = color,
                                onClick = { onStyleUpdate(style.copy(bgColor = color, bgImageUri = null)) }
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", fontSize = 14.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BG_COLORS.drop(4).forEach { color ->
                            val isSelected = color == style.bgColor
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) TextPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = color,
                                onClick = { onStyleUpdate(style.copy(bgColor = color, bgImageUri = null)) }
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", fontSize = 14.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // 透明度拉条
                    Text("背景不透明度: ${(style.bgOpacity * 100).toInt()}%", fontSize = 11.sp, color = TextMuted)
                    Slider(
                        value = style.bgOpacity,
                        onValueChange = { onStyleUpdate(style.copy(bgOpacity = it)) },
                        modifier = Modifier.fillMaxWidth().height(32.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryLight,
                            activeTrackColor = PrimaryLight,
                            inactiveTrackColor = DarkSurfaceVariant
                        )
                    )

                    // 从相册选择图片
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (style.bgImageUri != null) Primary.copy(alpha = 0.15f) else DarkSurfaceVariant,
                        onClick = {
                            imagePicker.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = PrimaryLight, modifier = Modifier.size(18.dp))
                            Text(
                                if (style.bgImageUri != null) "已选择相册图片 ✓" else "从相册选择背景图",
                                fontSize = 12.sp,
                                color = if (style.bgImageUri != null) PrimaryLight else TextSecondary
                            )
                        }
                    }

                    // 清除背景图
                    if (style.bgImageUri != null) {
                        TextButton(
                            onClick = { onStyleUpdate(style.copy(bgImageUri = null)) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("清除背景图", fontSize = 11.sp, color = Red)
                        }
                    }
                }

                "font" -> {
                    Text("字体颜色", fontSize = 11.sp, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FONT_COLORS.take(4).forEach { color ->
                            val isSelected = color == style.fontColor
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) TextPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = color,
                                onClick = { onStyleUpdate(style.copy(fontColor = color)) }
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", fontSize = 14.sp, color = Color.Black)
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FONT_COLORS.drop(4).forEach { color ->
                            val isSelected = color == style.fontColor
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) TextPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = color,
                                onClick = { onStyleUpdate(style.copy(fontColor = color)) }
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", fontSize = 14.sp, color = Color.Black)
                                    }
                                }
                            }
                        }
                    }
                }

                "border" -> {
                    Text("边框颜色", fontSize = 11.sp, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BORDER_COLORS.take(4).forEach { color ->
                            val isSelected = color == style.borderColor
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) TextPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = color,
                                onClick = { onStyleUpdate(style.copy(borderColor = color, borderWidth = if (color == Color.Transparent) 0 else 1)) }
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", fontSize = 14.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BORDER_COLORS.drop(4).forEach { color ->
                            val isSelected = color == style.borderColor
                            Surface(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) TextPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp)
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = color,
                                onClick = { onStyleUpdate(style.copy(borderColor = color, borderWidth = if (color == Color.Transparent) 0 else 1)) }
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✓", fontSize = 14.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 完成按钮
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("完成", fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

@Composable
fun ThemeOption(
    label: String,
    isDark: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) Primary.copy(alpha = 0.15f) else DarkSurfaceVariant,
        border = if (isActive) androidx.compose.foundation.BorderStroke(1.dp, Primary.copy(alpha = 0.4f)) else null,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 模拟预览
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(8.dp),
                color = if (isDark) Color(0xFF22223A) else Color(0xFFF5F5F5)
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(if (isDark) "CalNote" else "CalNote", fontSize = 8.sp,
                        color = if (isDark) PrimaryLight else Primary)
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (isDark) Color(0x33FFFFFF) else Color(0x33000000))
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, fontSize = 11.sp, color = if (isActive) PrimaryLight else TextMuted)
        }
    }
}





@Composable
fun StyleCard(
    style: WidgetStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onRename: (() -> Unit)? = null
) {
    val borderColor = if (isSelected) PrimaryLight else Color.Transparent

    Surface(
        modifier = Modifier
            .width(160.dp)
            .height(180.dp)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        color = style.bgColor,
        onClick = onClick
    ) {
        Box {
            // 删除按钮（仅自定义样式）
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "删除样式",
                        tint = TextMuted.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            // 背景图片
            if (style.bgImageUri != null) {
                coil.compose.AsyncImage(
                    model = android.net.Uri.parse(style.bgImageUri),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize().clip(RoundedCornerShape(16.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alpha = style.bgOpacity
                )
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
            Text(
                text = style.name + if (onRename != null) " ✎" else "",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = style.themeColor,
                modifier = if (onRename != null) Modifier.clickable { onRename() } else Modifier
            )

            val calendar = Calendar.getInstance()
            val month = calendar.get(Calendar.MONTH) + 1
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")
            val weekday = weekdays[calendar.get(Calendar.DAY_OF_WEEK) - 1]
            Text(
                text = "${month}月${day}日 周$weekday",
                fontSize = 9.sp,
                color = style.fontColor.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(2.dp))

            style.items.take(2).forEachIndexed { i, item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(style.themeColor.copy(alpha = 0.2f))
                    )
                    Text(
                        text = item.text,
                        fontSize = 10.sp,
                        color = style.fontColor.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(style.themeColor.copy(alpha = 0.15f))
            )
            }
        }
    }
}

@Composable
fun AddStyleCard(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(160.dp)
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, TextMuted.copy(alpha = 0.2f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Add, contentDescription = "新增样式", tint = TextMuted, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("新增样式", fontSize = 12.sp, color = TextMuted)
        }
    }
}
