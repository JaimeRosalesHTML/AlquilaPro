package com.jaimerosales.alquilapro.ui.screens

import android.content.Intent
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.AboutActivity
import java.util.Locale

/**
 * First screen of the app - a quick overview of how the landlord's
 * properties are doing. Both numbers come from the database.
 */
@Composable
fun DashboardScreen(
    innerPadding: PaddingValues,
    propertyCount: Int,
    monthlyIncome: Int
) {
    val context = LocalContext.current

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

        // Total of all the monthly rents saved in the app
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Monthly Income",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = String.format(Locale.UK, "€%,d", monthlyIncome),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Active Properties",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    // "1 Property" vs "3 Properties"
                    text = "$propertyCount ${if (propertyCount == 1) "Property" else "Properties"}",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Explicit intent to the About screen
        Button(
            onClick = { context.startActivity(Intent(context, AboutActivity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("About AlquilaPro")
        }
    }
}
