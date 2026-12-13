package com.jaimerosales.alquilapro.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.data.Property
import java.util.Locale

/**
 * Shows the properties saved in the Room database.
 * The user can add a property with a dialog form or delete an existing one.
 */
@Composable
fun PropertiesScreen(
    innerPadding: PaddingValues,
    properties: List<Property>,
    onAddProperty: (name: String, location: String, rent: Int) -> Unit,
    onDeleteProperty: (Property) -> Unit
) {
    var showAddPropertyForm by remember { mutableStateOf(false) }
    var propertyName by remember { mutableStateOf("") }
    var propertyLocation by remember { mutableStateOf("") }
    var propertyRent by remember { mutableStateOf("") }

    // Dialog form for adding a new property
    if (showAddPropertyForm) {
        AlertDialog(
            onDismissRequest = { showAddPropertyForm = false },
            title = { Text("Add New Property") },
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
                        singleLine = true,
                        // Shows a numeric keyboard for the rent field
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val rent = propertyRent.toIntOrNull()
                    // Only save when every field is valid
                    if (propertyName.isNotBlank() && propertyLocation.isNotBlank() &&
                        rent != null && rent > 0
                    ) {
                        onAddProperty(propertyName.trim(), propertyLocation.trim(), rent)
                        propertyName = ""
                        propertyLocation = ""
                        propertyRent = ""
                        showAddPropertyForm = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddPropertyForm = false }) { Text("Cancel") }
            }
        )
    }

    // LazyColumn only draws the cards visible on screen,
    // which is more efficient than a normal scrolling Column.
    LazyColumn(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "My Properties", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Button(
                onClick = { showAddPropertyForm = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add Property") }
        }
        // key = id lets Compose redraw only the card that changed
        items(properties, key = { it.id }) { property ->
            PropertyCard(property = property, onDelete = { onDeleteProperty(property) })
        }
    }
}

/**
 * Card showing one property, with a button to open its location in a
 * maps app (implicit intent) and a button to delete it.
 */
@Composable
fun PropertyCard(property: Property, onDelete: () -> Unit) {
    val context = LocalContext.current

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = property.name, style = MaterialTheme.typography.titleMedium)
            Text(text = property.location, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = String.format(Locale.UK, "€%,d / month", property.monthlyRent),
                style = MaterialTheme.typography.titleMedium
            )

            // Implicit intent: Android chooses an installed app able to show a location
            TextButton(onClick = {
                val uri = Uri.parse("geo:0,0?q=${Uri.encode(property.location)}")
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: ActivityNotFoundException) {
                    // No maps app installed: show a message instead of crashing
                    Toast.makeText(context, "No maps app found", Toast.LENGTH_SHORT).show()
                }
            }) { Text("View Location") }

            TextButton(onClick = onDelete) { Text("Delete Property") }
        }
    }
}