package com.example.evently.ui.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.evently.data.model.Event
import com.example.evently.ui.components.EventCard
import com.example.evently.ui.components.SearchField
import com.example.evently.ui.theme.eventlyColors
import kotlinx.coroutines.launch

@Composable
fun FavouritesScreen(onOpenEvent: (String) -> Unit) {
    val c = eventlyColors()
    val scope = rememberCoroutineScope()
    val idsFlow = remember { ServiceLocator.favouriteRepository.observeFavouriteIds() }
    val ids by idsFlow.collectAsState(initial = emptyList())
    var favourites by remember { mutableStateOf<List<Event>>(emptyList()) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(ids) {
        if (ids.isEmpty()) {
            favourites = emptyList()
        } else {
            ServiceLocator.eventRepository.getEventsByIds(ids)
                .onSuccess { favourites = it }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        SearchField(value = { query }, onValueChange = { query = it })
        Spacer(Modifier.height(16.dp))
        FavouriteResults(
            favourites = favourites,
            query = { query },
            onOpenEvent = onOpenEvent,
            onToggle = { id -> scope.launch { ServiceLocator.favouriteRepository.toggle(id) } }
        )
        Spacer(Modifier.height(96.dp))
    }
}

@Composable
private fun FavouriteResults(
    favourites: List<Event>,
    query: () -> String,
    onOpenEvent: (String) -> Unit,
    onToggle: (String) -> Unit
) {
    val c = eventlyColors()
    val text = query()
    val shown = favourites.filter { it.title.contains(text.trim(), ignoreCase = true) }

    if (shown.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (text.isBlank()) {
                    stringResource(R.string.empty_no_favourites)
                } else {
                    stringResource(R.string.empty_nothing_matches, text)
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.text
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.empty_favourites_hint),
                fontSize = 14.sp,
                color = c.muted
            )
        }
    } else {
        shown.forEach { event ->
            EventCard(
                event = event,
                isFavourite = true,
                onClick = { onOpenEvent(event.id) },
                onFavouriteClick = { onToggle(event.id) }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
