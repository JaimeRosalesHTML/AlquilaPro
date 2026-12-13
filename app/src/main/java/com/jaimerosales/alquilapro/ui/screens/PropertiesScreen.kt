package com.jaimerosales.alquilapro.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.PropertyDetailsActivity
import com.jaimerosales.alquilapro.data.Property
import com.jaimerosales.alquilapro.sensors.TiltToScroll
import java.util.Locale

/**
 * Shows the properties saved in the Room database.
 * The user can add a property with a dialog form, delete one,
 * or switch on tilt scrolling to move through the list hands-free.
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

    // The list state is shared with the sensor so tilting can move it
    val listState = rememberLazyListState()
    var tiltEnabled by rememberSaveable { mutableStateOf(false) }
    val currentTilt = TiltToScroll(listState = listState, enabled = tiltEnabled)

    // Pop-up form for adding a new property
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
                        // number pad, since rent is always a number
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val rent = propertyRent.toIntOrNull()
                    // don't save anything until all the fields make sense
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

    // LazyColumn only builds the cards that are actually on screen,
    // so it stays smooth even with a long list
    LazyColumn(
        state = listState,
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "My Properties", style = MaterialTheme.typography.headlineMedium)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // live reading so you can see the sensor actually doing something
                    if (tiltEnabled) {
                        Text(
                            text = String.format(Locale.UK, "Tilt %.1f", currentTilt),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { tiltEnabled = !tiltEnabled }) {
                        Icon(
                            imageVector = if (tiltEnabled) Icons.Filled.ScreenRotation
                            else Icons.Outlined.ScreenRotation,
                            contentDescription = if (tiltEnabled) "Turn off tilt scrolling"
                            else "Turn on tilt scrolling",
                            tint = if (tiltEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Button(
                onClick = { showAddPropertyForm = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add Property") }
        }
        // using the id as key means only the changed card gets redrawn
        items(properties, key = { it.id }) { property ->
            PropertyCard(property = property, onDelete = { onDeleteProperty(property) })
        }
    }
}

/**
 * One property in the list. "View Details" opens the details screen,
 * "View Location" goes straight to a maps app.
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

            // Explicit intent: we name the exact Activity to open,
            // and send the property id along with it
            TextButton(onClick = {
                val intent = Intent(context, PropertyDetailsActivity::class.java)
                intent.putExtra(PropertyDetailsActivity.EXTRA_PROPERTY_ID, property.id)
                context.startActivity(intent)
            }) { Text("View Details") }

            // Implicit intent: Android picks an installed maps app
            TextButton(onClick = {
                val uri = Uri.parse("geo:0,0?q=${Uri.encode(property.location)}")
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, "No maps app found", Toast.LENGTH_SHORT).show()
                }
            }) { Text("View Location") }

            TextButton(onClick = onDelete) { Text("Delete Property") }
        }
    }
}