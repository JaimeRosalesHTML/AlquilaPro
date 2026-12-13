package com.jaimerosales.alquilapro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jaimerosales.alquilapro.data.Payment
import kotlinx.coroutines.launch
import java.util.Locale

/** The three filter options shown above the list. */
enum class PaymentFilter(val label: String) {
    ALL("All"),
    PAID("Paid"),
    PENDING("Pending")
}

/**
 * Rent payments saved in the database. Shows how much has been collected
 * vs what's still pending, lets you filter the list, and mark a payment as paid
 * (with an Undo in case you tapped it by mistake).
 */
@Composable
fun PaymentsScreen(
    innerPadding: PaddingValues,
    payments: List<Payment>,
    onSetPaid: (Payment, Boolean) -> Unit
) {
    // rememberSaveable keeps the chosen filter if the phone is rotated
    var filter by rememberSaveable { mutableStateOf(PaymentFilter.ALL) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val collected = payments.filter { it.isPaid }.sumOf { it.amount }
    val pending = payments.filter { !it.isPaid }.sumOf { it.amount }

    val shownPayments = when (filter) {
        PaymentFilter.ALL -> payments
        PaymentFilter.PAID -> payments.filter { it.isPaid }
        PaymentFilter.PENDING -> payments.filter { !it.isPaid }
    }

    Box(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(text = "Payments", style = MaterialTheme.typography.headlineMedium)
            }

            // Quick summary at the top
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Collected", style = MaterialTheme.typography.labelLarge)
                            Text(
                                euro(collected),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Pending", style = MaterialTheme.typography.labelLarge)
                            Text(
                                euro(pending),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentFilter.entries.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            if (shownPayments.isEmpty()) {
                item { Text("Nothing to show here.") }
            }

            items(shownPayments, key = { it.id }) { payment ->
                PaymentCard(
                    payment = payment,
                    onMarkPaid = {
                        onSetPaid(payment, true)
                        // little pop-up at the bottom with a way to undo
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "${payment.tenantName}'s payment marked as paid",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                onSetPaid(payment, false)
                            }
                        }
                    }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/** One payment in the list. Only pending ones get the "Mark as paid" button. */
@Composable
fun PaymentCard(payment: Payment, onMarkPaid: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = payment.tenantName, style = MaterialTheme.typography.titleMedium)
            Text(text = payment.propertyName, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = euro(payment.amount), style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (payment.isPaid) "Paid" else "Pending · due ${payment.dueDate}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (payment.isPaid) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )

            if (!payment.isPaid) {
                TextButton(onClick = onMarkPaid) { Text("Mark as paid") }
            }
        }
    }
}

// Keeps the € format the same everywhere on this screen, e.g. €1,200
private fun euro(amount: Int): String = String.format(Locale.UK, "€%,d", amount)