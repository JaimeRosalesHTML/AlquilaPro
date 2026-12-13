package com.jaimerosales.alquilapro.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Database operations for rent payments. */
@Dao
interface PaymentDao {

    // Pending ones first, since those are the ones the landlord needs to chase
    @Query("SELECT * FROM payments ORDER BY isPaid ASC, dueDate")
    fun getAll(): Flow<List<Payment>>

    @Query("SELECT COUNT(*) FROM payments")
    suspend fun count(): Int

    @Insert
    suspend fun insert(payment: Payment)

    // Used for "Mark as paid" and also for the Undo button
    @Query("UPDATE payments SET isPaid = :paid WHERE id = :id")
    suspend fun setPaid(id: Int, paid: Boolean)
}