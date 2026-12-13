package com.jaimerosales.alquilapro.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jaimerosales.alquilapro.data.AlquilaProDatabase
import com.jaimerosales.alquilapro.data.Payment
import com.jaimerosales.alquilapro.data.Property
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Sits between the screens and the Room database.
 * A ViewModel survives screen rotation, so nothing gets reloaded just because the phone turned.
 */
class PropertyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AlquilaProDatabase.getInstance(application)
    private val propertyDao = db.propertyDao()
    private val paymentDao = db.paymentDao()

    /** Live list of properties - updates on its own when the table changes. */
    val properties: StateFlow<List<Property>> = propertyDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Live list of payments, pending ones first. */
    val payments: StateFlow<List<Payment>> = paymentDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // First launch: the database is empty, so fill it with some sample data
        viewModelScope.launch {
            if (propertyDao.count() == 0) {
                propertyDao.insert(Property(name = "City Centre Apartment", location = "Dublin City Centre", monthlyRent = 1200))
                propertyDao.insert(Property(name = "Riverside Studio", location = "Malahide", monthlyRent = 850))
                propertyDao.insert(Property(name = "Malahide House", location = "Malahide", monthlyRent = 1600))
            }

            if (paymentDao.count() == 0) {
                // tenant name + whether they've paid this month
                val tenants = listOf(
                    "John Murphy" to true,
                    "Sarah Kelly" to true,
                    "Michael Byrne" to false
                )
                // match the first three properties with a tenant each
                propertyDao.getAllOnce().take(3).zip(tenants).forEach { (property, tenant) ->
                    paymentDao.insert(
                        Payment(
                            propertyId = property.id,
                            propertyName = property.name,
                            tenantName = tenant.first,
                            amount = property.monthlyRent,
                            dueDate = "01 Dec 2026",
                            isPaid = tenant.second
                        )
                    )
                }
            }
        }
    }

    /** Saves a new property in the database (runs in the background). */
    fun addProperty(name: String, location: String, monthlyRent: Int) {
        viewModelScope.launch {
            propertyDao.insert(Property(name = name, location = location, monthlyRent = monthlyRent))
        }
    }

    /** Deletes a property - its payments are removed too because of the CASCADE rule. */
    fun deleteProperty(property: Property) {
        viewModelScope.launch { propertyDao.delete(property) }
    }

    /** Marks a payment as paid, or back to pending when the user taps Undo. */
    fun setPaymentPaid(payment: Payment, paid: Boolean) {
        viewModelScope.launch { paymentDao.setPaid(payment.id, paid) }
    }
}