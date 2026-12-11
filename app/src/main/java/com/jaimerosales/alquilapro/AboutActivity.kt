package com.jaimerosales.alquilapro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.ui.theme.AlquilaProTheme

/**
 * Activity that shows general information about the AlquilaPro app.
 *
 * It is opened from MainActivity using an explicit intent, which names
 * this class directly as the destination. It is a separate Activity, not a
 * Compose screen inside MainActivity, so it has its own entry in the
 * back stack and closes independently.
 */
class AboutActivity : ComponentActivity() {

    /**
     * Called when the Activity is created.
     * Sets the Compose content, wrapped in the app theme so it uses the
     * same colours and typography as the rest of AlquilaPro.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AlquilaProTheme {
                AboutScreen()
            }
        }
    }
}

/**
 * The layout of the About page: a title, a description of the app
 * and a Back button.
 */
@Composable
fun AboutScreen() {
    // Get the Activity that hosts this composable, so the Back button can close it.
    val activity = LocalContext.current as ComponentActivity

    // Column stacks its children vertically; here they are centred on the screen.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "About AlquilaPro",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "AlquilaPro helps landlords manage their rental properties and payments.",
            modifier = Modifier.padding(top = 16.dp)
        )

        // finish() closes this Activity and returns the user to the previous
        // screen (MainActivity), the same as pressing the system Back button.
        Button(
            onClick = { activity.finish() },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Back")
        }
    }
}