package com.rizwan.expensetracker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rizwan.expensetracker.model.Expense
import com.rizwan.expensetracker.ui.ExpenseTheme
import com.rizwan.expensetracker.ui.ExpenseViewModel
import com.rizwan.expensetracker.ui.LocalIsOled
import com.rizwan.expensetracker.ui.appBackgroundBrush
import com.rizwan.expensetracker.ui.screens.AddExpenseSheet
import com.rizwan.expensetracker.ui.screens.CalendarScreen
import com.rizwan.expensetracker.ui.screens.ChartsScreen
import com.rizwan.expensetracker.ui.screens.HomeScreen
import com.rizwan.expensetracker.ui.screens.SettingsSheet
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: ExpenseViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsState()
            val textSize by vm.textSize.collectAsState()
            ExpenseTheme(mode = themeMode, textSize = textSize) {
                AppRoot(vm)
            }
        }
    }
}

private enum class Tab(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    CHARTS("Charts", Icons.Filled.BarChart),
    CALENDAR("Calendar", Icons.Filled.CalendarMonth)
}

/** Writes the CSV to cache and hands it to the system share sheet. */
private fun shareCsv(context: Context, csv: String) {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(dir, "expenses.csv")
    file.writeText(csv)
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Export expenses"))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
private fun AppRoot(vm: ExpenseViewModel) {
    val expenses by vm.expenses.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val textSize by vm.textSize.collectAsState()
    val budget by vm.monthlyBudget.collectAsState()

    var tab by remember { mutableStateOf(Tab.HOME) }
    var showAdd by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Expense?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val oled = LocalIsOled.current
    // Opaque: a translucent bar let scrolling content show through behind labels.
    val barColor = if (oled) Color.Black else MaterialTheme.colorScheme.surface

    val fabInteraction = remember { MutableInteractionSource() }
    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (fabPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(appBackgroundBrush())
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            // Required: contentColorFor(Transparent) is Unspecified, which makes
            // every unstyled Text fall back to black — invisible on dark themes.
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("💰 Expense Tracker", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                Column {
                    // Hairline keeps the bar readable against dark/OLED content.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    NavigationBar(containerColor = barColor) {
                        Tab.values().forEach { t ->
                            NavigationBarItem(
                                selected = tab == t,
                                onClick = { tab = t },
                                icon = { Icon(t.icon, contentDescription = t.title) },
                                label = { Text(t.title) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAdd = true },
                    interactionSource = fabInteraction,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.scale(fabScale)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add expense")
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    // Slide in the direction of travel so tab changes read spatially.
                    val forward = targetState.ordinal >= initialState.ordinal
                    ContentTransform(
                        targetContentEnter = fadeIn(tween(260)) +
                            slideInHorizontally(tween(320)) { w ->
                                if (forward) w / 10 else -w / 10
                            },
                        initialContentExit = fadeOut(tween(150)),
                        sizeTransform = null
                    )
                },
                modifier = Modifier.padding(padding),
                label = "tab"
            ) { t ->
                when (t) {
                    Tab.HOME -> HomeScreen(
                        expenses = expenses,
                        monthlyBudget = budget,
                        onEdit = { editing = it },
                        onDelete = { id ->
                            val removed = vm.deleteExpense(id)
                            if (removed != null) {
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Expense deleted",
                                        actionLabel = "UNDO",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        vm.restoreExpense(removed)
                                    }
                                }
                            }
                        }
                    )
                    Tab.CHARTS -> ChartsScreen(vm)
                    Tab.CALENDAR -> CalendarScreen(vm)
                }
            }
        }
    }

    val current = editing
    if (showAdd || current != null) {
        // key() gives the sheet fresh field state per entry being edited.
        key(current?.id ?: 0L) {
            AddExpenseSheet(
                existing = current,
                onDismiss = {
                    showAdd = false
                    editing = null
                },
                onSave = { amount, category, note, date ->
                    if (current != null) {
                        vm.updateExpense(current.id, amount, category, note, date)
                    } else {
                        vm.addExpense(amount, category, note, date)
                    }
                    showAdd = false
                    editing = null
                }
            )
        }
    }

    if (showSettings) {
        SettingsSheet(
            currentTheme = themeMode,
            currentTextSize = textSize,
            currentBudget = budget,
            onThemeChange = vm::setThemeMode,
            onTextSizeChange = vm::setTextSize,
            onCurrencyChange = vm::setCurrency,
            onBudgetChange = vm::setMonthlyBudget,
            onExportCsv = {
                if (expenses.isEmpty()) {
                    scope.launch { snackbarHostState.showSnackbar("Nothing to export yet") }
                } else {
                    shareCsv(context, vm.exportCsv())
                }
            },
            onDismiss = { showSettings = false }
        )
    }
}
