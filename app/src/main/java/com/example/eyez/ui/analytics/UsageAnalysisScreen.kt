package com.example.eyez.ui.analytics

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eyez.ui.theme.NeonPink
import java.util.*
import java.util.concurrent.TimeUnit

data class AppUsageInfo(
    val packageName: String,
    val totalTimeInForeground: Long
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsageAnalysisScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    
    var hasPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }
    var usageList by remember { mutableStateOf(emptyList<AppUsageInfo>()) }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            
            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                calendar.timeInMillis,
                System.currentTimeMillis()
            )
            
            // UsageStatsManager might return multiple entries for same package
            usageList = stats.filter { it.totalTimeInForeground > 0 }
                .groupBy { it.packageName }
                .map { (pkg, list) -> AppUsageInfo(pkg, list.sumOf { it.totalTimeInForeground }) }
                .sortedByDescending { it.totalTimeInForeground }
                .take(10)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "SCREEN USAGE", 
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
        if (!hasPermission) {
            PermissionRequestSection(padding) {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    val totalMillis = usageList.sumOf { it.totalTimeInForeground }
                    TotalUsageCard(totalMillis)
                }
                
                item {
                    Text(
                        "TOP APPS (LAST 24H)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = NeonPink
                    )
                }

                items(usageList) { info ->
                    UsageItem(info)
                }
            }
        }
    }
}

private fun checkUsageStatsPermission(context: Context): Boolean {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val stats = usageStatsManager.queryUsageStats(
        UsageStatsManager.INTERVAL_DAILY,
        System.currentTimeMillis() - 1000 * 10,
        System.currentTimeMillis()
    )
    return stats.isNotEmpty()
}

@Composable
fun PermissionRequestSection(padding: PaddingValues, onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(64.dp), tint = NeonPink)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "USAGE ACCESS REQUIRED",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "To analyze screen time and provide blink reminders, Eyez needs permission to access usage stats.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onOpenSettings,
            colors = ButtonDefaults.buttonColors(containerColor = NeonPink)
        ) {
            Text("OPEN SETTINGS", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TotalUsageCard(totalMillis: Long) {
    val hours = TimeUnit.MILLISECONDS.toHours(totalMillis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(totalMillis) % 60
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NeonPink.copy(alpha = 0.1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("TOTAL SCREEN TIME", style = MaterialTheme.typography.labelSmall, color = NeonPink)
            Text(
                "${hours}h ${minutes}m",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = NeonPink
            )
        }
    }
}

@Composable
fun UsageItem(info: AppUsageInfo) {
    val minutes = TimeUnit.MILLISECONDS.toMinutes(info.totalTimeInForeground)
    val appName = info.packageName.substringAfterLast('.')
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                appName.uppercase(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "${minutes}m",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = NeonPink
            )
        }
    }
}
