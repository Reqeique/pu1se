package com.reqeique.pu1se.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reqeique.pu1se.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

// Data class for stats based on selected range
data class InsightStats(
    val totalFocus: String,
    val focusChange: String,
    val habitRate: String,
    val habitChange: String,
    val dailyAverage: String,
    val avgChange: String,
    val bestDay: String,
    val bestDayMinutes: Int,
    val dateRangeLabel: String,
    val chartData: List<Pair<String, Float>>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    onBack: () -> Unit = {}
) {
    var selectedRange by remember { mutableStateOf("This Week") }
    val today = LocalDate.now()
    
    // Generate dynamic stats based on selected range
    val stats = remember(selectedRange) {
        when (selectedRange) {
            "This Week" -> {
                val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
                val endOfWeek = startOfWeek.plusDays(6)
                val formatter = DateTimeFormatter.ofPattern("MMM d")
                InsightStats(
                    totalFocus = "12h 30m",
                    focusChange = "+15%",
                    habitRate = "85%",
                    habitChange = "+2%",
                    dailyAverage = "1h 47m",
                    avgChange = "↑ 12m",
                    bestDay = "Tuesday",
                    bestDayMinutes = 148,
                    dateRangeLabel = "${startOfWeek.format(formatter)} - ${endOfWeek.format(formatter)}",
                    chartData = listOf(
                        Pair("M", 0.6f),
                        Pair("T", 0.9f),
                        Pair("W", 0.7f),
                        Pair("T", 0.8f),
                        Pair("F", 0.5f),
                        Pair("S", 0.3f),
                        Pair("S", 0.4f)
                    )
                )
            }
            "Last Week" -> {
                val startOfLastWeek = today.minusDays(today.dayOfWeek.value.toLong() + 6)
                val endOfLastWeek = startOfLastWeek.plusDays(6)
                val formatter = DateTimeFormatter.ofPattern("MMM d")
                InsightStats(
                    totalFocus = "9h 45m",
                    focusChange = "-8%",
                    habitRate = "78%",
                    habitChange = "-5%",
                    dailyAverage = "1h 23m",
                    avgChange = "↓ 5m",
                    bestDay = "Thursday",
                    bestDayMinutes = 102,
                    dateRangeLabel = "${startOfLastWeek.format(formatter)} - ${endOfLastWeek.format(formatter)}",
                    chartData = listOf(
                        Pair("M", 0.4f),
                        Pair("T", 0.5f),
                        Pair("W", 0.3f),
                        Pair("T", 0.8f),
                        Pair("F", 0.6f),
                        Pair("S", 0.2f),
                        Pair("S", 0.5f)
                    )
                )
            }
            "Month" -> {
                val startOfMonth = today.withDayOfMonth(1)
                val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
                InsightStats(
                    totalFocus = "48h 15m",
                    focusChange = "+22%",
                    habitRate = "82%",
                    habitChange = "+8%",
                    dailyAverage = "1h 36m",
                    avgChange = "↑ 18m",
                    bestDay = "Week 2",
                    bestDayMinutes = 320,
                    dateRangeLabel = startOfMonth.format(formatter),
                    chartData = listOf(
                        Pair("W1", 0.5f),
                        Pair("W2", 0.9f),
                        Pair("W3", 0.7f),
                        Pair("W4", 0.8f)
                    )
                )
            }
            else -> InsightStats(
                totalFocus = "0h",
                focusChange = "0%",
                habitRate = "0%",
                habitChange = "0%",
                dailyAverage = "0m",
                avgChange = "",
                bestDay = "-",
                bestDayMinutes = 0,
                dateRangeLabel = "",
                chartData = emptyList()
            )
        }
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Top App Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
        
        // Date Range Selector
        item {
            DateRangeSelector(
                selectedRange = selectedRange,
                onRangeSelected = { selectedRange = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        
        // Hero Stats - now dynamic
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InsightStatCard(
                    icon = Icons.Default.Timer,
                    iconColor = Primary,
                    iconBackground = Primary.copy(alpha = 0.1f),
                    label = "Total Focus",
                    value = stats.totalFocus,
                    change = stats.focusChange,
                    modifier = Modifier.weight(1f)
                )
                InsightStatCard(
                    icon = Icons.Outlined.CheckCircle,
                    iconColor = Blue,
                    iconBackground = Blue.copy(alpha = 0.1f),
                    label = "Habit Rate",
                    value = stats.habitRate,
                    change = stats.habitChange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // Focus Activity Chart - now dynamic
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Focus Activity",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            FocusActivityChart(
                stats = stats,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        
        // Best Day Highlight - now dynamic
        item {
            Spacer(modifier = Modifier.height(16.dp))
            BestDayHighlight(
                stats = stats,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        
        // Habit Streaks
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Habit Streaks",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { }) {
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.labelLarge,
                        color = Primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // Habit streak items
        items(listOf(
            HabitStreakData("Reading", "12 day streak", Icons.AutoMirrored.Filled.MenuBook, Purple, listOf(0.4f, 0.6f, 0.3f, 0.5f, 0.8f, 1f)),
            HabitStreakData("Meditation", "5 day streak", Icons.Default.SelfImprovement, Orange, listOf(0.2f, 0.4f, 0.6f, 0.2f, 0.5f, 0.7f)),
            HabitStreakData("Hydration", "21 day streak", Icons.Default.LocalDrink, Blue, listOf(1f, 1f, 0.8f, 1f, 0.9f, 1f))
        )) { habit ->
            HabitStreakItem(
                habit = habit,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun DateRangeSelector(
    selectedRange: String,
    onRangeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ranges = listOf("This Week", "Last Week", "Month")
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ranges.forEach { range ->
                val isSelected = range == selectedRange
                Surface(
                    onClick = { onRangeSelected(range) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Primary else Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = range,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) OnPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightStatCard(
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Color,
    label: String,
    value: String,
    change: String,
    modifier: Modifier = Modifier
) {
    val isPositive = change.startsWith("+")
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isPositive) Primary.copy(alpha = 0.1f) else Red.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = change,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPositive) Primary else Red,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FocusActivityChart(
    stats: InsightStats,
    modifier: Modifier = Modifier
) {
    val isPositive = stats.avgChange.contains("↑")
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Daily Average",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = stats.dailyAverage,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stats.avgChange,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isPositive) Primary else Red
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = stats.dateRangeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Bar chart - dynamic data
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val maxValue = stats.chartData.maxOfOrNull { it.second } ?: 1f
                val highlightIndex = stats.chartData.indexOfFirst { it.second == maxValue }
                
                stats.chartData.forEachIndexed { index, (day, value) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(if (stats.chartData.size <= 4) 24.dp else 16.dp)
                                .height((120 * value).dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(
                                    if (index == highlightIndex) Primary
                                    else Primary.copy(alpha = 0.3f)
                                )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (index == highlightIndex) MaterialTheme.colorScheme.onSurface 
                                   else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (index == highlightIndex) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BestDayHighlight(
    stats: InsightStats,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Primary.copy(alpha = 0.1f),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Primary.copy(alpha = 0.2f), Primary.copy(alpha = 0.2f))
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = OnPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Most productive",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${stats.bestDay} was your best with ${stats.bestDayMinutes} mins of focus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

data class HabitStreakData(
    val name: String,
    val streak: String,
    val icon: ImageVector,
    val color: Color,
    val sparkline: List<Float>
)

@Composable
fun HabitStreakItem(
    habit: HabitStreakData,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(habit.color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = habit.icon,
                        contentDescription = null,
                        tint = habit.color,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = habit.streak,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mini sparkline
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(32.dp)
                ) {
                    habit.sparkline.forEachIndexed { index, value ->
                        val isLast = index == habit.sparkline.lastIndex
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((32 * value).dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isLast) habit.color
                                    else habit.color.copy(alpha = 0.3f)
                                )
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                )
            }
        }
    }
}
