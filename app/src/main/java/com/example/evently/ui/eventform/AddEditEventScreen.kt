package com.example.evently.ui.eventform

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evently.R
import com.example.evently.data.model.Categories
import com.example.evently.ui.AppLoading
import com.example.evently.ui.UiState
import com.example.evently.ui.components.CategoryChips
import com.example.evently.ui.components.CoverArt
import com.example.evently.ui.components.EmptyState
import com.example.evently.ui.components.EventlyTextField
import com.example.evently.ui.components.PrimaryButton
import com.example.evently.ui.components.backIcon
import com.example.evently.ui.theme.eventlyColors

@Composable
fun AddEditEventScreen(
    eventId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddEditEventViewModel = viewModel()
) {
    val c = eventlyColors()
    val state = viewModel.uiState
    val loadState = viewModel.loadState
    var dateDialog by remember { mutableStateOf(false) }
    var timeDialog by remember { mutableStateOf(false) }
    val loadFailure = stringResource(R.string.error_load_form)
    val saveFailure = stringResource(R.string.error_save_event)

    LaunchedEffect(eventId) {
        viewModel.load(eventId)
    }

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            viewModel.resetState()
            onSaved()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(c.surface, RoundedCornerShape(8.dp))
                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = backIcon(),
                    contentDescription = stringResource(R.string.back),
                    tint = c.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = if (eventId.isNullOrBlank()) {
                    stringResource(R.string.add_event)
                } else {
                    stringResource(R.string.edit_event)
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(40.dp))
        }
        Spacer(Modifier.height(16.dp))

        if (loadState is UiState.Loading) {
            AppLoading()
        } else if (loadState is UiState.Error) {
            EmptyState(
                title = stringResource(R.string.event_unavailable),
                message = loadState.message.ifBlank { loadFailure },
                actionLabel = stringResource(R.string.back),
                onAction = onBack
            )
        } else {
            CoverArt(
                category = viewModel.category,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            )
            Spacer(Modifier.height(16.dp))
            CategoryChips(
                options = Categories.all,
                selected = viewModel.category,
                onSelect = { viewModel.category = it }
            )
            Spacer(Modifier.height(16.dp))
            Label(stringResource(R.string.label_title))
            Spacer(Modifier.height(8.dp))
            EventlyTextField(
                value = { viewModel.title },
                onValueChange = { viewModel.title = it },
                placeholder = stringResource(R.string.ph_event_title)
            )
            viewModel.titleError?.let {
                Spacer(Modifier.height(6.dp))
                Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
            }
            Spacer(Modifier.height(16.dp))
            Label(stringResource(R.string.label_description))
            Spacer(Modifier.height(8.dp))
            EventlyTextField(
                value = { viewModel.description },
                onValueChange = { viewModel.description = it },
                placeholder = stringResource(R.string.ph_event_description),
                minHeight = 168.dp,
                singleLine = false
            )
            Spacer(Modifier.height(16.dp))
            Label(stringResource(R.string.label_location))
            Spacer(Modifier.height(8.dp))
            EventlyTextField(
                value = { viewModel.location },
                onValueChange = { viewModel.location = it },
                placeholder = stringResource(R.string.ph_location)
            )
            viewModel.locationError?.let {
                Spacer(Modifier.height(6.dp))
                Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
            }
            Spacer(Modifier.height(16.dp))
            PickerRow(
                icon = Icons.Filled.CalendarMonth,
                label = stringResource(R.string.label_event_date),
                value = { viewModel.date },
                placeholder = stringResource(R.string.ph_choose_date),
                onClick = { dateDialog = true }
            )
            viewModel.dateError?.let {
                Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
            }
            Spacer(Modifier.height(8.dp))
            PickerRow(
                icon = Icons.Filled.AccessTime,
                label = stringResource(R.string.label_event_time),
                value = { timeLabel(viewModel.startTime, viewModel.endTime) },
                placeholder = stringResource(R.string.ph_choose_time),
                onClick = { timeDialog = true }
            )
            viewModel.startError?.let {
                Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
            }
            viewModel.endError?.let {
                Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
            }
            if (state is UiState.Error) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = state.message.ifBlank { saveFailure },
                    fontSize = 12.sp,
                    color = c.destructive
                )
            }
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = if (eventId.isNullOrBlank()) {
                    stringResource(R.string.add_event)
                } else {
                    stringResource(R.string.save_changes)
                },
                onClick = { viewModel.save() },
                enabled = state !is UiState.Loading
            )
        }
        Spacer(Modifier.height(96.dp))
    }

    if (dateDialog) {
        AlertDialog(
            onDismissRequest = { dateDialog = false },
            title = { Text(stringResource(R.string.dialog_event_date)) },
            text = {
                Column {
                    EventlyTextField(
                        value = { viewModel.date },
                        onValueChange = { viewModel.date = it },
                        placeholder = stringResource(R.string.ph_date_format)
                    )
                    viewModel.dateError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { dateDialog = false }) {
                    Text(stringResource(R.string.done))
                }
            },
            dismissButton = {
                TextButton(onClick = { dateDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (timeDialog) {
        AlertDialog(
            onDismissRequest = { timeDialog = false },
            title = { Text(stringResource(R.string.dialog_event_time)) },
            text = {
                Column {
                    EventlyTextField(
                        value = { viewModel.startTime },
                        onValueChange = { viewModel.startTime = it },
                        placeholder = stringResource(R.string.ph_start_time)
                    )
                    Spacer(Modifier.height(8.dp))
                    EventlyTextField(
                        value = { viewModel.endTime },
                        onValueChange = { viewModel.endTime = it },
                        placeholder = stringResource(R.string.ph_end_time)
                    )
                    viewModel.startError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
                    }
                    viewModel.endError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { timeDialog = false }) {
                    Text(stringResource(R.string.done))
                }
            },
            dismissButton = {
                TextButton(onClick = { timeDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun Label(text: String) {
    val c = eventlyColors()
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = c.text
    )
}

@Composable
private fun PickerRow(
    icon: ImageVector,
    label: String,
    value: () -> String,
    placeholder: String,
    onClick: () -> Unit
) {
    val c = eventlyColors()
    val current = value()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = c.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = c.text,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = current.ifBlank { placeholder },
            fontSize = 14.sp,
            color = c.primary,
            textDecoration = if (current.isBlank()) TextDecoration.Underline else TextDecoration.None
        )
    }
}

private fun timeLabel(start: String, end: String): String {
    if (start.isBlank() && end.isBlank()) return ""
    return start.ifBlank { "--:--" } + " - " + end.ifBlank { "--:--" }
}
