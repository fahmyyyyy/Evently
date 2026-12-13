package com.example.evently.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.evently.R
import com.example.evently.navigation.Routes
import com.example.evently.ui.favourites.FavouritesScreen
import com.example.evently.ui.home.HomeScreen
import com.example.evently.ui.profile.ProfileScreen
import com.example.evently.ui.theme.eventlyColors

@Composable
fun MainScaffold(
    onOpenEvent: (String) -> Unit,
    onAddEvent: () -> Unit,
    onLogout: () -> Unit,
    onToggleTheme: () -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    val c = eventlyColors()
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = c.page,
        floatingActionButton = {
            if (currentRoute == Routes.TAB_HOME) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(c.primary, CircleShape)
                        .clickable(onClick = onAddEvent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_add_event),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = c.bar,
                modifier = Modifier.height(73.dp)
            ) {
                NavigationBarItem(
                    selected = currentRoute == Routes.TAB_HOME,
                    onClick = { tabNavController.selectTab(Routes.TAB_HOME) },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = stringResource(R.string.tab_home),
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_home),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.primary,
                        selectedTextColor = c.primary,
                        unselectedIconColor = c.muted,
                        unselectedTextColor = c.muted,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.TAB_FAVOURITES,
                    onClick = { tabNavController.selectTab(Routes.TAB_FAVOURITES) },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == Routes.TAB_FAVOURITES) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Filled.FavoriteBorder
                            },
                            contentDescription = stringResource(R.string.tab_favorite),
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_favorite),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.primary,
                        selectedTextColor = c.primary,
                        unselectedIconColor = c.muted,
                        unselectedTextColor = c.muted,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.TAB_PROFILE,
                    onClick = { tabNavController.selectTab(Routes.TAB_PROFILE) },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = stringResource(R.string.tab_profile),
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.tab_profile),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.primary,
                        selectedTextColor = c.primary,
                        unselectedIconColor = c.muted,
                        unselectedTextColor = c.muted,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.TAB_HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.TAB_HOME) {
                HomeScreen(
                    onOpenEvent = onOpenEvent,
                    onAddEvent = onAddEvent,
                    onToggleTheme = onToggleTheme
                )
            }
            composable(Routes.TAB_FAVOURITES) {
                FavouritesScreen(onOpenEvent = onOpenEvent)
            }
            composable(Routes.TAB_PROFILE) {
                ProfileScreen(
                    onLogout = onLogout,
                    onToggleTheme = onToggleTheme,
                    language = language,
                    onLanguageChange = onLanguageChange
                )
            }
        }
    }
}

private fun NavHostController.selectTab(route: String) {
    navigate(route) {
        popUpTo(Routes.TAB_HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
