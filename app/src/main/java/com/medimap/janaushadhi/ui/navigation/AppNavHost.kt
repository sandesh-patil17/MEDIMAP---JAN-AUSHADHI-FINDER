package com.medimap.janaushadhi.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.medimap.janaushadhi.ui.screens.*

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Search    : Screen("search",    "Search",    Icons.Filled.Search)
    object Savings   : Screen("savings",   "Savings",   Icons.Filled.Calculate)
    object StoreMap  : Screen("stores",    "Stores",    Icons.Filled.LocationOn)
    object Reminders : Screen("reminders", "Reminders", Icons.Filled.Alarm)
    object Detail    : Screen("detail/{medicineId}", "Detail", Icons.Filled.Info)
}

val bottomNavItems = listOf(Screen.Search, Screen.Savings, Screen.StoreMap, Screen.Reminders)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Search.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Search.route) {
                SearchScreen(onMedicineClick = { id ->
                    navController.navigate("detail/$id")
                })
            }
            composable(Screen.Savings.route) {
                SavingsScreen()
            }
            composable(Screen.StoreMap.route) {
                StoreLocatorScreen()
            }
            composable(Screen.Reminders.route) {
                RemindersScreen()
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("medicineId") { type = NavType.IntType })
            ) { backStack ->
                val id = backStack.arguments?.getInt("medicineId") ?: return@composable
                MedicineDetailScreen(
                    medicineId = id,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
