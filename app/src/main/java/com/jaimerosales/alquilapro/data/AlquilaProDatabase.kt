package com.jaimerosales.alquilapro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The app's local SQLite database, saved on the phone as "alquilapro.db".
 * Only one copy is ever created (singleton) since opening a database is expensive.
 */
@Database(
    entities = [Property::class, Payment::class],
    version = 2, // bumped from 1 when the payments table was added
    exportSchema = false
)
abstract class AlquilaProDatabase : RoomDatabase() {

    abstract fun propertyDao(): PropertyDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile // makes sure every thread sees the same instance straight away
        private var instance: AlquilaProDatabase? = null

        fun getInstance(context: Context): AlquilaProDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlquilaProDatabase::class.java,
                    "alquilapro.db"
                )
                    // While still developing: if the tables change, start fresh
                    // instead of crashing. A real release would use a proper migration.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}