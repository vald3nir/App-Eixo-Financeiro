package br.com.controlefinanceiro.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.controlefinanceiro.ui.expenses.ExpensesScreen
import br.com.controlefinanceiro.ui.fixed.FixedBillsScreen
import br.com.controlefinanceiro.ui.income.IncomeScreen
import br.com.controlefinanceiro.ui.report.ReportScreen

private enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    EXPENSES("expenses", "Gastos", Icons.Default.ShoppingCart),
    FIXED("fixed", "Fixas", Icons.Default.DateRange),
    INCOME("income", "Renda", Icons.Default.Star),
    REPORT("report", "Relatório", Icons.Default.Info),
}

@Composable
fun FinanceNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = backStackEntry?.destination?.route == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.EXPENSES.route,
            modifier = Modifier
                .padding(bottom = padding.calculateBottomPadding())
                .consumeWindowInsets(PaddingValues(bottom = padding.calculateBottomPadding())),
        ) {
            composable(Destination.EXPENSES.route) { ExpensesScreen(hiltViewModel()) }
            composable(Destination.FIXED.route) { FixedBillsScreen(hiltViewModel()) }
            composable(Destination.INCOME.route) { IncomeScreen(hiltViewModel()) }
            composable(Destination.REPORT.route) { ReportScreen(hiltViewModel()) }
        }
    }
}
