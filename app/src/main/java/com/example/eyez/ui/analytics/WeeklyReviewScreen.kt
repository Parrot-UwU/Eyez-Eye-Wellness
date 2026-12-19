package com.example.eyez.ui.analytics

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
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
import java.time.format.TextStyle
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReviewScreen(
    viewModel: AnalyticsViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val last7Days = remember(uiState.activityMap) {
        val today = LocalDate.now()
        (0..6).map { today.minusDays(it.toLong()) }.reversed().map { date ->
            uiState.activityMap[date] ?: DayActivity(date, 0, 1, false)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "WEEKLY REVIEW", 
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
                .padding(16.dp)
        ) {
            Text(
                text = "PERFORMANCE TRENDS",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = NeonPink,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    last7Days.forEach { day ->
                        WeeklyBar(day)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            SummaryStats(last7Days)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyBar(day: DayActivity) {
    val maxCompletions = 10f // Target for max height
    val heightFactor = (day.completionCount.toFloat() / maxCompletions).coerceIn(0.1f, 1f)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.fillMaxHeight()
    ) {
        Text(
            text = day.completionCount.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (day.isGoalAchieved) NeonPink else Color.White.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(24.dp)
                .fillMaxHeight(heightFactor * 0.8f)
                .background(
                    if (day.isGoalAchieved) NeonPink else NeonPink.copy(alpha = 0.3f),
                    MaterialTheme.shapes.extraSmall
                )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SummaryStats(days: List<DayActivity>) {
    val total = days.sumOf { it.completionCount }
    val achieved = days.count { it.isGoalAchieved }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StatRow("TOTAL ACTIONS", total.toString())
        StatRow("GOALS REACHED", achieved.toString())
        StatRow("EFFICIENCY", if (days.isNotEmpty()) "${(achieved * 100 / days.size)}%" else "0%")
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = NeonPink)
    }
}
