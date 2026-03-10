package com.invent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.invent.repository.ThemePreference
import com.invent.ui.auth.AuthState
import com.invent.ui.auth.AuthViewModel
import com.invent.ui.auth.LoginScreen
import com.invent.ui.auth.SignupScreen
import com.invent.ui.main.MainScreen
import com.invent.ui.machines.AddMachineScreen
import com.invent.ui.machines.AddMaintenanceLogScreen
import com.invent.ui.machines.MachineDetailScreen
import com.invent.ui.machines.MachineViewModel
import com.invent.ui.settings.SettingsViewModel
import com.invent.ui.theme.MachineManagerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val authViewModel: AuthViewModel = hiltViewModel()
    val machineViewModel: MachineViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    // ---------------- THEME ----------------

    val themePreference by
    settingsViewModel.themePreference.collectAsStateWithLifecycle()

    val useDarkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    MachineManagerTheme(darkTheme = useDarkTheme) {

        // ---------------- AUTH ----------------

        val authState by
        authViewModel.authState.collectAsStateWithLifecycle()

        val startDestination =
            if (authState is AuthState.Authenticated)
                "main"
            else
                "login"

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {

            // ---------------- LOGIN ----------------

            composable("login") {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToSignup = {
                        navController.navigate("signup")
                    }
                )
            }

            // ---------------- SIGNUP ----------------

            composable("signup") {
                SignupScreen(
                    authViewModel = authViewModel,
                    onSignupSuccess = {
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // ---------------- MAIN (Bottom Nav Container) ----------------

            composable("main") {
                MainScreen(
                    mainNavController = navController,
                    authViewModel = authViewModel
                )
            }

            // ---------------- MACHINE DETAIL ----------------

            composable(
                route = "machineDetail/{machineId}",
                arguments = listOf(
                    navArgument("machineId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val machineId =
                    backStackEntry.arguments?.getString("machineId")

                if (machineId != null) {
                    MachineDetailScreen(
                        machineId = machineId,
                        viewModel = machineViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onAddLog = { mId ->
                            navController.navigate("addLog/$mId")
                        }
                    )
                }
            }

            // ---------------- ADD MAINTENANCE LOG ----------------

            composable(
                route = "addLog/{machineId}",
                arguments = listOf(
                    navArgument("machineId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val machineId =
                    backStackEntry.arguments?.getString("machineId")

                if (machineId != null) {
                    AddMaintenanceLogScreen(
                        machineId = machineId,
                        viewModel = machineViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // ---------------- ADD MACHINE ----------------

            composable("addMachine") {
                AddMachineScreen(
                    viewModel = machineViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
