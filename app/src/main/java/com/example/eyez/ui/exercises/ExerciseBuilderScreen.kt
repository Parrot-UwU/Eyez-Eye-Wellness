package com.example.eyez.ui.exercises

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eyez.data.model.Exercise
import com.example.eyez.service.ReminderManager
import com.example.eyez.ui.theme.NeonDarkCard
import com.example.eyez.ui.theme.NeonPink
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseBuilderScreen(
    viewModel: ExerciseViewModel,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val exercises by viewModel.allExercises.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<Exercise?>(null) }
    var showReminderPicker by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val reminderManager = remember { ReminderManager(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Exercise Manager", 
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    ) 
                },
                actions = {
                    IconButton(onClick = { showReminderPicker = true }) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "Reminders", tint = NeonPink)
                    }
                    IconButton(onClick = { onToggleTheme(!isDarkMode) }) {
                        Icon(
                            if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = NeonPink
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = {
                    editingExercise = null
                    showDialog = true
                },
                containerColor = NeonPink,
                contentColor = Color.Black,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Exercise", modifier = Modifier.size(36.dp))
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (exercises.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your routine is empty.\nLet's add some neon energy!",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(exercises) { exercise ->
                        ExerciseManagerItem(
                            exercise = exercise,
                            onEdit = {
                                editingExercise = exercise
                                showDialog = true
                            },
                            onDelete = { viewModel.delete(exercise) }
                        )
                    }
                }
            }
        }

        if (showDialog) {
            AddEditExerciseDialog(
                exercise = editingExercise,
                onDismiss = { showDialog = false },
                onConfirm = { name, instructions, frequency, tags ->
                    if (editingExercise == null) {
                        viewModel.insert(
                            Exercise(
                                name = name,
                                instructions = instructions,
                                dailyGoalFrequency = frequency,
                                tags = tags
                            )
                        )
                    } else {
                        viewModel.update(
                            editingExercise!!.copy(
                                name = name,
                                instructions = instructions,
                                dailyGoalFrequency = frequency,
                                tags = tags
                            )
                        )
                    }
                    showDialog = false
                }
            )
        }

        if (showReminderPicker) {
            ReminderTimePickerDialog(
                onDismiss = { showReminderPicker = false },
                onConfirm = { hour, minute ->
                    reminderManager.scheduleReminder(hour, minute)
                    showReminderPicker = false
                }
            )
        }
    }
}

@Composable
fun ReminderTimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selectedHour by remember { mutableStateOf(9) }
    var selectedMinute by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Daily Reminder", fontWeight = FontWeight.Black, color = NeonPink) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Select time for your eye-care routine", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumberPicker(
                        value = selectedHour,
                        range = 0..23,
                        onValueChange = { selectedHour = it },
                        label = "Hour"
                    )
                    Text(":", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    NumberPicker(
                        value = selectedMinute,
                        range = 0..59,
                        onValueChange = { selectedMinute = it },
                        label = "Min"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedHour, selectedMinute) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = Color.Black)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NeonPink)
            }
        },
        containerColor = NeonDarkCard,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun NumberPicker(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = NeonPink)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (value > range.first) onValueChange(value - 1) }) {
                Icon(Icons.Default.Remove, contentDescription = null, tint = NeonPink)
            }
            Text(
                value.toString().padStart(2, '0'),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            IconButton(onClick = { if (value < range.last) onValueChange(value + 1) }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = NeonPink)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseManagerItem(
    exercise: Exercise,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(NeonPink, NeonPink.copy(alpha = 0.2f)))
                ),
                RoundedCornerShape(24.dp)
            )
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = NeonDarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "GOAL: ${exercise.dailyGoalFrequency}X DAILY",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPink,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = NeonPink
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    if (exercise.instructions.isNotBlank()) {
                        Text(
                            text = "INSTRUCTIONS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = NeonPink
                        )
                        Text(
                            text = exercise.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )
                    }

                    if (exercise.tags.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            exercise.tags.forEach { tag ->
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(tag) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        labelColor = NeonPink,
                                        containerColor = NeonPink.copy(alpha = 0.1f)
                                    ),
                                    border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.3f))
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onEdit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPink,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EDIT", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddEditExerciseDialog(
    exercise: Exercise?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, List<String>) -> Unit
) {
    var name by remember { mutableStateOf(exercise?.name ?: "") }
    var instructions by remember { mutableStateOf(exercise?.instructions ?: "") }
    var frequency by remember { mutableStateOf(exercise?.dailyGoalFrequency ?: 3) }
    var tagInput by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(exercise?.tags ?: emptyList<String>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (exercise == null) "NEW EYE ROUTINE" else "EDIT ROUTINE",
                fontWeight = FontWeight.Black,
                color = NeonPink,
                letterSpacing = 1.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        focusedLabelColor = NeonPink,
                        cursorColor = NeonPink
                    )
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        focusedLabelColor = NeonPink,
                        cursorColor = NeonPink
                    )
                )

                Column {
                    Text(
                        "Daily Frequency: $frequency",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonPink,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = frequency.toFloat(),
                        onValueChange = { frequency = it.toInt() },
                        valueRange = 1f..10f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonPink,
                            activeTrackColor = NeonPink,
                            inactiveTrackColor = NeonPink.copy(alpha = 0.2f)
                        )
                    )
                }

                Column {
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        label = { Text("Add Tag") },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (tagInput.isNotBlank()) {
                                    tags = tags + tagInput.trim()
                                    tagInput = ""
                                }
                            }) {
                                Icon(Icons.Default.Add, contentDescription = "Add Tag", tint = NeonPink)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPink,
                            focusedLabelColor = NeonPink,
                            cursorColor = NeonPink
                        )
                    )
                    
                    if (tags.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            tags.forEach { tag ->
                                InputChip(
                                    selected = true,
                                    onClick = { tags = tags - tag },
                                    label = { Text(tag) },
                                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = NeonPink.copy(alpha = 0.2f),
                                        selectedLabelColor = NeonPink
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name, instructions, frequency, tags) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SAVE", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = NeonPink)
            }
        },
        containerColor = NeonDarkCard,
        shape = RoundedCornerShape(28.dp)
    )
}
