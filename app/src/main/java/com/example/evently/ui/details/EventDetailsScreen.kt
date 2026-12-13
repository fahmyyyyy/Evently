package com.example.evently.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.Event
import com.example.evently.ui.AppLoading
import com.example.evently.ui.components.CoverArt
import com.example.evently.ui.components.EmptyState
import com.example.evently.ui.components.backIcon
import com.example.evently.ui.locale.currentLocale
import com.example.evently.ui.theme.EventlyColors
import com.example.evently.ui.theme.eventlyColors
import java.text.SimpleDateFormat
import java.util.Date
import kotlinx.coroutines.launch

@Composable
fun EventDetailsScreen(
    eventId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit
) {
    val c = eventlyColors()
    val scope = rememberCoroutineScope()
    var event by remember { mutableStateOf<Event?>(null) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val loadFailure = stringResource(R.string.error_load_event)
    val favouriteFailure = stringResource(R.string.error_update_favourites)
    val deleteFailure = stringResource(R.string.error_delete_event)
    val favouriteFlow = remember(eventId) {
        ServiceLocator.favouriteRepository.isFavourite(eventId)
    }
    val isFavourite by favouriteFlow.collectAsState(initial = false)

    LaunchedEffect(eventId) {
        loading = true
        ServiceLocator.eventRepository.getEvent(eventId)
            .onSuccess {
                event = it
                errorMessage = null
            }
            .onFailure {
                errorMessage = it.message ?: loadFailure
            }
        loading = false
    }

    val isOwner = event?.isOwnedBy(ServiceLocator.authRepository.currentUserId) ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SquareIcon(
                icon = backIcon(),
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
                filled = true
            )
            Text(
                text = stringResource(R.string.details_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            SquareIcon(
                icon = if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(R.string.cd_favourite),
                onClick = {
                    scope.launch {
                        ServiceLocator.favouriteRepository.toggle(eventId)
                            .onFailure {
                                errorMessage = it.message ?: favouriteFailure
                            }
                    }
                }
            )
            if (isOwner) {
                SquareIcon(
                    icon = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.cd_edit_event),
                    onClick = { onEdit(eventId) }
                )
                SquareIcon(
                    icon = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_delete_event),
                    onClick = { confirmDelete = true },
                    tint = c.destructive
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        if (loading) {
            AppLoading()
        } else if (event == null) {
            EmptyState(
                title = stringResource(R.string.event_unavailable),
                message = errorMessage ?: loadFailure,
                actionLabel = stringResource(R.string.action_back_home),
                onAction = onBack
            )
        } else {
            CoverArt(
                category = event?.category.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = event?.title.orEmpty(),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.text
            )
            Spacer(Modifier.height(16.dp))
            DateTimeCard(c = c, start = event?.startAt, end = event?.endAt)
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.label_description),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = c.text
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 179.dp)
                    .background(c.surface, RoundedCornerShape(8.dp))
                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = event?.description.orEmpty().ifBlank {
                        stringResource(R.string.no_description)
                    },
                    fontSize = 14.sp,
                    color = c.text
                )
            }
            val organiser = event?.ownerName.orEmpty()
            if (organiser.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.by_organiser, organiser),
                    fontSize = 12.sp,
                    color = c.muted
                )
            }
            if (errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    fontSize = 12.sp,
                    color = c.destructive
                )
            }
        }
        Spacer(Modifier.height(96.dp))
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = { Text(stringResource(R.string.dialog_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        scope.launch {
                            ServiceLocator.eventRepository.deleteEvent(eventId)
                                .onSuccess { onBack() }
                                .onFailure {
                                    errorMessage = it.message ?: deleteFailure
                                }
                        }
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DateTimeCard(c: EventlyColors, start: Date?, end: Date?) {
    val locale = currentLocale()
    val dayFormat = remember(locale) { SimpleDateFormat("d MMMM", locale) }
    val timeFormat = remember(locale) { SimpleDateFormat("h:mm a", locale) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .background(c.surface, RoundedCornerShape(8.dp))
            .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(c.inset, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = start?.let { dayFormat.format(it) }
                    ?: stringResource(R.string.date_tbc),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = c.text
            )
            val timeText = if (start != null && end != null) {
                timeFormat.format(start) + " - " + timeFormat.format(end)
            } else {
                start?.let { timeFormat.format(it) }.orEmpty()
            }
            if (timeText.isNotBlank()) {
                Text(
                    text = timeText,
                    fontSize = 12.sp,
                    color = c.muted
                )
            }
        }
    }
}

@Composable
private fun SquareIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color? = null,
    filled: Boolean = false
) {
    val c = eventlyColors()
    Box(
        modifier = Modifier
            .size(40.dp)
            .then(
                if (filled) {
                    Modifier
                        .background(c.surface, RoundedCornerShape(8.dp))
                        .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: c.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}
