package com.example.eyez.ui.wellness

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eyez.ui.theme.NeonPink
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellnessHubScreen(
    viewModel: WellnessViewModel,
    onNavigateToDiagnostic: (String) -> Unit,
    onNavigateToGame: (String) -> Unit,
    onNavigateToMockTest: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val results by viewModel.diagnosticResults.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WELLNESS HUB", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { HubSectionTitle("VISION DIAGNOSTICS") }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HubCard("ASTIGMATISM", Icons.Default.FilterCenterFocus, Modifier.weight(1f)) { onNavigateToDiagnostic("Astigmatism") }
                    HubCard("CONTRAST", Icons.Default.Contrast, Modifier.weight(1f)) { onNavigateToDiagnostic("Contrast") }
                    HubCard("COLOR", Icons.Default.Palette, Modifier.weight(1f)) { onNavigateToDiagnostic("Color") }
                }
            }

            item { HubSectionTitle("BRAIN-EYE GAMES") }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HubCard("POP BUBBLE", Icons.Default.RadioButtonChecked, Modifier.weight(1f)) { onNavigateToGame("PopBubble") }
                    HubCard("FOLLOW DOT", Icons.Default.AdsClick, Modifier.weight(1f)) { onNavigateToGame("FollowDot") }
                }
            }

            item { HubSectionTitle("FOCUS TOOLS") }
            item {
                HubCard("MOCK-TEST TIMER", Icons.Default.Timer, Modifier.fillMaxWidth()) { onNavigateToMockTest() }
            }

            item { HubSectionTitle("UTILITY & PLANNING") }
            item {
                HubCard("MINIMALIST CALENDAR", Icons.Default.CalendarMonth, Modifier.fillMaxWidth()) { onNavigateToPlanner() }
            }

            item { HubSectionTitle("RECENT RESULTS") }
            if (results.isEmpty()) {
                item { Text("No diagnostic history yet.", color = Color.Gray) }
            } else {
                items(results.take(5)) { result ->
                    DiagnosticResultItem(result.type, result.result, result.timestamp)
                }
            }
        }
    }
}

@Composable
fun HubCard(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF40043D)),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = NeonPink, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun HubSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Black,
        color = NeonPink,
        letterSpacing = 1.sp
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DiagnosticResultItem(type: String, result: String, timestamp: Long) {
    val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm")
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(type.uppercase(), fontWeight = FontWeight.Bold, color = NeonPink)
                Text(date.format(formatter), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            Text(result, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

// --- Specific Diagnostic Screens ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstigmatismScreen(onSave: (String) -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("ASTIGMATISM FAN") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonPink) } }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Cover one eye. Do all lines look equally sharp?", textAlign = TextAlign.Center, color = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            AstigmatismFan(modifier = Modifier.size(300.dp))
            Spacer(modifier = Modifier.weight(1f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { onSave("CLEAR"); onBack() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) { Text("CLEAR") }
                Button(onClick = { onSave("BLURRY"); onBack() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = NeonPink)) { Text("BLURRY") }
            }
        }
    }
}

@Composable
fun AstigmatismFan(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = center
        val radius = size.minDimension / 2
        for (angle in 0 until 180 step 15) {
            val rad = Math.toRadians(angle.toDouble())
            val x1 = center.x + radius * cos(rad).toFloat()
            val y1 = center.y + radius * sin(rad).toFloat()
            val x2 = center.x - radius * cos(rad).toFloat()
            val y2 = center.y - radius * sin(rad).toFloat()
            drawLine(color = Color.White, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = 4f)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContrastScreen(onSave: (String) -> Unit, onBack: () -> Unit) {
    var level by remember { mutableIntStateOf(0) }
    val contrasts = listOf(1f, 0.6f, 0.3f, 0.15f, 0.05f)
    
    Scaffold(
        topBar = { TopAppBar(title = { Text("CONTRAST SENSITIVITY") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonPink) } }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Can you see the text below?", color = Color.White)
            Spacer(modifier = Modifier.height(64.dp))
            Text(
                "EYEZ",
                fontSize = 80.sp,
                fontWeight = FontWeight.Black,
                color = Color.White.copy(alpha = contrasts[level])
            )
            Spacer(modifier = Modifier.height(64.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { 
                    if (level < contrasts.size - 1) level++ else { onSave("EXCELLENT"); onBack() }
                }) { Text("YES") }
                Button(onClick = { 
                    val result = when(level) {
                        0 -> "POOR"
                        1 -> "FAIR"
                        2 -> "GOOD"
                        else -> "VERY GOOD"
                    }
                    onSave(result); onBack()
                }, colors = ButtonDefaults.buttonColors(containerColor = NeonPink)) { Text("NO") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IshiharaScreen(onSave: (String) -> Unit, onBack: () -> Unit) {
    var plateIndex by remember { mutableIntStateOf(0) }
    val plates = listOf("12", "8", "29") // Simulated values for dummy Ishihara plates
    var input by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("COLOR BLINDNESS") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonPink) } }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("What number do you see in the pattern?", color = Color.White)
            Spacer(modifier = Modifier.height(32.dp))
            
            // Dummy Ishihara Plate
            Box(modifier = Modifier.size(250.dp).clip(CircleShape).background(Color.DarkGray).border(2.dp, NeonPink, CircleShape), contentAlignment = Alignment.Center) {
                Text(plates[plateIndex], fontSize = 100.sp, fontWeight = FontWeight.Bold, color = if(plateIndex == 0) Color.Red else if(plateIndex == 1) Color.Green else Color.Yellow)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Enter Number") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, cursorColor = NeonPink)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (plateIndex < plates.size - 1) {
                        plateIndex++
                        input = ""
                    } else {
                        onSave("COMPLETED"); onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink)
            ) {
                Text("NEXT")
            }
        }
    }
}
