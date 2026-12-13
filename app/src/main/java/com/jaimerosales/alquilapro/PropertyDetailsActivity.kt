package com.jaimerosales.alquilapro

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.data.AlquilaProDatabase
import com.jaimerosales.alquilapro.data.Property
import com.jaimerosales.alquilapro.ui.theme.AlquilaProTheme
import java.util.Locale

/**
 * Shows the full details of one property.
 *
 * It's opened from the Properties screen with an explicit intent, and the
 * id of the chosen property travels inside that intent as an extra.
 */
class PropertyDetailsActivity : ComponentActivity() {

    companion object {
        // Same key is used when sending and when reading, so keep it in one place
        const val EXTRA_PROPERTY_ID = "property_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Read the id that the Properties screen put in the intent.
        // -1 is just a fallback in case nothing was sent.
        val propertyId = intent.getIntExtra(EXTRA_PROPERTY_ID, -1)

        setContent {
            AlquilaProTheme {
                PropertyDetailsScreen(propertyId = propertyId, onBack = { finish() })
            }
        }
    }
}

/**
 * Loads the property from the database using the id and shows its info,
 * plus buttons to open it on a map or share it with another app.
 */
@Composable
fun PropertyDetailsScreen(propertyId: Int, onBack: () -> Unit) {
    val context = LocalContext.current

    var property by remember { mutableStateOf<Property?>(null) }
    var loaded by remember { mutableStateOf(false) }

    // Runs once when the screen opens; the DAO call happens off the main thread
    LaunchedEffect(propertyId) {
        property = AlquilaProDatabase.getInstance(context).propertyDao().getById(propertyId)
        loaded = true
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val p = property

            when {
                !loaded -> Text("Loading...")

                p == null -> {
                    // e.g. the property was deleted in the meantime
                    Text("Property not found")
                    OutlinedButton(onClick = onBack) { Text("Back") }
                }

                else -> {
                    Text(p.name, style = MaterialTheme.typography.headlineMedium)
                    Text(p.location, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        String.format(Locale.UK, "€%,d / month", p.monthlyRent),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(if (p.isOccupied) "Status: Occupied" else "Status: Vacant")

                    // Implicit intent - we don't pick the app, Android finds one that handles maps
                    Button(
                        onClick = {
                            val uri = Uri.parse("geo:0,0?q=${Uri.encode(p.location)}")
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(context, "No maps app found", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Open Location") }

                    // Another implicit intent, this time sending the property's data
                    // to whatever app the user picks (WhatsApp, Gmail, etc.)
                    Button(
                        onClick = {
                            val shareText = "${p.name}\n${p.location}\n" +
                                    String.format(Locale.UK, "€%,d / month", p.monthlyRent)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share property"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Share Property") }

                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back")
                    }
                }
            }
        }
    }
}