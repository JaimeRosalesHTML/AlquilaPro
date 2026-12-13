package com.jaimerosales.alquilapro.ui.screens

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.AboutActivity
import kotlin.math.sqrt

// Displays the dashboard with an overview of rental income and properties
// Displays the dashboard with an overview and sensor feedback
@Composable
fun DashboardScreen(
    innerPadding: PaddingValues,
    propertyCount: Int,
    monthlyIncome: Int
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
                val acceleration = sqrt(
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
                    text = String.format(java.util.Locale.UK, "€%,d", monthlyIncome),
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