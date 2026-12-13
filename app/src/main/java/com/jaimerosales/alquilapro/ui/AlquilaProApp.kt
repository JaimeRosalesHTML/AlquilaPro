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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.jaimerosales.alquilapro.ui.screens.DashboardScreen
import com.jaimerosales.alquilapro.ui.screens.PaymentsScreen
import com.jaimerosales.alquilapro.ui.screens.PropertiesScreen


@Composable
fun AlquilaProApp() {
    var selectedScreen by remember { mutableStateOf("Dashboard") }

    // Shared property list for all screens
    var properties by remember {
        mutableStateOf(
            listOf(
                Triple("City Centre Apartment", "Dublin City Centre", "€1,200 / month"),
                Triple("Riverside Studio", "Malahide", "€850 / month"),
                Triple("Malahide House", "Malahide", "€1,600 / month")
            )
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedScreen == "Dashboard",
                    onClick = { selectedScreen = "Dashboard" },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Dashboard") }
                )

                NavigationBarItem(
                    selected = selectedScreen == "Properties",
                    onClick = { selectedScreen = "Properties" },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Apartment,
                            contentDescription = "Properties"
                        )
                    },
                    label = { Text("Properties") }
                )

                NavigationBarItem(
                    selected = selectedScreen == "Payments",
                    onClick = { selectedScreen = "Payments" },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "Payments"
                        )
                    },
                    label = { Text("Payments") }
                )
            }
        }
    ) { innerPadding ->

        when (selectedScreen) {
            "Dashboard" -> DashboardScreen(
                innerPadding = innerPadding,
                propertyCount = properties.size
            )

            "Properties" -> PropertiesScreen(
                innerPadding = innerPadding,
                properties = properties,
                onAddProperty = { newProperty ->
                    properties = properties + newProperty
                },
                onDeleteProperty = { index ->
                    properties = properties.filterIndexed { i, _ -> i != index }
                }
            )

            "Payments" -> PaymentsScreen(innerPadding)
        }
    }
}