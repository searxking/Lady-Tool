package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.i18n.LocalStrings
import com.example.core.i18n.StringsEn
import com.example.core.i18n.StringsUr
import com.example.core.preferences.AppLanguage
import com.example.ui.PinkoraViewModel
import com.example.ui.components.PinkoraSplashOverlay
import com.example.ui.navigation.PinkoraRoutes
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.FashionPlannerScreen
import com.example.ui.screens.HabitTrackerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PrivateDiaryScreen
import com.example.ui.screens.RecipeBookScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShoppingScreen
import com.example.ui.screens.SkincareScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.WellnessTrackerScreen
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraTheme
import com.example.ui.theme.PinkoraWhite
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PinkoraTheme {
                PinkoraApp()
            }
        }
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun PinkoraApp(viewModel: PinkoraViewModel = viewModel()) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val transactions by viewModel.budgetTransactions.collectAsStateWithLifecycle()
    val shoppingLists by viewModel.shoppingLists.collectAsStateWithLifecycle()
    val shoppingItems by viewModel.shoppingItems.collectAsStateWithLifecycle()
    val skincareSteps by viewModel.skincareSteps.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val habitLogs by viewModel.habitLogs.collectAsStateWithLifecycle()
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    val wardrobeItems by viewModel.wardrobeItems.collectAsStateWithLifecycle()
    val outfitPlans by viewModel.outfitPlans.collectAsStateWithLifecycle()
    val wellnessLogs by viewModel.wellnessLogs.collectAsStateWithLifecycle()
    val cycleLogs by viewModel.cycleLogs.collectAsStateWithLifecycle()
    val isDiaryUnlocked by viewModel.isDiaryUnlocked.collectAsStateWithLifecycle()
    val diaryEntries by viewModel.decryptedDiaryEntries.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                Lifecycle.Event.ON_START -> viewModel.onAppForegrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(950L)
        showSplash = false
    }
    val splashAlpha by animateFloatAsState(
        targetValue = if (showSplash) 1f else 0f,
        animationSpec = tween(durationMillis = 380),
        label = "splash_alpha"
    )

    val strings = if (preferences.language == AppLanguage.URDU) StringsUr else StringsEn
    val layoutDirection = if (preferences.language == AppLanguage.URDU) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: PinkoraRoutes.HOME

        val tabs = remember(strings) {
            listOf(
                BottomNavTab(PinkoraRoutes.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
                BottomNavTab(PinkoraRoutes.TOOLS, strings.navTools, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_tools"),
                BottomNavTab(PinkoraRoutes.DIARY, strings.navDiary, Icons.Rounded.Lock, Icons.Outlined.Lock, "nav_diary"),
                BottomNavTab(PinkoraRoutes.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
            )
        }
        val showChrome = currentRoute in setOf(
            PinkoraRoutes.HOME,
            PinkoraRoutes.TOOLS,
            PinkoraRoutes.DIARY,
            PinkoraRoutes.SETTINGS
        )

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = PinkoraLightPink,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (showChrome && !useNavRail) {
                            NavigationBar(
                                containerColor = PinkoraWhite,
                                tonalElevation = 4.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PinkoraPrimary,
                                            selectedTextColor = PinkoraDarkText,
                                            indicatorColor = PinkoraRoseTint,
                                            unselectedIconColor = PinkoraMutedText,
                                            unselectedTextColor = PinkoraMutedText
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showChrome && useNavRail) {
                            NavigationRail(containerColor = PinkoraWhite) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = PinkoraPrimary,
                                            selectedTextColor = PinkoraDarkText,
                                            indicatorColor = PinkoraRoseTint
                                        )
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = PinkoraRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(PinkoraRoutes.HOME) {
                                HomeDashboardScreen(
                                    preferences = preferences,
                                    summary = summary,
                                    onNavigate = { route ->
                                        if (route in setOf(PinkoraRoutes.TOOLS, PinkoraRoutes.DIARY, PinkoraRoutes.SETTINGS)) {
                                            navigateTopLevel(route)
                                        } else {
                                            navController.navigate(route) { launchSingleTop = true }
                                        }
                                    },
                                    onToggleLanguage = { viewModel.toggleLanguage() }
                                )
                            }
                            composable(PinkoraRoutes.TOOLS) {
                                ToolsHubScreen(
                                    onNavigate = { route ->
                                        navController.navigate(route) { launchSingleTop = true }
                                    }
                                )
                            }
                            composable(PinkoraRoutes.SETTINGS) {
                                SettingsScreen(
                                    preferences = preferences,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetUserName = viewModel::setUserName,
                                    onSetBudgetGoal = viewModel::setMonthlyBudgetLimit,
                                    onSetWellnessGoals = viewModel::setWellnessGoals,
                                    onSetCycleTracking = viewModel::setCycleTracking,
                                    onSetDiaryTimeout = viewModel::setDiaryAutoLockMinutes,
                                    onChangeDiaryPin = viewModel::changeDiaryPin,
                                    onSetupDiaryPin = viewModel::setupDiaryPin,
                                    onDeleteAllData = viewModel::clearAllLocalData
                                )
                            }
                            composable(PinkoraRoutes.BUDGET) {
                                BudgetScreen(
                                    transactions = transactions,
                                    preferences = preferences,
                                    onSaveTransaction = viewModel::saveTransaction,
                                    onDeleteTransaction = viewModel::deleteTransaction,
                                    onSetBudgetGoal = viewModel::setMonthlyBudgetLimit,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(PinkoraRoutes.SHOPPING) {
                                ShoppingScreen(
                                    lists = shoppingLists,
                                    allItems = shoppingItems,
                                    currencySymbol = preferences.currencySymbol,
                                    onSaveList = viewModel::saveShoppingList,
                                    onDeleteList = viewModel::deleteShoppingList,
                                    onSaveItem = viewModel::saveShoppingItem,
                                    onDeleteItem = viewModel::deleteShoppingItem,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(PinkoraRoutes.SKINCARE) {
                                SkincareScreen(
                                    steps = skincareSteps,
                                    onSaveStep = viewModel::saveSkincareStep,
                                    onDeleteStep = viewModel::deleteSkincareStep,
                                    onToggleToday = viewModel::toggleSkincareStepToday,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(PinkoraRoutes.HABITS) {
                                HabitTrackerScreen(
                                    habits = habits,
                                    logs = habitLogs,
                                    onSaveHabit = viewModel::saveHabit,
                                    onDeleteHabit = viewModel::deleteHabit,
                                    onToggleDate = viewModel::toggleHabitToday,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(PinkoraRoutes.RECIPES) {
                                RecipeBookScreen(
                                    recipes = recipes,
                                    onSaveRecipe = viewModel::saveRecipe,
                                    onDeleteRecipe = viewModel::deleteRecipe,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(PinkoraRoutes.DIARY) {
                                PrivateDiaryScreen(
                                    hasPin = preferences.hasDiaryPin,
                                    isUnlocked = isDiaryUnlocked,
                                    entries = diaryEntries,
                                    onSetupPin = viewModel::setupDiaryPin,
                                    onVerifyPin = viewModel::verifyAndUnlockDiary,
                                    onChangePin = viewModel::changeDiaryPin,
                                    onLockNow = viewModel::lockDiary,
                                    onSaveEntry = viewModel::saveDiaryEntry,
                                    onDeleteEntry = viewModel::deleteDiaryEntry,
                                    onBack = null
                                )
                            }
                            composable(PinkoraRoutes.FASHION) {
                                FashionPlannerScreen(
                                    outfits = outfitPlans,
                                    wardrobe = wardrobeItems,
                                    onSaveOutfit = viewModel::saveOutfitPlan,
                                    onDeleteOutfit = viewModel::deleteOutfitPlan,
                                    onSaveWardrobe = viewModel::saveWardrobeItem,
                                    onDeleteWardrobe = viewModel::deleteWardrobeItem,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(PinkoraRoutes.WELLNESS) {
                                WellnessTrackerScreen(
                                    dailyLogs = wellnessLogs,
                                    cycleLogs = cycleLogs,
                                    preferences = preferences,
                                    onSaveDailyLog = viewModel::saveWellnessLog,
                                    onSaveCycleLog = viewModel::saveCycleLog,
                                    onDeleteCycleLog = viewModel::deleteCycleLog,
                                    onToggleCycleTracking = viewModel::setCycleTracking,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showSplash || splashAlpha > 0.01f,
                exit = fadeOut(tween(380))
            ) {
                PinkoraSplashOverlay(alpha = splashAlpha)
            }
        }
    }
}
