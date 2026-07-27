package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.components.DetailRow
import com.example.ui.components.StatusChip
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealDetailsScreen(viewModel: CrmViewModel, navController: NavController, dealId: Int?) {
    val deals by viewModel.deals.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val deal = deals.find { it.id == dealId }

    if (deal == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Deal not found")
        }
        return
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showInvoiceDialog by remember { mutableStateOf(false) }
    var invoiceNumberInput by remember { mutableStateOf("INV-${deal.id}") }
    val linkedInvoice = invoices.find { it.id == deal.invoiceId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(deal.title) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.EditDeal.createRoute(deal.id)) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            StatusChip(deal.status)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DetailRow("Client", deal.clientName)
                    DetailRow("Contractor", deal.contractorName.ifBlank { "Unassigned" })
                    DetailRow("Deal Value", "$${String.format("%.2f", deal.dealValue)}")
                    DetailRow(
                        "Commission",
                        if (deal.commissionType == "FIXED") "$${String.format("%.2f", deal.commissionValue)} flat" else "${deal.commissionValue}%"
                    )
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailRow("Your Commission", "$${String.format("%.2f", deal.commissionAmount)}")
                    DetailRow("Contractor Payout", "$${String.format("%.2f", deal.contractorPayout)}")
                }
            }

            if (deal.description.isNotBlank()) {
                Text("Description", style = MaterialTheme.typography.titleMedium)
                Text(deal.description, style = MaterialTheme.typography.bodyMedium)
            }

            if (deal.notes.isNotBlank()) {
                Text("Notes", style = MaterialTheme.typography.titleMedium)
                Text(deal.notes, style = MaterialTheme.typography.bodyMedium)
            }

            Text("Invoice", style = MaterialTheme.typography.titleMedium)
            if (linkedInvoice != null) {
                com.example.ui.components.InvoiceItem(linkedInvoice) {
                    navController.navigate(Screen.InvoiceDetails.createRoute(linkedInvoice.id))
                }
            } else {
                OutlinedButton(onClick = { showInvoiceDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Generate Client Invoice")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Deal") },
            text = { Text("Are you sure you want to delete this deal? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteDeal(deal)
                    showDeleteDialog = false
                    navController.popBackStack()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showInvoiceDialog) {
        AlertDialog(
            onDismissRequest = { showInvoiceDialog = false },
            title = { Text("Generate Invoice") },
            text = {
                OutlinedTextField(
                    value = invoiceNumberInput,
                    onValueChange = { invoiceNumberInput = it },
                    label = { Text("Invoice Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.generateInvoiceForDeal(deal, invoiceNumberInput)
                    showInvoiceDialog = false
                }) { Text("Generate") }
            },
            dismissButton = {
                TextButton(onClick = { showInvoiceDialog = false }) { Text("Cancel") }
            }
        )
    }
}
