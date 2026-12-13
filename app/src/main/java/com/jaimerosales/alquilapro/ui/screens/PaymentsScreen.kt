package com.jaimerosales.alquilapro.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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