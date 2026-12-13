package com.jaimerosales.alquilapro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A rental property stored in the local Room database.
 * Each instance is one row in the "properties" table.
 */
@Entity(tableName = "properties")
data class Property(
    // Unique id, generated automatically by Room when a property is inserted
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val location: String,
    val monthlyRent: Int,          // whole euros, e.g. 1200
    val isOccupied: Boolean = true
)