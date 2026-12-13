package com.jaimerosales.alquilapro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The app's local SQLite database, saved on the device as "alquilapro.db".
 * Only one instance is created (singleton) because opening a database is expensive.
 */
@Database(entities = [Property::class], version = 1, exportSchema = false)
abstract class AlquilaProDatabase : RoomDatabase() {

    abstract fun propertyDao(): PropertyDao

    companion object {
        @Volatile // makes the instance immediately visible to all threads
        private var instance: AlquilaProDatabase? = null

        fun getInstance(context: Context): AlquilaProDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlquilaProDatabase::class.java,
                    "alquilapro.db"
                )
                    // During development, if the table structure changes,
                    // recreate the database instead of crashing.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}