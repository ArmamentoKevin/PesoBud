package ph.edu.comteq.pesobud.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import ph.edu.comteq.pesobud.PesoBudApplication
import ph.edu.comteq.pesobud.data.BudgetStatus
import ph.edu.comteq.pesobud.data.BudgetSummary
import ph.edu.comteq.pesobud.navigation.BottomNavigationBar
import ph.edu.comteq.pesobud.navigation.Screen
import ph.edu.comteq.pesobud.ui.components.BudgetSummaryCard
import ph.edu.comteq.pesobud.ui.components.ExpenseItemRow
import ph.edu.comteq.pesobud.ui.theme.GreenPrimary
import ph.edu.comteq.pesobud.ui.theme.PesoBudTheme
import ph.edu.comteq.pesobud.ui.theme.TextMuted
import ph.edu.comteq.pesobud.ui.theme.TextPrimary
import ph.edu.comteq.pesobud.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    onNavigateToHistory: () -> Unit,
    onNavigateToEditExpense: (Int) -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(
            (LocalContext.current.applicationContext as PesoBudApplication).expenseRepository,
            (LocalContext.current.applicationContext as PesoBudApplication).budgetRepository,
            (LocalContext.current.applicationContext as PesoBudApplication).settingsRepository
        )
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshMonth()
    }

    HomeScreenContent(
        uiState = uiState,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToEditExpense = onNavigateToEditExpense,
        onNavigateToSettings = onNavigateToSettings,
        modifier = modifier
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onNavigateToHistory: () -> Unit,
    onNavigateToEditExpense: (Int) -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Greeting row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hi, ${uiState.userName}!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Here's your monthly overview.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }

                IconButton(onClick = onNavigateToSettings) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Monthly Budget Card
            BudgetSummaryCard(budgetSummary = uiState.budgetSummary)

            Spacer(modifier = Modifier.height(24.dp))

            // Recent Expenses Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Expenses",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                TextButton(onClick = onNavigateToHistory) {
                    Text(
                        text = "View all",
                        color = GreenPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (uiState.recentExpenses.isEmpty()) {
            item {
                Text(
                    text = "No recent expenses yet.",
                    fontSize = 14.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(uiState.recentExpenses, key = { it.id }) { expense ->
                ExpenseItemRow(
                    expense = expense,
                    onClick = { onNavigateToEditExpense(expense.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    PesoBudTheme {
        val navController = rememberNavController()
        Scaffold(
            bottomBar = {
                BottomNavigationBar(
                    navController = navController,
                    selectedRoute = Screen.Home.route
                )
            }
        ) { innerPadding ->
            HomeScreenContent(
                uiState = HomeUiState(
                    userName = "Student",
                    totalSpentThisMonth = 0.0,
                    budgetSummary = BudgetSummary(0.0, 0.0, 0.0, 0, BudgetStatus.NO_BUDGET),
                    recentExpenses = emptyList()
                ),
                onNavigateToHistory = {},
                onNavigateToEditExpense = {},
                onNavigateToSettings = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
