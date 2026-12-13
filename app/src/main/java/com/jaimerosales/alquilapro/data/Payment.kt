package com.jaimerosales.alquilapro.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A rent payment for one of the properties.
 *
 * It's linked to its property with a foreign key, and CASCADE means
 * that if the property gets deleted, its payments go with it.
 */
@Entity(
    tableName = "payments",
    foreignKeys = [ForeignKey(
        entity = Property::class,
        parentColumns = ["id"],
        childColumns = ["propertyId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("propertyId")] // Room recommends this so lookups by property stay quick
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyId: Int,
    val propertyName: String,
    val tenantName: String,
    val amount: Int,
    val dueDate: String,
    val isPaid: Boolean = false
)