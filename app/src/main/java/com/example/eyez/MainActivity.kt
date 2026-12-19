package com.example.eyez

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eyez.data.ThemePreference
import com.example.eyez.data.database.AppDatabase
import com.example.eyez.data.repository.CompletionRepository
import com.example.eyez.data.repository.ExerciseRepository
import com.example.eyez.data.repository.DiagnosticRepository
import com.example.eyez.data.repository.TaskRepository
import com.example.eyez.service.BackupWorker
import com.example.eyez.service.BlinkWorker
import com.example.eyez.ui.analytics.AnalyticsScreen
import com.example.eyez.ui.analytics.AnalyticsViewModel
import com.example.eyez.ui.analytics.AnalyticsViewModelFactory
import com.example.eyez.ui.analytics.UsageAnalysisScreen
import com.example.eyez.ui.analytics.WeeklyReviewScreen
import com.example.eyez.ui.dashboard.DashboardScreen
import com.example.eyez.ui.dashboard.DashboardViewModel
import com.example.eyez.ui.dashboard.DashboardViewModelFactory
import com.example.eyez.ui.detox.DigitalDetoxScreen
import com.example.eyez.ui.exercises.ExerciseBuilderScreen
import com.example.eyez.ui.exercises.ExerciseViewModel
import com.example.eyez.ui.exercises.ExerciseViewModelFactory
import com.example.eyez.ui.history.HistoryScreen
import com.example.eyez.ui.theme.EyezTheme
import com.example.eyez.ui.theme.NeonPink
import com.example.eyez.ui.wellness.AstigmatismScreen
import com.example.eyez.ui.wellness.ContrastScreen
import com.example.eyez.ui.wellness.FollowDotGame
import com.example.eyez.ui.wellness.IshiharaScreen
import com.example.eyez.ui.wellness.MockTestTimerScreen
import com.example.eyez.ui.wellness.PopBubbleGame
import com.example.eyez.ui.wellness.PlannerScreen
import com.example.eyez.ui.wellness.PlannerViewModel
import com.example.eyez.ui.wellness.PlannerViewModelFactory
import com.example.eyez.ui.wellness.WellnessHubScreen
import com.example.eyez.ui.wellness.WellnessViewModel
import com.example.eyez.ui.wellness.WellnessViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BlinkWorker.schedule(applicationContext)
        BackupWorker.schedule(applicationContext)
        enableEdgeToEdge()
        
        val database = AppDatabase.getDatabase(this)
        val exerciseRepository = ExerciseRepository(database.exerciseDao())
        val completionRepository = CompletionRepository(database.completionDao())
        val themePreference = ThemePreference(this)
        
        val exerciseViewModelFactory = ExerciseViewModelFactory(exerciseRepository)
        val dashboardViewModelFactory = DashboardViewModelFactory(exerciseRepository, completionRepository)
        val analyticsViewModelFactory = AnalyticsViewModelFactory(exerciseRepository, completionRepository)

        setContent {
            val isDarkMode by themePreference.isDarkMode.collectAsState(initial = true)
            val scope = rememberCoroutineScope()

            EyezTheme(darkTheme = isDarkMode) {
                EyezApp(
                    exerciseViewModelFactory = exerciseViewModelFactory,
                    dashboardViewModelFactory = dashboardViewModelFactory,
                    analyticsViewModelFactory = analyticsViewModelFactory,
                    isDarkMode = isDarkMode,
                    onToggleTheme = {
                        scope.launch {
                            themePreference.setDarkMode(it)
                        }
                    }
                )
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Analytics : Screen("analytics", "Analytics", Icons.Default.BarChart)
    object Detox : Screen("detox", "Detox", Icons.Default.Timer)
    object Settings : Screen("settings", "Manager", Icons.Default.Settings)
    object History : Screen("history", "History", Icons.Default.BarChart)
    object WeeklyReview : Screen("weekly", "Weekly", Icons.AutoMirrored.Filled.ShowChart)
    object UsageAnalysis : Screen("usage", "Usage", Icons.Default.History)
    object Wellness : Screen("wellness", "Wellness", Icons.Default.Favorite)
    object Diagnostic : Screen("diagnostic/{type}", "Diagnostic", Icons.Default.Healing)
    object Game : Screen("game/{type}", "Game", Icons.Default.Games)
    object MockTest : Screen("mocktest", "MockTest", Icons.Default.Timer)
    object Planner : Screen("planner", "Planner", Icons.Default.CalendarMonth)
}

@Composable
fun EyezApp(
    exerciseViewModelFactory: ExerciseViewModelFactory,
    dashboardViewModelFactory: DashboardViewModelFactory,
    analyticsViewModelFactory: AnalyticsViewModelFactory,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Dashboard,
        Screen.Analytics,
        Screen.Wellness,
        Screen.Detox,
        Screen.Settings,
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = NeonPink
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null, modifier = Modifier.padding(4.dp)) },
                        label = { Text(screen.label, fontWeight = FontWeight.Bold) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonPink,
                            selectedTextColor = NeonPink,
                            unselectedIconColor = NeonPink.copy(alpha = 0.5f),
                            unselectedTextColor = NeonPink.copy(alpha = 0.5f),
                            indicatorColor = NeonPink.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.Dashboard.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Dashboard.route) {
                val viewModel: DashboardViewModel = viewModel(factory = dashboardViewModelFactory)
                DashboardScreen(
                    viewModel = viewModel,
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme,
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                    onNavigateToHistory = { navController.navigate(Screen.History.route) }
                )
            }
            composable(Screen.Settings.route) {
                val viewModel: ExerciseViewModel = viewModel(factory = exerciseViewModelFactory)
                ExerciseBuilderScreen(
                    viewModel = viewModel,
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme
                )
            }
            composable(Screen.Analytics.route) {
                val viewModel: AnalyticsViewModel = viewModel(factory = analyticsViewModelFactory)
                AnalyticsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToWeekly = { navController.navigate(Screen.WeeklyReview.route) },
                    onNavigateToUsage = { navController.navigate(Screen.UsageAnalysis.route) }
                )
            }
            composable(Screen.WeeklyReview.route) {
                val viewModel: AnalyticsViewModel = viewModel(factory = analyticsViewModelFactory)
                WeeklyReviewScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.UsageAnalysis.route) {
                UsageAnalysisScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Detox.route) {
                DigitalDetoxScreen()
            }
            composable(Screen.History.route) {
                val viewModel: AnalyticsViewModel = viewModel(factory = analyticsViewModelFactory)
                HistoryScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Wellness.route) {
                val db = AppDatabase.getDatabase(LocalContext.current)
                val repository = DiagnosticRepository(db.diagnosticDao())
                val viewModel: WellnessViewModel = viewModel(factory = WellnessViewModelFactory(repository))
                WellnessHubScreen(
                    viewModel = viewModel,
                    onNavigateToDiagnostic = { type -> navController.navigate("diagnostic/$type") },
                    onNavigateToGame = { type -> navController.navigate("game/$type") },
                    onNavigateToMockTest = { navController.navigate(Screen.MockTest.route) },
                    onNavigateToPlanner = { navController.navigate(Screen.Planner.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Planner.route) {
                val db = AppDatabase.getDatabase(LocalContext.current)
                val repository = TaskRepository(db.taskDao())
                val completionRepository = CompletionRepository(db.completionDao())
                val viewModel: PlannerViewModel = viewModel(factory = PlannerViewModelFactory(repository, completionRepository))
                PlannerScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("diagnostic/{type}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: ""
                val db = AppDatabase.getDatabase(LocalContext.current)
                val repository = DiagnosticRepository(db.diagnosticDao())
                val viewModel: WellnessViewModel = viewModel(factory = WellnessViewModelFactory(repository))
                when (type) {
                    "Astigmatism" -> AstigmatismScreen(onSave = { res -> viewModel.saveResult(type, res) }, onBack = { navController.popBackStack() })
                    "Contrast" -> ContrastScreen(onSave = { res -> viewModel.saveResult(type, res) }, onBack = { navController.popBackStack() })
                    "Color" -> IshiharaScreen(onSave = { res -> viewModel.saveResult(type, res) }, onBack = { navController.popBackStack() })
                }
            }
            composable("game/{type}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: ""
                when (type) {
                    "PopBubble" -> PopBubbleGame(onBack = { navController.popBackStack() })
                    "FollowDot" -> FollowDotGame(onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.MockTest.route) {
                MockTestTimerScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
