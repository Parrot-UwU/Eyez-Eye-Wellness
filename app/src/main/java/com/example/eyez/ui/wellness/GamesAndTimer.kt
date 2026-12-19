package com.example.eyez.ui.wellness

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eyez.ui.theme.NeonPink
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopBubbleGame(onBack: () -> Unit) {
    var score by remember { mutableIntStateOf(0) }
    var bubblePosition by remember { mutableStateOf(IntOffset(100, 100)) }
    var timeLeft by remember { mutableIntStateOf(30) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
    }

    LaunchedEffect(bubblePosition) {
        delay(1200)
        bubblePosition = IntOffset(Random.nextInt(50, 800), Random.nextInt(50, 1200))
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("POP THE BUBBLE") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonPink) } }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Text("SCORE: $score", modifier = Modifier.align(Alignment.TopCenter).padding(16.dp), color = NeonPink, fontWeight = FontWeight.Black, fontSize = 24.sp)
            Text("TIME: $timeLeft", modifier = Modifier.align(Alignment.TopEnd).padding(16.dp), color = Color.White)

            if (timeLeft > 0) {
                Box(
                    modifier = Modifier
                        .offset { bubblePosition }
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(NeonPink)
                        .clickable {
                            score++
                            bubblePosition = IntOffset(Random.nextInt(50, 800), Random.nextInt(50, 1200))
                        }
                )
            } else {
                Text("GAME OVER!", modifier = Modifier.align(Alignment.Center), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowDotGame(onBack: () -> Unit) {
    var dotPosition by remember { mutableStateOf(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            for (i in 0..100) {
                dotPosition = i / 100f
                delay(20)
            }
            for (i in 100 downTo 0) {
                dotPosition = i / 100f
                delay(20)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("FOLLOW THE DOT") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonPink) } }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                val x = size.width * dotPosition
                drawCircle(color = NeonPink, radius = 20.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, size.height / 2))
            }
            Text("Keep your eyes on the moving dot.", modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp), color = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockTestTimerScreen(onBack: () -> Unit) {
    var totalSeconds by remember { mutableIntStateOf(3600) } // Default 60 mins
    var initialSeconds by remember { mutableIntStateOf(3600) }
    var isActive by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    
    LaunchedEffect(isActive) {
        if (isActive) {
            while (totalSeconds > 0) {
                delay(1000)
                totalSeconds--
            }
            isActive = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("MOCK-TEST TIMER") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonPink) } }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("EXAM FOCUS MODE", color = NeonPink, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(32.dp))
            
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            
            Text(
                if (hours > 0) String.format("%02d:%02d:%02d", hours, minutes, seconds)
                else String.format("%02d:%02d", minutes, seconds),
                fontSize = 80.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.clickable { if (!isActive) showPicker = true }
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            CircularProgressIndicator(
                progress = { if (initialSeconds > 0) totalSeconds / initialSeconds.toFloat() else 0f },
                modifier = Modifier.size(200.dp),
                color = NeonPink,
                strokeWidth = 12.dp,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { isActive = !isActive },
                    colors = ButtonDefaults.buttonColors(containerColor = if(isActive) Color.DarkGray else NeonPink),
                    modifier = Modifier.width(150.dp)
                ) {
                    Text(if (isActive) "PAUSE" else "START", fontWeight = FontWeight.Bold)
                }
                
                if (!isActive) {
                    Button(
                        onClick = { showPicker = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF40043D)),
                        modifier = Modifier.width(150.dp)
                    ) {
                        Text("SET TIME", fontWeight = FontWeight.Bold, color = NeonPink)
                    }
                }
            }
        }
    }

    if (showPicker) {
        var h by remember { mutableIntStateOf(totalSeconds / 3600) }
        var m by remember { mutableIntStateOf((totalSeconds % 3600) / 60) }
        
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Set Duration", color = Color.White) },
            text = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    NumberPicker(value = h, onValueChange = { h = it }, range = 0..12, label = "H")
                    Text(":", color = Color.White, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    NumberPicker(value = m, onValueChange = { m = it }, range = 0..59, label = "M")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    initialSeconds = h * 3600 + m * 60
                    totalSeconds = initialSeconds
                    showPicker = false
                }) {
                    Text("CONFIRM", color = NeonPink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("CANCEL", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF40043D)
        )
    }
}

@Composable
fun NumberPicker(value: Int, onValueChange: (Int) -> Unit, range: IntRange, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = { if (value < range.last) onValueChange(value + 1) }) {
            Icon(Icons.Default.KeyboardArrowUp, null, tint = NeonPink)
        }
        Text(String.format("%02d", value) + label, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        IconButton(onClick = { if (value > range.first) onValueChange(value - 1) }) {
            Icon(Icons.Default.KeyboardArrowDown, null, tint = NeonPink)
        }
    }
}
