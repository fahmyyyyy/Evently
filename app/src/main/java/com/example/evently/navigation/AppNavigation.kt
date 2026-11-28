package com.example.evently.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.evently.ui.LoginScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    Surface(color = MaterialTheme.colorScheme.background) {
        NavHost(navController = navController, startDestination = Routes.LOGIN) {
            composable(Routes.SPLASH) { Text("Splash") }
            composable(Routes.ONBOARDING) { Text("Onboarding") }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) { Text("Register") }
            composable(Routes.FORGOT_PASSWORD) { Text("Forgot Password") }
            composable(Routes.HOME) { Text("Home") }
        }
    }
}

