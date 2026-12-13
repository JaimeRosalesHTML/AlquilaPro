package com.jaimerosales.alquilapro.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jaimerosales.alquilapro.data.AlquilaProDatabase
import com.jaimerosales.alquilapro.data.Property
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Connects the screens to the Room database.
 *
 * A ViewModel survives screen rotation, so the data is not reloaded
 * every time the device is rotated.
 */
class PropertyViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AlquilaProDatabase.getInstance(application).propertyDao()

    /** Live list of properties; updates automatically when the table changes. */
    val properties: StateFlow<List<Property>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // On the very first launch the database is empty, so insert sample properties.
        viewModelScope.launch {
            if (dao.count() == 0) {
                dao.insert(Property(name = "City Centre Apartment", location = "Dublin City Centre", monthlyRent = 1200))
                dao.insert(Property(name = "Riverside Studio", location = "Malahide", monthlyRent = 850))
                dao.insert(Property(name = "Malahide House", location = "Malahide", monthlyRent = 1600, isOccupied = false))
            }
        }
    }

    /** Saves a new property in the database (runs in the background). */
    fun addProperty(name: String, location: String, monthlyRent: Int) {
        viewModelScope.launch {
            dao.insert(Property(name = name, location = location, monthlyRent = monthlyRent))
        }
    }

    /** Removes a property from the database. */
    fun deleteProperty(property: Property) {
        viewModelScope.launch { dao.delete(property) }
    }
}