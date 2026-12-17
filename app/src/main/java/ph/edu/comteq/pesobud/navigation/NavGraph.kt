package ph.edu.comteq.pesobud.navigation

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import ph.edu.comteq.pesobud.PesoBudApplication
import ph.edu.comteq.pesobud.ui.screens.AddEditExpenseScreen
import ph.edu.comteq.pesobud.ui.screens.BudgetScreen
import ph.edu.comteq.pesobud.ui.screens.HistoryScreen
import ph.edu.comteq.pesobud.ui.screens.HomeScreen
import ph.edu.comteq.pesobud.ui.screens.SettingsScreen
import ph.edu.comteq.pesobud.ui.screens.SplashScreen
import ph.edu.comteq.pesobud.ui.theme.PesoBudTheme

@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    openAddExpense: Boolean = false,
    onAddExpenseHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    val application = context.applicationContext as? PesoBudApplication

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Handle deep link / notification launch targeting Add Expense screen ONCE per request
    LaunchedEffect(openAddExpense) {
        if (openAddExpense) {
            onAddExpenseHandled()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
            navController.navigate(Screen.AddExpense.route)
        }
    }

    val shouldShowBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.History.route,
        Screen.Budget.route
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (shouldShowBottomBar) {
                BottomNavigationBar(
                    navController = navController,
                    onAddExpenseClick = {
                        navController.navigate(Screen.AddExpense.route)
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToHistory = {
                        navController.navigateToTab(Screen.History.route)
                    },
                    onNavigateToEditExpense = { expenseId ->
                        navController.navigate(Screen.EditExpense.createRoute(expenseId))
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onNavigateToAddExpense = {
                        navController.navigate(Screen.AddExpense.route)
                    },
                    onNavigateToEditExpense = { expenseId ->
                        navController.navigate(Screen.EditExpense.createRoute(expenseId))
                    }
                )
            }

            composable(Screen.Budget.route) {
                BudgetScreen(
                    onNavigateBack = {
                        navController.navigateToTab(Screen.Home.route)
                    },
                    onBudgetSaved = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Budget saved")
                        }
                    },
                    onError = { errorMessage ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(errorMessage)
                        }
                    }
                )
            }

            composable(Screen.AddExpense.route) {
                AddEditExpenseScreen(
                    expenseId = null,
                    onNavigateBack = { navController.popBackStack() },
                    onExpenseSaved = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Expense saved")
                        }
                    },
                    onError = { errorMessage ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(errorMessage)
                        }
                    }
                )
            }

            composable(
                route = Screen.EditExpense.route,
                arguments = listOf(navArgument("expenseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val expenseId = backStackEntry.arguments?.getInt("expenseId")
                AddEditExpenseScreen(
                    expenseId = expenseId,
                    onNavigateBack = { navController.popBackStack() },
                    onExpenseUpdated = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Expense updated")
                        }
                    },
                    onExpenseDeleted = { deletedExpense ->
                        coroutineScope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Expense deleted",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                try {
                                    application?.expenseRepository?.insert(deletedExpense)
                                } catch (e: Exception) {
                                    snackbarHostState.showSnackbar("Something went wrong. Please try again.")
                                }
                            }
                        }
                    },
                    onError = { errorMessage ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(errorMessage)
                        }
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSettingsSaved = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Settings saved")
                        }
                    },
                    onNotificationBlocked = {
                        coroutineScope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Notifications are blocked. You can allow them in app settings.",
                                actionLabel = "Open settings",
                                duration = SnackbarDuration.Long
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NavGraphPreview() {
    PesoBudTheme {
        NavGraph()
    }
}
