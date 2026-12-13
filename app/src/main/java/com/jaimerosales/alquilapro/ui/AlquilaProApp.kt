package com.jaimerosales.alquilapro.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jaimerosales.alquilapro.ui.screens.DashboardScreen
import com.jaimerosales.alquilapro.ui.screens.PaymentsScreen
import com.jaimerosales.alquilapro.ui.screens.PropertiesScreen

/**
 * Main layout of the app: the bottom navigation bar plus whichever
 * screen is currently selected.
 */
@Composable
fun AlquilaProApp(viewModel: PropertyViewModel = viewModel()) {

    // rememberSaveable so we stay on the same tab if the phone is rotated
    var selectedScreen by rememberSaveable { mutableStateOf("Dashboard") }

    // Both lists come straight from the database and update on their own
    val properties by viewModel.properties.collectAsState()
    val payments by viewModel.payments.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedScreen == "Dashboard",
                    onClick = { selectedScreen = "Dashboard" },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = selectedScreen == "Properties",
                    onClick = { selectedScreen = "Properties" },
                    icon = { Icon(Icons.Default.Apartment, contentDescription = null) },
                    label = { Text("Properties") }
                )
                NavigationBarItem(
                    selected = selectedScreen == "Payments",
                    onClick = { selectedScreen = "Payments" },
                    icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                    label = { Text("Payments") }
                )
            }
        }
    ) { innerPadding ->

        when (selectedScreen) {
            "Dashboard" -> DashboardScreen(
                innerPadding = innerPadding,
                propertyCount = properties.size,
                // worked out from the saved rents instead of being hardcoded
                monthlyIncome = properties.sumOf { it.monthlyRent }
            )

            "Properties" -> PropertiesScreen(
                innerPadding = innerPadding,
                properties = properties,
                onAddProperty = { name, location, rent ->
                    viewModel.addProperty(name, location, rent)
                },
                onDeleteProperty = { property ->
                    viewModel.deleteProperty(property)
                }
            )

            "Payments" -> PaymentsScreen(
                innerPadding = innerPadding,
                payments = payments,
                onSetPaid = { payment, paid -> viewModel.setPaymentPaid(payment, paid) }
            )
        }
    }
}