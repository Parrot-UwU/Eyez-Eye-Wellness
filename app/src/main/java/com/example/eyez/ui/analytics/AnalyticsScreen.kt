package com.example.eyez.ui.analytics

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eyez.ui.theme.NeonPink
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToWeekly: () -> Unit,
    onNavigateToUsage: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "OPTICAL ANALYTICS", 
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonPink)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToWeekly) {
                        Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = "Weekly", tint = NeonPink)
                    }
                    IconButton(onClick = onNavigateToUsage) {
                        Icon(Icons.Default.History, contentDescription = "Usage", tint = NeonPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StreakSection(streak = uiState.currentStreak)
            
            VerticalHeatmapSection(
                activityMap = uiState.activityMap,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StreakSection(streak: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = NeonPink.copy(alpha = 0.1f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Default.Whatshot,
                contentDescription = null,
                tint = NeonPink,
                modifier = Modifier.size(48.dp)
            )
            Column {
                Text(
                    text = "$streak DAY STREAK",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = NeonPink
                )
                Text(
                    text = "VISUAL CONSISTENCY SECURED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun VerticalHeatmapSection(activityMap: Map<LocalDate, DayActivity>, modifier: Modifier = Modifier) {
    val incompleteColor = Color(0xFF4E1E2A)
    
    Column(modifier = modifier) {
        Text(
            text = "365-DAY VERTICAL STRETCH",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = NeonPink,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black.copy(alpha = 0.2f)
            )
        ) {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                VerticalContributionGrid365(activityMap = activityMap, incompleteColor = incompleteColor)
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        HeatmapLegendNeon(incompleteColor)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun VerticalContributionGrid365(activityMap: Map<LocalDate, DayActivity>, incompleteColor: Color) {
    val today = LocalDate.now()
    val columns = 7
    val rows = 53
    
    // Use the last 371 days to ensure a full 53-week vertical grid
    val firstDay = today.minusDays(370)
    val startOffset = firstDay.dayOfWeek.value - 1 // 0 for Monday
    val startDate = firstDay.minusDays(startOffset.toLong())

    Column(
        verticalArrangement = Arrangement.spacedBy(1.dp), 
        modifier = Modifier.fillMaxSize()
    ) {
        for (r in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(1.dp), 
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                for (c in 0 until columns) {
                    val date = startDate.plusDays((r * 7 + c).toLong())
                    
                    val color = when {
                        date.isAfter(today) -> Color.Transparent
                        date.isBefore(firstDay) -> Color.Transparent
                        else -> {
                            val activity = activityMap[date]
                            when {
                                activity == null || activity.completionCount == 0 -> incompleteColor
                                activity.isGoalAchieved -> NeonPink
                                else -> NeonPink.copy(alpha = 0.4f)
                            }
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(color, RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun HeatmapLegendNeon(incompleteColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("INCOMPLETE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(modifier = Modifier.size(8.dp).background(incompleteColor, RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.size(8.dp).background(NeonPink.copy(alpha = 0.4f), RoundedCornerShape(1.dp)))
        Box(modifier = Modifier.size(8.dp).background(NeonPink, RoundedCornerShape(1.dp)))
        Text("ACHIEVED", style = MaterialTheme.typography.labelSmall, color = NeonPink)
    }
}

@Composable
fun HistoryItem(log: DayActivity) {
    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = if (log.isGoalAchieved) androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.2f)) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = log.date.format(formatter).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = if (log.isGoalAchieved) NeonPink else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${log.completionCount} ACTIONS RECORDED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            if (log.isGoalAchieved) {
                Icon(Icons.Default.Whatshot, contentDescription = null, tint = NeonPink)
            }
        }
    }
}
