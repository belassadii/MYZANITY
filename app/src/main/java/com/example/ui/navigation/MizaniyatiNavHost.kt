package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.AddExpenseScreen
import com.example.ui.screens.BudgetEnvelopesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HouseholdItemsScreen
import com.example.ui.screens.IncomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SavingsGoalsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.viewmodel.MizaniyatiUiState
import com.example.ui.viewmodel.MizaniyatiViewModel

object MizaniyatiRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home_dashboard"
    const val ENVELOPES = "budget_envelopes"
    const val SHOPPING = "shopping_list"
    const val GOALS = "savings_goals"
    const val REPORTS = "reports"
    const val INCOME = "income"
    const val HOUSEHOLD = "household_items"
    const val ADD_EXPENSE = "add_expense"
    const val ADD_EXPENSE_PATTERN = "add_expense?envelopeId={envelopeId}"
    const val SETTINGS = "settings"

    fun addExpense(envelopeId: Long? = null): String {
        return if (envelopeId != null) "$ADD_EXPENSE?envelopeId=$envelopeId" else ADD_EXPENSE
    }
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    TopLevelDestination(
        route = MizaniyatiRoutes.HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = MizaniyatiRoutes.ENVELOPES,
        label = "Envelopes",
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_envelopes"
    ),
    TopLevelDestination(
        route = MizaniyatiRoutes.SHOPPING,
        label = "Shopping",
        selectedIcon = Icons.Filled.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart,
        testTag = "nav_shopping"
    ),
    TopLevelDestination(
        route = MizaniyatiRoutes.GOALS,
        label = "Goals",
        selectedIcon = Icons.Filled.Savings,
        unselectedIcon = Icons.Outlined.Savings,
        testTag = "nav_goals"
    ),
    TopLevelDestination(
        route = MizaniyatiRoutes.REPORTS,
        label = "Reports",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_reports"
    )
)

@Composable
fun MizaniyatiAppShell(
    uiState: MizaniyatiUiState,
    viewModel: MizaniyatiViewModel
) {
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!uiState.preferences.onboardingCompleted) {
        OnboardingScreen(
            initialUserName = uiState.preferences.userName,
            initialCurrency = uiState.preferences.currencyCode,
            onFinish = { name, currency, income, starter ->
                viewModel.completeOnboarding(name, currency, income, starter)
            }
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showTopLevelChrome = currentRoute in TopLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    NavigationBar {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == MizaniyatiRoutes.HOME || currentRoute == MizaniyatiRoutes.REPORTS) {
                    ExtendedFloatingActionButton(
                        onClick = { navController.navigate(MizaniyatiRoutes.addExpense()) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Expense") },
                        modifier = Modifier.testTag("global_add_expense_fab")
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = MizaniyatiRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(MizaniyatiRoutes.HOME) {
                        HomeDashboardScreen(
                            uiState = uiState,
                            onNavigateToIncome = { navController.navigate(MizaniyatiRoutes.INCOME) },
                            onNavigateToEnvelopes = { navigateTopLevel(MizaniyatiRoutes.ENVELOPES) },
                            onNavigateToHousehold = { navController.navigate(MizaniyatiRoutes.HOUSEHOLD) },
                            onNavigateToShopping = { navigateTopLevel(MizaniyatiRoutes.SHOPPING) },
                            onNavigateToAddExpense = { envId ->
                                navController.navigate(MizaniyatiRoutes.addExpense(envId))
                            },
                            onNavigateToGoals = { navigateTopLevel(MizaniyatiRoutes.GOALS) },
                            onNavigateToReports = { navigateTopLevel(MizaniyatiRoutes.REPORTS) },
                            onNavigateToSettings = { navController.navigate(MizaniyatiRoutes.SETTINGS) }
                        )
                    }

                    composable(MizaniyatiRoutes.ENVELOPES) {
                        BudgetEnvelopesScreen(
                            uiState = uiState,
                            onSaveEnvelope = viewModel::saveEnvelope,
                            onDeleteEnvelope = viewModel::deleteEnvelope,
                            onAddExpenseForEnvelope = { envId ->
                                navController.navigate(MizaniyatiRoutes.addExpense(envId))
                            }
                        )
                    }

                    composable(MizaniyatiRoutes.SHOPPING) {
                        ShoppingListScreen(
                            uiState = uiState,
                            onOpenHousehold = { navController.navigate(MizaniyatiRoutes.HOUSEHOLD) },
                            onAddShoppingItem = viewModel::addShoppingItem,
                            onToggleChecked = viewModel::toggleShoppingItemChecked,
                            onDeleteItem = viewModel::deleteShoppingItem,
                            onCheckoutChecked = viewModel::checkoutCheckedShoppingItems
                        )
                    }

                    composable(MizaniyatiRoutes.GOALS) {
                        SavingsGoalsScreen(
                            uiState = uiState,
                            onSaveGoal = viewModel::saveSavingsGoal,
                            onContribute = viewModel::contributeToGoal,
                            onDeleteGoal = viewModel::deleteSavingsGoal
                        )
                    }

                    composable(MizaniyatiRoutes.REPORTS) {
                        ReportsScreen(
                            uiState = uiState,
                            onDeleteExpense = viewModel::deleteExpense
                        )
                    }

                    composable(MizaniyatiRoutes.INCOME) {
                        IncomeScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onAddIncome = viewModel::addIncome,
                            onDeleteIncome = viewModel::deleteIncome
                        )
                    }

                    composable(MizaniyatiRoutes.HOUSEHOLD) {
                        HouseholdItemsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onOpenShoppingList = { navigateTopLevel(MizaniyatiRoutes.SHOPPING) },
                            onSaveItem = viewModel::saveHouseholdItem,
                            onCycleStock = viewModel::cycleStockStatus,
                            onSendToShoppingList = viewModel::sendToShoppingList,
                            onDeleteItem = viewModel::deleteHouseholdItem
                        )
                    }

                    composable(
                        route = MizaniyatiRoutes.ADD_EXPENSE_PATTERN,
                        arguments = listOf(
                            navArgument("envelopeId") {
                                type = NavType.LongType
                                defaultValue = -1L
                            }
                        )
                    ) { entry ->
                        val argId = entry.arguments?.getLong("envelopeId") ?: -1L
                        AddExpenseScreen(
                            uiState = uiState,
                            preselectedEnvelopeId = argId.takeIf { it > 0L },
                            onBack = { navController.popBackStack() },
                            onSaveExpense = viewModel::addExpense
                        )
                    }

                    composable(MizaniyatiRoutes.SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onUpdateUserName = viewModel::updateUserName,
                            onUpdateCurrency = viewModel::updateCurrency,
                            onUpdateThemeMode = viewModel::updateThemeMode,
                            onUpdateCycleDay = viewModel::updateBudgetCycleStartDay,
                            onExportCsv = viewModel::generateExportCsv,
                            onReplayOnboarding = viewModel::reopenOnboarding,
                            onResetDemoData = viewModel::resetDemoData,
                            onClearAllData = viewModel::clearAllData
                        )
                    }
                }
            }
        }
    }
}
