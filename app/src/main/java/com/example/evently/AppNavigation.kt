package com.example.evently
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) { Text("Splash") }
        composable(Routes.ONBOARDING) { Text("Onboarding") }
        composable(Routes.LOGIN) { Text("Login") }
        composable(Routes.REGISTER) { Text("Register") }
        composable(Routes.FORGOT_PASSWORD) { Text("Forgot Password") }
        composable(Routes.HOME) { Text("Home") }
    }
}
