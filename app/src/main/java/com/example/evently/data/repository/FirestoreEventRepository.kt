package com.example.evently.data.repository

import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.Categories
import com.example.evently.data.model.Event
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreEventRepository : EventRepository {

    private val events get() = ServiceLocator.db.collection("events")

    override suspend fun getEvents(): Result<List<Event>> {
        return try {
            val snapshot = events.orderBy("startAt", Query.Direction.ASCENDING).get().await()
            Result.success(snapshot.documents.map { it.toEvent() })
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not load events. Check your connection."))
        }
    }

    override fun observeEvents(): Flow<List<Event>> = callbackFlow {
        val registration = events.orderBy("startAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents.map { it.toEvent() })
                }
            }
        awaitClose { registration.remove() }
    }

    override fun observeEvent(id: String): Flow<Event?> = callbackFlow {
        val registration = events.document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val event = if (snapshot != null && snapshot.exists()) snapshot.toEvent() else null
                trySend(event)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getEventsByCategory(category: String): Result<List<Event>> {
        return try {
            val snapshot = events.whereEqualTo("category", category).get().await()
            Result.success(snapshot.documents.map { it.toEvent() }.sortedBy { it.startAt?.time ?: 0L })
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not load events. Check your connection."))
        }
    }

    override suspend fun getEventsByIds(ids: List<String>): Result<List<Event>> {
        if (ids.isEmpty()) {
            return Result.success(emptyList())
        }
        return try {
            val found = mutableListOf<Event>()
            ids.chunked(30).forEach { chunk ->
                val snapshot = events.whereIn(FieldPath.documentId(), chunk).get().await()
                found.addAll(snapshot.documents.map { it.toEvent() })
            }
            Result.success(found)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not load events. Check your connection."))
        }
    }

    override suspend fun getEvent(id: String): Result<Event> {
        return try {
            val document = events.document(id).get().await()
            if (document.exists()) {
                Result.success(document.toEvent())
            } else {
                Result.failure(IllegalStateException("This event no longer exists"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not load this event. Check your connection."))
        }
    }

    override suspend fun searchEvents(query: String): Result<List<Event>> {
        val text = query.trim()
        if (text.isEmpty()) {
            return getEvents()
        }
        return getEvents().map { list ->
            list.filter { it.title.contains(text, ignoreCase = true) }
        }
    }

    override suspend fun createEvent(event: Event): Result<String> {
        val user = ServiceLocator.auth.currentUser
            ?: return Result.failure(IllegalStateException("You are not signed in"))
        return try {
            val document = events.document()
            val ownerName = ownerNameFor(user.uid, event.ownerName, user.displayName.orEmpty())
            val data = event.toDocument(user.uid, ownerName)
            data["createdAt"] = FieldValue.serverTimestamp()
            data["updatedAt"] = FieldValue.serverTimestamp()
            document.set(data).await()
            Result.success(document.id)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not save the event. Check your connection."))
        }
    }

    override suspend fun updateEvent(event: Event): Result<Unit> {
        val user = ServiceLocator.auth.currentUser
            ?: return Result.failure(IllegalStateException("You are not signed in"))
        return try {
            val data = event.toDocument(user.uid, event.ownerName.ifBlank { user.displayName.orEmpty() })
            data["updatedAt"] = FieldValue.serverTimestamp()
            events.document(event.id).set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not save the event. Check your connection."))
        }
    }

    override suspend fun deleteEvent(id: String): Result<Unit> {
        return try {
            events.document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not delete the event. Check your connection."))
        }
    }

    private suspend fun ownerNameFor(uid: String, given: String, authName: String): String {
        if (given.isNotBlank()) return given
        if (authName.isNotBlank()) return authName
        val profile = ServiceLocator.db.collection("users").document(uid).get().await()
        return profile.getString("name").orEmpty()
    }

    private fun Event.toDocument(uid: String, name: String): MutableMap<String, Any> {
        val data = mutableMapOf<String, Any>(
            "title" to title.trim(),
            "description" to description.trim(),
            "category" to category,
            "location" to location.trim(),
            "imageUrl" to imageUrl.trim(),
            "ownerId" to uid,
            "ownerName" to name
        )
        startAt?.let { data["startAt"] = Timestamp(it) }
        endAt?.let { data["endAt"] = Timestamp(it) }
        return data
    }

    private fun DocumentSnapshot.toEvent(): Event = Event(
        id = id,
        title = getString("title") ?: "",
        description = getString("description") ?: "",
        category = getString("category") ?: Categories.OTHER,
        location = getString("location") ?: "",
        startAt = getTimestamp("startAt")?.toDate(),
        endAt = getTimestamp("endAt")?.toDate(),
        imageUrl = getString("imageUrl") ?: "",
        ownerId = getString("ownerId") ?: "",
        ownerName = getString("ownerName") ?: "",
        createdAt = getTimestamp("createdAt")?.toDate(),
        updatedAt = getTimestamp("updatedAt")?.toDate()
    )
}
