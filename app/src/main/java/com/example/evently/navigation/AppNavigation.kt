package com.example.evently.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.evently.data.ServiceLocator
import com.example.evently.ui.ForgotPasswordScreen
import com.example.evently.ui.LoginScreen
import com.example.evently.ui.OnboardingScreen
import com.example.evently.ui.RegisterScreen
import com.example.evently.ui.SplashScreen
import com.example.evently.ui.details.EventDetailsScreen
import com.example.evently.ui.eventform.AddEditEventScreen
import com.example.evently.ui.main.MainScaffold

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    val navController = rememberNavController()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        NavHost(navController = navController, startDestination = Routes.SPLASH) {

            composable(Routes.SPLASH) {
                SplashScreen(
                    darkTheme = darkTheme,
                    onTimeout = {
                        val signedIn = ServiceLocator.authRepository.currentUserId != null
                        val next = if (signedIn) Routes.MAIN else Routes.ONBOARDING
                        navController.navigate(next) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    darkTheme = darkTheme,
                    onThemeChange = onThemeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    onFinish = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) },
                    onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onBackToLogin = { navController.popBackStack() }
                )
            }

            composable(Routes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.MAIN) {
                MainScaffold(
                    onOpenEvent = { eventId -> navController.navigate(Routes.eventDetails(eventId)) },
                    onAddEvent = { navController.navigate(Routes.eventForm()) },
                    onLogout = {
                        ServiceLocator.authRepository.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.MAIN) { inclusive = true }
                        }
                    },
                    onToggleTheme = { onThemeChange(!darkTheme) },
                    language = language,
                    onLanguageChange = onLanguageChange
                )
            }

            composable(
                route = Routes.EVENT_DETAILS,
                arguments = listOf(navArgument(Routes.ARG_EVENT_ID) { type = NavType.StringType })
            ) { entry ->
                EventDetailsScreen(
                    eventId = entry.arguments?.getString(Routes.ARG_EVENT_ID).orEmpty(),
                    onBack = { navController.popBackStack() },
                    onEdit = { eventId -> navController.navigate(Routes.eventForm(eventId)) }
                )
            }

            composable(
                route = Routes.EVENT_FORM,
                arguments = listOf(
                    navArgument(Routes.ARG_EVENT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                AddEditEventScreen(
                    eventId = entry.arguments?.getString(Routes.ARG_EVENT_ID),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}
