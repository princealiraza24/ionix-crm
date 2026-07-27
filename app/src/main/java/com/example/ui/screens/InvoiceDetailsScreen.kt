package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.data.entity.InvoiceEntity
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDetailsScreen(viewModel: CrmViewModel, navController: NavController, invoiceId: Int?) {
    val invoices by viewModel.invoices.collectAsState()
    val invoice = invoices.find { it.id == invoiceId }
    val payments by viewModel.payments.collectAsState()
    val invoicePayments = payments.filter { it.invoiceId == invoiceId }
    val totalPaid = invoicePayments.sumOf { it.amount }
    val outstandingBalance = (invoice?.grandTotal ?: 0.0) - totalPaid

    if (invoice == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Invoice not found")
        }
        return
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showAddPaymentDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Invoice ${invoice.invoiceNumber}") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { generatePdf(context, invoice) }) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Generate PDF")
                    }
                    IconButton(onClick = { navController.navigate(Screen.EditInvoice.createRoute(invoice.id)) }) {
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Client", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(invoice.clientName, style = MaterialTheme.typography.headlineSmall)
                }
                
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when (invoice.status) {
                        "Paid" -> MaterialTheme.colorScheme.primaryContainer
                        "Overdue" -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.padding(top = 8.dp),
                    onClick = { showStatusDialog = true }
                ) {
                    Text(
                        text = invoice.status,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = when (invoice.status) {
                            "Paid" -> MaterialTheme.colorScheme.onPrimaryContainer
                            "Overdue" -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }

            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            Text("Date: ${dateFormat.format(Date(invoice.createdAt))}", style = MaterialTheme.typography.bodyMedium)

            HorizontalDivider()

            Text("Services", style = MaterialTheme.typography.titleMedium)
            Text(if (invoice.services.isNotBlank()) invoice.services else "No description", style = MaterialTheme.typography.bodyMedium)
            
            HorizontalDivider()

            @Composable
            fun AmountRow(label: String, value: Double, isTotal: Boolean = false) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
                    Text(String.format("$%.2f", value), style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
                }
            }

            AmountRow("Quantity", invoice.quantity.toDouble())
            AmountRow("Unit Price", invoice.unitPrice)
            AmountRow("Subtotal", invoice.subtotal)
            AmountRow("Discount", invoice.discount)
            AmountRow("Tax", invoice.tax)
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Grand Total", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text(String.format("$%.2f", invoice.grandTotal), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Payments", style = MaterialTheme.typography.titleLarge)
                if (outstandingBalance > 0) {
                    TextButton(onClick = { showAddPaymentDialog = true }) {
                        Text("Add Payment")
                    }
                }
            }
            
            if (invoicePayments.isEmpty()) {
                Text("No payments made yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                invoicePayments.forEach { payment ->
                    com.example.ui.components.PaymentItem(payment = payment, invoice = invoice)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            AmountRow("Total Paid", totalPaid, isTotal = true)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Outstanding", style = MaterialTheme.typography.titleMedium, color = if (outstandingBalance > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                Text(String.format("$%.2f", outstandingBalance), style = MaterialTheme.typography.titleMedium, color = if (outstandingBalance > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        var newPaymentAmount by remember { mutableStateOf(outstandingBalance.toString()) }
        if (showAddPaymentDialog) {
            AlertDialog(
                onDismissRequest = { showAddPaymentDialog = false },
                title = { Text("Add Payment") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Outstanding Balance: $${String.format("%.2f", outstandingBalance)}")
                        OutlinedTextField(
                            value = newPaymentAmount,
                            onValueChange = { newPaymentAmount = it },
                            label = { Text("Amount ($)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val amount = newPaymentAmount.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            viewModel.addPayment(invoice.id, amount, System.currentTimeMillis())
                            if (outstandingBalance - amount <= 0) {
                                viewModel.updateInvoice(invoice.copy(status = "Paid"))
                            }
                            showAddPaymentDialog = false
                        }
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddPaymentDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Invoice") },
                text = { Text("Are you sure you want to delete this invoice? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteInvoice(invoice)
                            showDeleteDialog = false
                            navController.popBackStack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showStatusDialog) {
            AlertDialog(
                onDismissRequest = { showStatusDialog = false },
                title = { Text("Update Status") },
                text = {
                    Column {
                        listOf("Pending", "Paid", "Overdue").forEach { status ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = invoice.status == status,
                                    onClick = {
                                        viewModel.updateInvoice(invoice.copy(status = status))
                                        showStatusDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(status)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showStatusDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

private fun generatePdf(context: Context, invoice: InvoiceEntity) {
    try {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = document.startPage(pageInfo)
        
        val canvas: Canvas = page.canvas
        val paint = Paint()
        
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("INVOICE", 50f, 80f, paint)
        
        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Invoice Number: ${invoice.invoiceNumber}", 50f, 120f, paint)
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        canvas.drawText("Date: ${dateFormat.format(Date(invoice.createdAt))}", 50f, 140f, paint)
        
        canvas.drawText("Client: ${invoice.clientName}", 50f, 180f, paint)
        canvas.drawText("Status: ${invoice.status}", 50f, 200f, paint)
        
        paint.isFakeBoldText = true
        canvas.drawText("Services:", 50f, 240f, paint)
        
        paint.isFakeBoldText = false
        val servicesLines = invoice.services.split("\n")
        var y = 260f
        for (line in servicesLines) {
            canvas.drawText(line, 50f, y, paint)
            y += 20f
        }
        
        y += 20f
        canvas.drawText("Quantity: ${invoice.quantity}", 50f, y, paint)
        y += 20f
        canvas.drawText("Unit Price: ${String.format("$%.2f", invoice.unitPrice)}", 50f, y, paint)
        y += 20f
        canvas.drawText("Subtotal: ${String.format("$%.2f", invoice.subtotal)}", 50f, y, paint)
        y += 20f
        canvas.drawText("Discount: ${String.format("$%.2f", invoice.discount)}", 50f, y, paint)
        y += 20f
        canvas.drawText("Tax: ${String.format("$%.2f", invoice.tax)}", 50f, y, paint)
        
        y += 40f
        paint.isFakeBoldText = true
        paint.textSize = 18f
        canvas.drawText("Grand Total: ${String.format("$%.2f", invoice.grandTotal)}", 50f, y, paint)

        document.finishPage(page)
        
        val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Invoices")
        if (!directory.exists()) {
            directory.mkdirs()
        }
        
        val file = File(directory, "Invoice_${invoice.invoiceNumber}.pdf")
        document.writeTo(FileOutputStream(file))
        document.close()
        
        Toast.makeText(context, "PDF saved to Documents/Invoices", Toast.LENGTH_LONG).show()
        
        // Optionally, open the PDF using an Intent
        /*
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open PDF"))
        */
        
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to generate PDF: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
