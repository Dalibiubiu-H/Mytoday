package com.example.myto_do.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myto_do.data.TodoRepository
import com.example.myto_do.model.DateKey
import com.example.myto_do.ui.theme.*
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewAnalysisScreen(onBack: () -> Unit, repository: TodoRepository) {
    val todayKey = DateKey.fromDate(Date())
    val stats = repository.getStatistics(todayKey)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        TopAppBar(
            title = {
                Text("视图分析", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = TextSecondary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 今日概览
            item {
                Text("今日概览", fontSize = 14.sp, color = TextMuted, letterSpacing = 1.5.sp)
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnalysisCard("总计", stats.total.toString(), PrimaryLight, Modifier.weight(1f))
                    AnalysisCard("待完成", stats.pending.toString(), Amber, Modifier.weight(1f))
                    AnalysisCard("已完成", stats.done.toString(), Green, Modifier.weight(1f))
                }
            }

            // 完成率
            item {
                Text("完成率", fontSize = 14.sp, color = TextMuted, letterSpacing = 1.5.sp)
            }
            item {
                val rate = if (stats.total > 0) stats.done * 100 / stats.total else 0
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$rate%", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = PrimaryLight, fontFamily = FontFamily.Monospace)
                            Text("今日完成率", fontSize = 12.sp, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        // 进度条
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            shape = RoundedCornerShape(4.dp),
                            color = DarkSurfaceVariant
                        ) {
                            if (rate > 0) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = rate / 100f)
                                        .height(8.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    color = PrimaryLight
                                ) {}
                            }
                        }
                    }
                }
            }

            // 本周趋势（示例占位）
            item {
                Text("本周趋势", fontSize = 14.sp, color = TextMuted, letterSpacing = 1.5.sp)
            }
            item {
                val days = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
                val values = listOf(3, 5, 2, 4, 6, 1, 2)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            days.forEachIndexed { i, day ->
                                val maxVal = values.max()
                                val barHeight = if (maxVal > 0) values[i] * 100f / maxVal else 0f
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .height(barHeight.dp)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)),
                                        color = if (i == 4) PrimaryLight else TextMuted.copy(alpha = 0.3f)
                                    ) {}
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(day, fontSize = 10.sp, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }

            // 占位提示
            item {
                Text("更多分析功能开发中...", fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

@Composable
fun AnalysisCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, color = TextMuted)
        }
    }
}
