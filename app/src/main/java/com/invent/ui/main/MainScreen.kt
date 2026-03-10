// File: app/src/main/java/com/invent/ui/main/MainScreen.kt
package com.invent.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.invent.ui.auth.AuthViewModel
import com.invent.ui.dashboard.DashboardScreen
import com.invent.ui.machines.MachineListScreen
import com.invent.ui.machines.MachineViewModel
import com.invent.ui.scan.ScanScreen
import com.invent.ui.settings.SettingsScreen
import com.invent.ui.theme.SubtleBackground

// MODIFIED: Updated the route for the Machines tab
sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Dashboard : BottomNavItem("dashboard", Icons.Default.Dashboard, "Dashboard")
    object Machines : BottomNavItem("machines?status={statusFilter}", Icons.Default.List, "Machines") {
        fun routeWithFilter(status: String) = "machines?status=$status"
    }
    object Scan : BottomNavItem("scan", Icons.Default.Memory, "Scan")
    object Settings : BottomNavItem("settings", Icons.Default.Settings, "Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainNavController: NavHostController,
    authViewModel: AuthViewModel
) {
    val bottomNavController = rememberNavController()
    val machineViewModel: MachineViewModel = hiltViewModel()

    val bottomNavItems = listOf(
        BottomNavItem.Dashboard,
        BottomNavItem.Machines,
        BottomNavItem.Scan,
        BottomNavItem.Settings
    )

    SubtleBackground {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = { mainNavController.navigate("addMachine") }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Machine")
                }
            },
            bottomBar = {
                NavigationBar {
                    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route?.startsWith("machines") == true && screen.route.startsWith("machines") || it.route == screen.route } == true,
                            onClick = {
                                bottomNavController.navigate(screen.route) {
                                    popUpTo(bottomNavController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = bottomNavController,
                startDestination = BottomNavItem.Dashboard.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomNavItem.Dashboard.route) {
                    // --- FIX APPLIED HERE ---
                    DashboardScreen(
                        viewModel = machineViewModel,
                        onNavigateToFilteredList = { status ->
                            // When a card is clicked, navigate to the machines tab with the status filter
                            bottomNavController.navigate(BottomNavItem.Machines.routeWithFilter(status))
                        }
                    )
                }
                // MODIFIED: This composable now handles the optional argument
                composable(
                    route = BottomNavItem.Machines.route,
                    arguments = listOf(navArgument("statusFilter") {
                        type = NavType.StringType
                        nullable = true
                    })
                ) { backStackEntry ->
                    val statusFilter = backStackEntry.arguments?.getString("statusFilter")

                    LaunchedEffect(statusFilter) {
                        machineViewModel.applyStatusFilter(statusFilter)
                    }

                    MachineListScreen(
                        machineViewModel = machineViewModel,
                        authViewModel = authViewModel,
                        onMachineClick = { machineId -> mainNavController.navigate("machineDetail/$machineId") },
                        onLogout = {
                            authViewModel.logout()
                            mainNavController.navigate("login") {
                                popUpTo("main") { inclusive = true }
                            }
                        }
                    )
                }
                composable(BottomNavItem.Scan.route) {
                    ScanScreen(
                        viewModel = machineViewModel,
                        onScanResult = { machineId -> mainNavController.navigate("machineDetail/$machineId") }
                    )
                }
                composable(BottomNavItem.Settings.route) { SettingsScreen() }
            }
        }
    }
}