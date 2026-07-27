package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

@Composable
fun ReportsScreen(viewModel: CrmViewModel, navController: NavController) {
    Column(modifier = Modifier.fillMaxSize()) {
        FinancialsContent(viewModel = viewModel, navController = navController)
    }
}

@Composable
fun FinancialsContent(viewModel: CrmViewModel, navController: NavController) {
    val invoices by viewModel.invoices.collectAsState()
    val payments by viewModel.payments.collectAsState()
    
    val totalRevenue = payments.sumOf { it.amount }
    
    val pendingRevenue = invoices.filter { it.status != "Paid" }.sumOf { invoice ->
        val paid = payments.filter { p -> p.invoiceId == invoice.id }.sumOf { p -> p.amount }
        invoice.grandTotal - paid
    }
    
    val overdueRevenue = invoices.filter { it.status == "Overdue" }.sumOf { invoice ->
        val paid = payments.filter { p -> p.invoiceId == invoice.id }.sumOf { p -> p.amount }
        invoice.grandTotal - paid
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = CardDefaults.outlinedCardBorder().copy(width = 1.dp, brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Financial Overview", style = MaterialTheme.typography.titleLarge)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Paid Revenue", style = MaterialTheme.typography.bodyMedium)
                        Text("$${String.format("%.2f", totalRevenue)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Outstanding Amount", style = MaterialTheme.typography.bodyMedium)
                        Text("$${String.format("%.2f", pendingRevenue)}", style = MaterialTheme.typography.titleMedium)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Overdue Amount", style = MaterialTheme.typography.bodyMedium)
                        Text("$${String.format("%.2f", overdueRevenue)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        
        if (invoices.isNotEmpty()) {
            item {
                Text("Invoices", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            }
            items(invoices, key = { it.id }) { invoice ->
                com.example.ui.components.InvoiceItem(
                    invoice = invoice,
                    onClick = { navController.navigate(Screen.InvoiceDetails.createRoute(invoice.id)) }
                )
            }
        }

        if (payments.isNotEmpty()) {
            item {
                Text("Payment History", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            }
            items(payments, key = { it.id }) { payment ->
                com.example.ui.components.PaymentItem(
                    payment = payment,
                    invoice = invoices.find { it.id == payment.invoiceId },
                    onClick = { navController.navigate(Screen.InvoiceDetails.createRoute(payment.invoiceId)) }
                )
            }
        }
    }
}
