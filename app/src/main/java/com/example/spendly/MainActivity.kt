package com.example.spendly

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendly.data.preferences.ThemeMode
import com.example.spendly.domain.finance.convertToBaseCurrency
import com.example.spendly.ui.screen.AddTransactionScreen
import com.example.spendly.ui.screen.DashboardScreen
import com.example.spendly.ui.screen.InsightsScreen
import com.example.spendly.ui.screen.SettingsScreen
import com.example.spendly.ui.screen.TransactionsScreen
import com.example.spendly.ui.theme.*
import com.example.spendly.ui.viewmodel.AddTransactionViewModel
import com.example.spendly.ui.viewmodel.DashboardViewModel
import com.example.spendly.ui.viewmodel.InsightsViewModel
import com.example.spendly.ui.viewmodel.SettingsViewModel
import com.example.spendly.ui.viewmodel.TransactionsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_EDITOR = "open_transaction_editor"
    }

    private val settingsViewModel: SettingsViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            settingsViewModel.setRemindersEnabled(true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.uiState.collectAsState()
            val isDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            
            var showSplash by remember { mutableStateOf(true) }

            SpendlyTheme(darkTheme = isDark) {
                Surface(color = if (isDark) AuroraBackground else BackgroundLight) {
                    if (showSplash) {
                        SplashScreen(
                            isDark = isDark,
                            onFinish = { showSplash = false }
                        )
                    } else {
                        SpendlyAppNavHost(
                            currencyCode = settings.currencyCode,
                            isDark = isDark,
                            openEditorOnLaunch = intent?.getBooleanExtra(EXTRA_OPEN_EDITOR, false) == true,
                            onRequestNotificationPermission = {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(isDark: Boolean, onFinish: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(1500),
        label = "fade"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        kotlinx.coroutines.delay(2500)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) AuroraBackground else BackgroundLight),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.alpha(alpha)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        Brush.linearGradient(listOf(AuroraCyan, AuroraIndigo)),
                        RoundedCornerShape(32.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Savings, 
                    contentDescription = null, 
                    tint = Color.White, 
                    modifier = Modifier.size(56.dp)
                )
            }
            Text(
                "Spendly", 
                style = MaterialTheme.typography.displayMedium, 
                fontWeight = FontWeight.Black,
                color = if (isDark) Color.White else BackgroundDark,
                letterSpacing = 2.sp
            )
            Text(
                "Master Your Money, Effortlessly",
                style = MaterialTheme.typography.labelLarge, 
                color = AuroraCyan,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        }
    }
}

private object Routes {
    const val Dashboard = "dashboard"
    const val Transactions = "transactions"
    const val Insights = "insights"
    const val Settings = "settings"
    const val Editor = "transaction_editor"
    const val EditorPattern = "$Editor?transactionId={transactionId}"

    fun editorRoute(transactionId: Long? = null): String =
        if (transactionId != null) "$Editor?transactionId=$transactionId" else Editor
}

private data class BottomDestination(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendlyAppNavHost(
    currencyCode: String,
    isDark: Boolean,
    openEditorOnLaunch: Boolean,
    onRequestNotificationPermission: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val destinations = listOf(
        BottomDestination(Routes.Dashboard, "Home", Icons.Rounded.Dashboard),
        BottomDestination(Routes.Transactions, "Track", Icons.AutoMirrored.Rounded.ListAlt),
        BottomDestination(Routes.Insights, "Trend", Icons.Rounded.BarChart),
        BottomDestination(Routes.Settings, "Set", Icons.Rounded.Settings)
    )
    val isMainDestination = destinations.any { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }
    var showGoalDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openEditorOnLaunch) {
        if (openEditorOnLaunch) {
            navController.navigate(Routes.editorRoute()) {
                launchSingleTop = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AppBackdrop(isDark)

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
            bottomBar = {
                if (isMainDestination) {
                    val onSurface = MaterialTheme.colorScheme.onSurface
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        NavigationBar(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(30.dp)),
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.9f else 0.98f),
                            tonalElevation = 8.dp
                        ) {
                            destinations.forEach { destination ->
                                val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(destination.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (isDark) AuroraCyan else PrimaryLight,
                                        selectedTextColor = if (isDark) AuroraCyan else PrimaryLight,
                                        indicatorColor = (if (isDark) AuroraCyan else PrimaryLight).copy(alpha = 0.14f),
                                        unselectedIconColor = onSurface.copy(alpha = 0.48f),
                                        unselectedTextColor = onSurface.copy(alpha = 0.48f)
                                    ),
                                    icon = { Icon(destination.icon, contentDescription = null) },
                                    label = { Text(destination.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.Dashboard
            ) {
                composable(Routes.Dashboard) {
                    val viewModel: DashboardViewModel = hiltViewModel()
                    DashboardScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onEditGoalClick = { showGoalDialog = true }
                    )
                    if (showGoalDialog) {
                        GoalDialog(
                            initialTargetAmount = viewModel.uiState.collectAsState().value.goalTargetAmount,
                            currencyCode = currencyCode,
                            isDark = isDark,
                            onDismiss = { showGoalDialog = false },
                            onConfirm = {
                                viewModel.saveGoalTarget(it)
                                showGoalDialog = false
                            }
                        )
                    }
                }
                composable(Routes.Transactions) {
                    val viewModel: TransactionsViewModel = hiltViewModel()
                    TransactionsScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onTransactionClick = { navController.navigate(Routes.editorRoute(it)) }
                    )
                }
                composable(Routes.Insights) {
                    val viewModel: InsightsViewModel = hiltViewModel()
                    InsightsScreen(viewModel = viewModel, contentPadding = innerPadding)
                }
                composable(Routes.Settings) {
                    val viewModel: SettingsViewModel = hiltViewModel()
                    SettingsScreen(
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        onRequestNotificationPermission = onRequestNotificationPermission
                    )
                }
                composable(
                    route = Routes.EditorPattern,
                    arguments = listOf(
                        navArgument("transactionId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) {
                    val viewModel: AddTransactionViewModel = hiltViewModel()
                    AddTransactionScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBackdrop(isDark: Boolean) {
    if (isDark) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AuroraStop1, AuroraStop2),
                        startY = 0f,
                        endY = 1000f
                    )
                )
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE8EEF5), Color(0xFFD7E3EE), Color(0xFFEFE4D7)),
                        startY = 0f,
                        endY = 1200f
                    )
                )
        )
    }
}

@Composable
private fun GoalDialog(
    initialTargetAmount: Double,
    currencyCode: String,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val initialDisplayAmount = remember(initialTargetAmount, currencyCode) {
        if (initialTargetAmount > 0.0) {
            com.example.spendly.domain.finance.convertFromBaseCurrency(
                initialTargetAmount,
                currencyCode
            )
        } else {
            0.0
        }
    }
    val quickTargets = remember(currencyCode) { listOf(1000.0, 2500.0, 5000.0, 10000.0) }
    val goalFloor = 0.0
    val goalCeiling = 20000.0
    val stepAmount = 500.0

    var numericGoal by remember(initialDisplayAmount) {
        mutableStateOf(initialDisplayAmount.coerceIn(goalFloor, goalCeiling))
    }
    var input by remember(initialTargetAmount, currencyCode) {
        mutableStateOf(
            if (initialTargetAmount > 0.0) {
                val displayAmount = initialDisplayAmount
                if (displayAmount % 1.0 == 0.0) displayAmount.toInt().toString() else "%.2f".format(displayAmount)
            } else {
                ""
            }
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) AuroraSurfaceLighter else SurfaceLight,
        title = { Text("Savings Goal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Choose a monthly target number you actually want to hit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        com.example.spendly.domain.finance.formatCurrency(
                            convertToBaseCurrency(numericGoal, currencyCode),
                            currencyCode
                        ),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = if (isDark) AuroraCyan else PrimaryLight
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoalAdjustButton(
                        label = "-$currencyCode ${stepAmount.toInt()}",
                        icon = Icons.Rounded.KeyboardArrowDown,
                        onClick = {
                            numericGoal = (numericGoal - stepAmount).coerceAtLeast(goalFloor)
                            input = if (numericGoal == 0.0) "" else if (numericGoal % 1.0 == 0.0) numericGoal.toInt().toString() else "%.2f".format(numericGoal)
                        },
                        modifier = Modifier.weight(1f),
                        isDark = isDark
                    )
                    GoalAdjustButton(
                        label = "+$currencyCode ${stepAmount.toInt()}",
                        icon = Icons.Rounded.KeyboardArrowUp,
                        onClick = {
                            numericGoal = (numericGoal + stepAmount).coerceAtMost(goalCeiling)
                            input = if (numericGoal % 1.0 == 0.0) numericGoal.toInt().toString() else "%.2f".format(numericGoal)
                        },
                        modifier = Modifier.weight(1f),
                        isDark = isDark
                    )
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { value ->
                        if (value.isEmpty() || value.toDoubleOrNull() != null) {
                            input = value
                            numericGoal = (value.toDoubleOrNull() ?: 0.0).coerceIn(goalFloor, goalCeiling)
                        }
                    },
                    label = { Text("Target amount ($currencyCode)") },
                    supportingText = { Text("Set any number from $currencyCode 0 to $currencyCode ${goalCeiling.toInt()}") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isDark) AuroraCyan else PrimaryLight,
                        focusedLabelColor = if (isDark) AuroraCyan else PrimaryLight
                    )
                )
                LinearProgressIndicator(
                    progress = { (numericGoal / goalCeiling).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = if (isDark) AuroraPurple else TertiaryLight,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickTargets.forEach { preset ->
                        val selected = kotlin.math.abs(numericGoal - preset) < 0.01
                        FilterChip(
                            selected = selected,
                            onClick = {
                                numericGoal = preset
                                input = preset.toInt().toString()
                            },
                            label = {
                                Text(
                                    com.example.spendly.domain.finance.formatCurrency(
                                        convertToBaseCurrency(preset, currencyCode),
                                        currencyCode
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (isDark) AuroraCyan.copy(alpha = 0.18f) else PrimaryLight.copy(alpha = 0.14f),
                                selectedLabelColor = if (isDark) AuroraCyan else PrimaryLight
                            ),
                            border = null
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    (input.toDoubleOrNull() ?: numericGoal)
                        ?.let { convertToBaseCurrency(it, currencyCode) }
                        ?.let(onConfirm)
                },
                enabled = (input.toDoubleOrNull() ?: numericGoal) > 0.0
            ) {
                Text("Save Goal", color = if (isDark) AuroraCyan else PrimaryLight, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.5f))
            }
        }
    )
}

@Composable
private fun GoalAdjustButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (isDark) AuroraCyan else PrimaryLight
        )
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
