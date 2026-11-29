package com.jaimerosales.alquilapro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.ui.theme.AlquilaProTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import android.content.Intent
import android.net.Uri
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

// Main activity that launches the AlquilaPro application
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AlquilaProTheme {
                AlquilaProApp()
            }
        }
    }
}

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
// Displays the dashboard with an overview of rental income and properties
// Displays the dashboard with an overview and sensor feedback
@Composable
fun DashboardScreen(
    innerPadding: PaddingValues,
    propertyCount: Int
) {
    val context = LocalContext.current

    // State updated when the phone detects a shake
    var shakeCount by remember { mutableStateOf(0) }
    var isShaking by remember { mutableStateOf(false) }

    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE)
            as SensorManager

    DisposableEffect(sensorManager) {

        val accelerometer = sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

        val sensorListener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                // Detect strong movement when the phone is shaken
                val acceleration = kotlin.math.sqrt(
                    x * x + y * y + z * z
                )

                if (acceleration > 20 && !isShaking) {
                    shakeCount++
                    isShaking = true
                }

                if (acceleration < 12) {
                    isShaking = false
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
                // No action needed when sensor accuracy changes
            }
        }

        if (accelerometer != null) {
            sensorManager.registerListener(
                sensorListener,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(20.dp)
    ) {
        Text(
            text = "Welcome to AlquilaPro",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Manage your rental properties in one place",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Monthly Income",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "€2,450",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Active Properties",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$propertyCount ${if (propertyCount == 1) "Property" else "Properties"}",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        // Displays feedback from the phone's accelerometer
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Motion Sensor",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Shakes detected: $shakeCount",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = if (shakeCount > 0) {
                        "Motion detected! Sensor is working."
                    } else {
                        "Shake your phone to test the sensor."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val intent = Intent(context, AboutActivity::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("About AlquilaPro")
        }
    }
}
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



// Displays rental payment information for the properties
@Composable
fun PaymentsScreen(innerPadding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(20.dp)
    ) {
        Text(
            text = "Payments",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        PaymentCard(
            tenant = "John Murphy",
            property = "City Centre Apartment",
            amount = "€1,200",
            status = "Paid"
        )

        Spacer(modifier = Modifier.height(12.dp))

        PaymentCard(
            tenant = "Sarah Kelly",
            property = "Riverside Studio",
            amount = "€850",
            status = "Paid"
        )

        Spacer(modifier = Modifier.height(12.dp))

        PaymentCard(
            tenant = "Michael Byrne",
            property = "Malahide House",
            amount = "€1,600",
            status = "Pending"
        )
    }
}

@Composable
fun PaymentCard(
    tenant: String,
    property: String,
    amount: String,
    status: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = tenant,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = property,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}