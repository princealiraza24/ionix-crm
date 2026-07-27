package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.entity.InvoiceEntity
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditInvoiceScreen(viewModel: CrmViewModel, navController: NavController, invoiceId: Int?) {
    val invoices by viewModel.invoices.collectAsState()
    val invoice = invoices.find { it.id == invoiceId }

    if (invoice == null) {
        Text("Invoice not found")
        return
    }

    var invoiceNumber by remember { mutableStateOf(invoice.invoiceNumber) }
    var clientName by remember { mutableStateOf(invoice.clientName) }
    var services by remember { mutableStateOf(invoice.services) }
    var quantityStr by remember { mutableStateOf(invoice.quantity.toString()) }
    var unitPriceStr by remember { mutableStateOf(invoice.unitPrice.toString()) }
    var discountStr by remember { mutableStateOf(invoice.discount.toString()) }
    var taxStr by remember { mutableStateOf(invoice.tax.toString()) }
    
    var numberError by remember { mutableStateOf(false) }
    var clientError by remember { mutableStateOf(false) }

    val quantity = quantityStr.toIntOrNull() ?: 0
    val unitPrice = unitPriceStr.toDoubleOrNull() ?: 0.0
    val discount = discountStr.toDoubleOrNull() ?: 0.0
    val tax = taxStr.toDoubleOrNull() ?: 0.0
    
    val subtotal = quantity * unitPrice
    val grandTotal = subtotal - discount + tax

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Invoice") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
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
            OutlinedTextField(
                value = invoiceNumber,
                onValueChange = { invoiceNumber = it; numberError = false },
                label = { Text("Invoice Number *") },
                isError = numberError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it; clientError = false },
                label = { Text("Client Name *") },
                isError = clientError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = services,
                onValueChange = { services = it },
                label = { Text("Services Description") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { quantityStr = it },
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = unitPriceStr,
                    onValueChange = { unitPriceStr = it },
                    label = { Text("Unit Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = discountStr,
                    onValueChange = { discountStr = it },
                    label = { Text("Discount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = taxStr,
                    onValueChange = { taxStr = it },
                    label = { Text("Tax") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal", style = MaterialTheme.typography.titleMedium)
                Text(String.format("$%.2f", subtotal), style = MaterialTheme.typography.titleMedium)
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Grand Total", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text(String.format("$%.2f", grandTotal), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = {
                    if (invoiceNumber.isBlank()) numberError = true
                    if (clientName.isBlank()) clientError = true
                    
                    if (invoiceNumber.isNotBlank() && clientName.isNotBlank()) {
                        viewModel.updateInvoice(
                            invoice.copy(
                                invoiceNumber = invoiceNumber,
                                clientName = clientName,
                                services = services,
                                quantity = quantity,
                                unitPrice = unitPrice,
                                discount = discount,
                                tax = tax,
                                subtotal = subtotal,
                                grandTotal = grandTotal
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes", modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}
