package com.jaimerosales.alquilapro.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object: the database operations available for properties.
 * Room writes the actual SQL code for these when the app is built.
 */
@Dao
interface PropertyDao {

    // Flow sends a fresh list every time the table changes,
    // so the screens update by themselves after an insert or delete
    @Query("SELECT * FROM properties ORDER BY name")
    fun getAll(): Flow<List<Property>>

    // One-off read, handy when we just need the list once (e.g. creating sample payments)
    @Query("SELECT * FROM properties ORDER BY id")
    suspend fun getAllOnce(): List<Property>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getById(id: Int): Property?

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun count(): Int

    // suspend = runs in the background, never freezes the screen
    @Insert
    suspend fun insert(property: Property)

    @Delete
    suspend fun delete(property: Property)
}