package com.example.evently.data.model

import java.util.Date

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = Categories.OTHER,
    val location: String = "",
    val startAt: Date? = null,
    val endAt: Date? = null,
    val imageUrl: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val createdAt: Date? = null,
    val updatedAt: Date? = null
) {
    val hasImage: Boolean get() = imageUrl.isNotBlank()

    fun isOwnedBy(uid: String?): Boolean = !uid.isNullOrBlank() && ownerId == uid
}
