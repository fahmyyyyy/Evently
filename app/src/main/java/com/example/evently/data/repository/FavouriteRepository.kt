package com.example.evently.data.repository

import com.example.evently.data.model.Event
import kotlinx.coroutines.flow.Flow

interface FavouriteRepository {

    fun observeFavouriteIds(): Flow<List<String>>

    fun isFavourite(eventId: String): Flow<Boolean>

    suspend fun toggle(eventId: String): Result<Boolean>

    suspend fun myFavourites(): Result<List<Event>>
}
