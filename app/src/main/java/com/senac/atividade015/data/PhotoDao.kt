package com.senac.atividade015.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Insert
    suspend fun insert(photo: Photo)

    @Delete
    suspend fun delete(photo: Photo)

    @Query("SELECT * FROM photos WHERE tripId = :tripId")
    fun getPhotosByTrip(tripId: Int): Flow<List<Photo>>
}
