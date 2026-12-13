package com.example.evently.ui.eventform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evently.R
import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.Categories
import com.example.evently.data.model.Event
import com.example.evently.data.repository.EventRepository
import com.example.evently.ui.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class AddEditEventViewModel(
    private val events: EventRepository = ServiceLocator.eventRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val fullFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)

    var eventId by mutableStateOf<String?>(null)
    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var category by mutableStateOf(Categories.OTHER)
    var location by mutableStateOf("")
    var date by mutableStateOf("")
    var startTime by mutableStateOf("")
    var endTime by mutableStateOf("")
    var imageUrl by mutableStateOf("")

    var titleError by mutableStateOf<Int?>(null)
    var locationError by mutableStateOf<Int?>(null)
    var dateError by mutableStateOf<Int?>(null)
    var startError by mutableStateOf<Int?>(null)
    var endError by mutableStateOf<Int?>(null)

    var ownerId by mutableStateOf("")
    var ownerName by mutableStateOf("")

    var loadState by mutableStateOf<UiState>(UiState.Idle)
    var uiState by mutableStateOf<UiState>(UiState.Idle)
    var deleteState by mutableStateOf<UiState>(UiState.Idle)

    private var loadedKey: String? = null

    fun load(id: String?) {
        val key = id ?: ""
        if (loadedKey == key) return
        loadedKey = key
        eventId = id
        if (id.isNullOrBlank()) {
            loadState = UiState.Success
            return
        }
        loadState = UiState.Loading
        viewModelScope.launch {
            events.getEvent(id)
                .onSuccess { event ->
                    title = event.title
                    description = event.description
                    category = Categories.normalise(event.category)
                    location = event.location
                    imageUrl = event.imageUrl
                    ownerId = event.ownerId
                    ownerName = event.ownerName
                    event.startAt?.let {
                        date = dateFormat.format(it)
                        startTime = timeFormat.format(it)
                    }
                    event.endAt?.let { endTime = timeFormat.format(it) }
                    loadState = UiState.Success
                }
                .onFailure { loadState = UiState.Error(it.message.orEmpty()) }
        }
    }

    fun save() {
        titleError = if (title.isBlank()) R.string.error_title_required else null
        locationError = if (location.isBlank()) R.string.error_location_required else null
        dateError = when {
            date.isBlank() -> R.string.error_date_required
            parseDate(date) == null -> R.string.error_date_format
            else -> null
        }
        startError = when {
            startTime.isBlank() -> R.string.error_start_required
            parseTime(startTime) == null -> R.string.error_time_format
            else -> null
        }
        endError = when {
            endTime.isBlank() -> R.string.error_end_required
            parseTime(endTime) == null -> R.string.error_time_format
            else -> null
        }
        if (titleError != null || locationError != null || dateError != null ||
            startError != null || endError != null
        ) {
            uiState = UiState.Idle
            return
        }
        val startAt = combine(date, startTime)
        val endAt = combine(date, endTime)
        if (startAt == null || endAt == null) {
            dateError = R.string.error_check_datetime
            uiState = UiState.Idle
            return
        }
        if (!endAt.after(startAt)) {
            endError = R.string.error_end_after_start
            uiState = UiState.Idle
            return
        }
        uiState = UiState.Loading
        val event = Event(
            id = eventId.orEmpty(),
            title = title.trim(),
            description = description.trim(),
            category = category,
            location = location.trim(),
            startAt = startAt,
            endAt = endAt,
            imageUrl = imageUrl.trim(),
            ownerId = ownerId,
            ownerName = ownerName
        )
        viewModelScope.launch {
            if (eventId.isNullOrBlank()) {
                events.createEvent(event)
                    .onSuccess { uiState = UiState.Success }
                    .onFailure { uiState = UiState.Error(it.message.orEmpty()) }
            } else {
                events.updateEvent(event)
                    .onSuccess { uiState = UiState.Success }
                    .onFailure { uiState = UiState.Error(it.message.orEmpty()) }
            }
        }
    }

    fun delete() {
        val id = eventId
        if (id.isNullOrBlank()) return
        deleteState = UiState.Loading
        viewModelScope.launch {
            events.deleteEvent(id)
                .onSuccess { deleteState = UiState.Success }
                .onFailure { deleteState = UiState.Error(it.message.orEmpty()) }
        }
    }

    fun resetState() {
        uiState = UiState.Idle
        deleteState = UiState.Idle
    }

    private fun parseDate(text: String): Date? {
        return try {
            dateFormat.isLenient = false
            dateFormat.parse(text.trim())
        } catch (e: Exception) {
            null
        }
    }

    private fun parseTime(text: String): Date? {
        return try {
            timeFormat.isLenient = false
            timeFormat.parse(text.trim())
        } catch (e: Exception) {
            null
        }
    }

    private fun combine(dateText: String, timeText: String): Date? {
        return try {
            fullFormat.isLenient = false
            fullFormat.parse(dateText.trim() + " " + timeText.trim())
        } catch (e: Exception) {
            null
        }
    }
}
