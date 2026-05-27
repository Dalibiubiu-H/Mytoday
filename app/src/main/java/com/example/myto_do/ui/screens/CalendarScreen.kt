package com.example.myto_do.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myto_do.data.TodoRepository
import com.example.myto_do.model.DateKey
import com.example.myto_do.model.Todo
import com.example.myto_do.ui.theme.*
import java.util.*
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    repository: TodoRepository,
    onNavigateToWidgets: () -> Unit = {},
    onNavigateToAnalysis: () -> Unit = {}
) {
    var currentYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var currentMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(DateKey.fromDate(Date()).toKeyString()) }

    val today = Date()
    val todayKey = DateKey.fromDate(today).toKeyString()

    val selectedDate = DateKey.fromKeyString(selectedDateKey)
    val todosForDate by remember(selectedDateKey) {
        derivedStateOf { repository.getTodos(selectedDate) }
    }
    val stats = repository.getStatistics(selectedDate)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "CalNote",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryLight
                )
            },
            actions = {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = DarkSurface,
                    modifier = Modifier.padding(end = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(Green)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI 模式已激活", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                CalendarSection(
                    year = currentYear,
                    month = currentMonth,
                    selectedDateKey = selectedDateKey,
                    todayKey = todayKey,
                    onDateSelected = { key ->
                        selectedDateKey = key
                        val parts = key.split("-")
                        currentYear = parts[0].toInt()
                        currentMonth = parts[1].toInt() - 1
                    },
                    onMonthChange = { delta ->
                        var newMonth = currentMonth + delta
                        var newYear = currentYear
                        if (newMonth < 0) {
                            newMonth = 11
                            newYear--
                        } else if (newMonth > 11) {
                            newMonth = 0
                            newYear++
                        }
                        currentMonth = newMonth
                        currentYear = newYear
                    },
                    hasTodos = { dateKey -> repository.hasTodos(DateKey.fromKeyString(dateKey)) }
                )
            }

            item {
                AiInputSection(
                    onTodoAdded = { text, time, tag, dateKey ->
                        repository.addTodo(text, time, tag, dateKey)
                        selectedDateKey = dateKey.toKeyString()
                        currentYear = dateKey.year
                        currentMonth = dateKey.month
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "待办事项",
                        fontSize = 14.sp,
                        color = TextMuted,
                        letterSpacing = 1.5.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Amber.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${stats.pending} 项待办",
                            fontSize = 12.sp,
                            color = Amber,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (todosForDate.isEmpty()) {
                item {
                    EmptyState()
                }
            } else {
                items(todosForDate) { todo ->
                    TodoItem(
                        todo = todo,
                        onToggle = { repository.toggleTodo(selectedDate, todo.id) },
                        onDelete = { repository.deleteTodo(selectedDate, todo.id) }
                    )
                }
            }

            item {
                StatsSection(stats = stats)
            }
        }

        // 底部导航按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkBackground)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 桌面小组件按钮
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                onClick = onNavigateToWidgets
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.GridView, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("桌面小组件", fontSize = 13.sp, color = TextSecondary)
                }
            }

            // 视图分析按钮
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                onClick = onNavigateToAnalysis
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.WbSunny, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("视图分析", fontSize = 13.sp, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun CalendarSection(
    year: Int,
    month: Int,
    selectedDateKey: String,
    todayKey: String,
    onDateSelected: (String) -> Unit,
    onMonthChange: (Int) -> Unit,
    hasTodos: (String) -> Boolean
) {
    val monthNames = listOf("一月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "十一月", "十二月")
    val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")

    val calendar = Calendar.getInstance().apply {
        set(year, month, 1)
    }
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val prevMonthDays = if (month == 0) {
        Calendar.getInstance().apply { set(year - 1, 11, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
    } else {
        Calendar.getInstance().apply { set(year, month - 1, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${year}年 ${monthNames[month]}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Row {
                IconButton(onClick = { onMonthChange(-1) }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "上月", tint = TextSecondary)
                }
                IconButton(onClick = { onMonthChange(1) }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "下月", tint = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            weekdays.forEach { day ->
                Text(
                    text = day,
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val totalCells = firstDayOfWeek + daysInMonth
        val remainingCells = if (totalCells % 7 == 0) 0 else 7 - (totalCells % 7)
        val cells = (0 until firstDayOfWeek + daysInMonth + remainingCells).toList()

        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { index ->
                    val dayNumber = when {
                        index < firstDayOfWeek -> {
                            val prevDay = prevMonthDays - (firstDayOfWeek - index - 1)
                            -prevDay
                        }
                        index >= firstDayOfWeek + daysInMonth -> {
                            val nextDay = index - (firstDayOfWeek + daysInMonth) + 1
                            nextDay
                        }
                        else -> {
                            index - firstDayOfWeek + 1
                        }
                    }

                    val isCurrentMonth = dayNumber > 0 && dayNumber <= daysInMonth
                    val actualDay = dayNumber.absoluteValue
                    val tempMonth = if (dayNumber <= 0) month - 1 else if (dayNumber > daysInMonth) month + 1 else month
                    val tempYear = when {
                        dayNumber <= 0 && month == 0 -> year - 1
                        dayNumber > daysInMonth && month == 11 -> year + 1
                        else -> year
                    }
                    val actualMonth = when {
                        dayNumber <= 0 -> if (month == 0) 11 else month - 1
                        dayNumber > daysInMonth -> if (month == 11) 0 else month + 1
                        else -> month
                    }

                    val dateKey = "${tempYear}-${actualMonth + 1}-$actualDay"
                    val isToday = dateKey == todayKey
                    val isSelected = dateKey == selectedDateKey
                    val hasTodo = hasTodos(dateKey)

                    CalendarDayCell(
                        day = actualDay,
                        isCurrentMonth = isCurrentMonth,
                        isToday = isToday,
                        isSelected = isSelected,
                        hasTodo = hasTodo,
                        onClick = { onDateSelected(dateKey) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    day: Int,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    hasTodo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = when {
        isSelected && isToday -> Primary
        isSelected -> DarkSurfaceVariant
        isToday -> Primary
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.toString(),
                fontSize = 14.sp,
                color = when {
                    !isCurrentMonth -> TextMuted.copy(alpha = 0.4f)
                    isToday || isSelected -> Color.White
                    else -> TextSecondary
                },
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
            )
            if (hasTodo && !isSelected) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(Amber)
                )
            } else if (isToday && !isSelected) {
                Box(modifier = Modifier.size(5.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiInputSection(onTodoAdded: (String, String, String, DateKey) -> Unit) {
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "AI 智能输入",
            fontSize = 14.sp,
            color = TextMuted,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Primary,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", fontSize = 18.sp, color = Color.White)
                    }
                }

                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("输入待办事项，如：明天下午3点团队会议", color = TextMuted) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PrimaryLight,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = TextStyle(color = TextPrimary),
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            val result = parseNaturalLanguage(inputText)
                            onTodoAdded(result.text, result.time, result.tag, result.dateKey)
                            inputText = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "添加", tint = PrimaryLight)
                }
            }
        }

        Row(
            modifier = Modifier.padding(top = 10.dp, start = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("试试", fontSize = 11.sp, color = TextMuted)
            Surface(shape = RoundedCornerShape(4.dp), color = DarkSurface) {
                Text("后天上午10点看牙医", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
            }
            Surface(shape = RoundedCornerShape(4.dp), color = DarkSurface) {
                Text("周五提交项目报告", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
fun TodoItem(todo: Todo, onToggle: () -> Unit, onDelete: () -> Unit) {
    val tagColor = when (todo.tag) {
        "work" -> PrimaryLight
        "personal" -> Green
        "health" -> Amber
        else -> TextMuted
    }
    val tagText = when (todo.tag) {
        "work" -> "工作"
        "personal" -> "个人"
        "health" -> "健康"
        else -> todo.tag
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (todo.isDone) Green else Color.Transparent,
                border = if (!todo.isDone) BorderStroke(2.dp, TextMuted) else null,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { onToggle() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (todo.isDone) Text("✓", fontSize = 14.sp, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.text,
                    fontSize = 14.sp,
                    color = if (todo.isDone) TextMuted else TextPrimary,
                    fontWeight = FontWeight.Normal
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(todo.time, fontSize = 11.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
                    Surface(shape = RoundedCornerShape(100.dp), color = tagColor.copy(alpha = 0.15f)) {
                        Text(tagText, fontSize = 10.sp, color = tagColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "删除", tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = AnnotatedString("📋"), fontSize = 36.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text("暂无待办事项", fontSize = 13.sp, color = TextMuted)
        Text("使用 AI 输入快速添加", fontSize = 12.sp, color = TextMuted)
    }
}

@Composable
fun StatsSection(stats: TodoRepository.Stats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(value = stats.total.toString(), label = "总计", color = PrimaryLight, modifier = Modifier.weight(1f))
        StatCard(value = stats.pending.toString(), label = "待完成", color = Amber, modifier = Modifier.weight(1f))
        StatCard(value = stats.done.toString(), label = "已完成", color = Green, modifier = Modifier.weight(1f))
    }
}

@Composable
fun StatCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = color,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = label, fontSize = 11.sp, color = TextMuted)
        }
    }
}

fun parseNaturalLanguage(text: String): ParsedResult {
    val today = Date()
    val calendar = Calendar.getInstance()
    calendar.time = today
    var targetDate = calendar.clone() as Calendar

    var time = "09:00"
    var cleanText = text
    var tag = "personal"

    when {
        text.contains("今天") || text.contains("今日") -> {}
        text.contains("明天") || text.contains("明日") -> targetDate.add(Calendar.DAY_OF_MONTH, 1)
        text.contains("后天") -> targetDate.add(Calendar.DAY_OF_MONTH, 2)
        text.contains("昨天") -> targetDate.add(Calendar.DAY_OF_MONTH, -1)
        else -> {
            val weekMap = mapOf(
                "周一" to 1, "周二" to 2, "周三" to 3, "周四" to 4, "周五" to 5, "周六" to 6, "周日" to 0,
                "星期一" to 1, "星期二" to 2, "星期三" to 3, "星期四" to 4, "星期五" to 5, "星期六" to 6, "星期日" to 0
            )
            var found = false
            for ((name, dayNum) in weekMap) {
                if (text.contains(name)) {
                    val currentDay = targetDate.get(Calendar.DAY_OF_WEEK) - 1
                    var diff = dayNum - currentDay
                    if (diff <= 0) diff += 7
                    targetDate.add(Calendar.DAY_OF_MONTH, diff)
                    found = true
                    break
                }
            }
            if (!found) {
                val match = Regex("""(\d+)\s*天后""").find(text)
                match?.let {
                    targetDate.add(Calendar.DAY_OF_MONTH, it.groupValues[1].toInt())
                }
            }
        }
    }

    val timePatterns = listOf(
        Regex("""上午\s*(\d{1,2})[点时](\d{0,2})"""),
        Regex("""下午\s*(\d{1,2})[点时](\d{0,2})"""),
        Regex("""晚上\s*(\d{1,2})[点时](\d{0,2})"""),
        Regex("""(\d{1,2})[点时](\d{0,2})"""),
        Regex("""(\d{1,2}):(\d{2})""")
    )

    for (pattern in timePatterns) {
        val match = pattern.find(text)
        if (match != null) {
            val hour = when {
                text.contains("下午") || text.contains("晚上") -> {
                    var h = match.groupValues[1].toInt()
                    if (h < 12) h + 12 else h
                }
                else -> match.groupValues[1].toInt()
            }
            val minute = if (match.groupValues[2].isNotEmpty()) match.groupValues[2].toInt() else 0
            time = String.format("%02d:%02d", hour, minute)
            break
        }
    }

    cleanText = text
        .replace(Regex("""(今天|今日|明天|明日|后天|昨天|周[一二三四五六日]|星期[一二三四五六日天])"""), "")
        .replace(Regex("""(上午|下午|晚上)\s*\d{1,2}[点时]\d{0,2}"""), "")
        .replace(Regex("""\d{1,2}[点时]\d{0,2}"""), "")
        .replace(Regex("""\d{1,2}:\d{2}"""), "")
        .replace(Regex("""(\d+)\s*天后"""), "")
        .replace("的", "")
        .trim()

    if (cleanText.length < 2) cleanText = text

    when {
        Regex("""会议|汇报|项目|代码|审查|周会|需求|客户|工作|报告|提交""").containsMatchIn(text) -> tag = "work"
        Regex("""健身|运动|看医生|看牙|体检|跑步|锻炼|医院""").containsMatchIn(text) -> tag = "health"
    }

    return ParsedResult(
        dateKey = DateKey.fromDate(targetDate.time),
        text = cleanText,
        time = time,
        tag = tag
    )
}

data class ParsedResult(
    val dateKey: DateKey,
    val text: String,
    val time: String,
    val tag: String
)