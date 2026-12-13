package com.jaimerosales.alquilapro.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object: the database operations available for properties.
 * Room generates the SQL implementation automatically at compile time.
 */
@Dao
interface PropertyDao {

    // Flow emits a new list every time the table changes,
    // so the UI updates automatically after an insert or delete.
    @Query("SELECT * FROM properties ORDER BY name")
    fun getAll(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getById(id: Int): Property?

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun count(): Int

    // suspend = runs in the background, never blocking the screen
    @Insert
    suspend fun insert(property: Property)

    @Delete
    suspend fun delete(property: Property)
}