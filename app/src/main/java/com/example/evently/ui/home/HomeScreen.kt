package com.example.evently.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.Categories
import com.example.evently.data.model.UserProfile
import com.example.evently.ui.components.CategoryChips
import com.example.evently.ui.components.EventCard
import com.example.evently.ui.components.InitialsChip
import com.example.evently.ui.components.categoryLabel
import com.example.evently.ui.theme.eventlyColors
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onOpenEvent: (String) -> Unit,
    onAddEvent: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val c = eventlyColors()
    val scope = rememberCoroutineScope()
    val eventsFlow = remember { ServiceLocator.eventRepository.observeEvents() }
    val events by eventsFlow.collectAsState(initial = emptyList())
    val favouriteFlow = remember { ServiceLocator.favouriteRepository.observeFavouriteIds() }
    val favouriteIds by favouriteFlow.collectAsState(initial = emptyList())
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var selected by remember { mutableStateOf(Categories.ALL) }
    val appName = stringResource(R.string.app_name)

    LaunchedEffect(Unit) {
        ServiceLocator.authRepository.loadProfile()
            .onSuccess { profile = it }
    }

    val shown = if (selected == Categories.ALL) {
        events
    } else {
        events.filter { it.category == selected }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.welcome_back),
                    fontSize = 14.sp,
                    color = c.secondary
                )
                Text(
                    text = profile?.displayName ?: appName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.text
                )
            }
            Icon(
                imageVector = if (c.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = stringResource(R.string.cd_switch_theme),
                tint = c.primary,
                modifier = Modifier
                    .height(24.dp)
                    .clickable(onClick = onToggleTheme)
            )
            Spacer(Modifier.width(12.dp))
            InitialsChip(name = profile?.displayName ?: appName)
        }
        Spacer(Modifier.height(16.dp))
        CategoryChips(
            options = listOf(Categories.ALL) + Categories.all,
            selected = selected,
            onSelect = { selected = it }
        )
        Spacer(Modifier.height(16.dp))

        if (shown.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (selected == Categories.ALL) {
                        stringResource(R.string.empty_no_events)
                    } else {
                        stringResource(R.string.empty_nothing_in, categoryLabel(selected))
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.text
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.empty_add_first),
                    fontSize = 14.sp,
                    color = c.muted
                )
            }
        } else {
            shown.forEach { event ->
                EventCard(
                    event = event,
                    isFavourite = favouriteIds.contains(event.id),
                    onClick = { onOpenEvent(event.id) },
                    onFavouriteClick = {
                        scope.launch { ServiceLocator.favouriteRepository.toggle(event.id) }
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
