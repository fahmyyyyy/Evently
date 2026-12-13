package com.example.evently.data.repository

import com.example.evently.data.model.Event
import kotlinx.coroutines.flow.Flow

interface EventRepository {

    suspend fun getEvents(): Result<List<Event>>

    fun observeEvents(): Flow<List<Event>>

    fun observeEvent(id: String): Flow<Event?>

    suspend fun getEventsByCategory(category: String): Result<List<Event>>

    suspend fun getEventsByIds(ids: List<String>): Result<List<Event>>

    suspend fun getEvent(id: String): Result<Event>

    suspend fun searchEvents(query: String): Result<List<Event>>

    suspend fun createEvent(event: Event): Result<String>

    suspend fun updateEvent(event: Event): Result<Unit>

    suspend fun deleteEvent(id: String): Result<Unit>
}
