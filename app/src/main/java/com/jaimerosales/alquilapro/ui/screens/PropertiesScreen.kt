package com.jaimerosales.alquilapro.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Displays properties and allows users to add and delete them
@Composable
fun PropertiesScreen(
    innerPadding: PaddingValues,
    properties: List<Triple<String, String, String>>,
    onAddProperty: (Triple<String, String, String>) -> Unit,
    onDeleteProperty: (Int) -> Unit
) {
    var showAddPropertyForm by remember { mutableStateOf(false) }

    var propertyName by remember { mutableStateOf("") }
    var propertyLocation by remember { mutableStateOf("") }
    var propertyRent by remember { mutableStateOf("") }

    // Popup for adding a new property
    if (showAddPropertyForm) {
        AlertDialog(
            onDismissRequest = {
                showAddPropertyForm = false
            },
            title = {
                Text("Add New Property")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = propertyName,
                        onValueChange = { propertyName = it },
                        label = { Text("Property name") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = propertyLocation,
                        onValueChange = { propertyLocation = it },
                        label = { Text("Location") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = propertyRent,
                        onValueChange = { propertyRent = it },
                        label = { Text("Monthly rent (€)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            propertyName.isNotBlank() &&
                            propertyLocation.isNotBlank() &&
                            propertyRent.isNotBlank() &&
                            propertyRent.toDoubleOrNull() != null
                        ) {
                            onAddProperty(
                                Triple(
                                    propertyName,
                                    propertyLocation,
                                    "€$propertyRent / month"
                                )
                            )

                            propertyName = ""
                            propertyLocation = ""
                            propertyRent = ""

                            showAddPropertyForm = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddPropertyForm = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Correctly sized scrollable properties screen
    Column(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "My Properties",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                showAddPropertyForm = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Property")
        }

        Spacer(modifier = Modifier.height(16.dp))

        properties.forEachIndexed { index, property ->
            PropertyCard(
                name = property.first,
                location = property.second,
                rent = property.third,
                onDelete = {
                    onDeleteProperty(index)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// Reusable card displaying property details, location and delete option
@Composable
fun PropertyCard(
    name: String,
    location: String,
    rent: String,
    onDelete: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = location,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = rent,
                style = MaterialTheme.typography.titleMedium
            )

            // Opens the location in a maps application
            TextButton(
                onClick = {
                    val uri = Uri.parse("geo:0,0?q=${Uri.encode(location)}")
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    context.startActivity(intent)
                }
            ) {
                Text("View Location")
            }

            // Deletes this property
            TextButton(
                onClick = onDelete
            ) {
                Text("Delete Property")
            }
        }
    }
}