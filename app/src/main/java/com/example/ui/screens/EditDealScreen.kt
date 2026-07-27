package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDealScreen(viewModel: CrmViewModel, navController: NavController, dealId: Int?) {
    val deals by viewModel.deals.collectAsState()
    val contractors by viewModel.contractors.collectAsState()
    val deal = deals.find { it.id == dealId }

    if (deal == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Deal not found")
        }
        return
    }

    var title by remember { mutableStateOf(deal.title) }
    var description by remember { mutableStateOf(deal.description) }
    var dealValueText by remember { mutableStateOf(if (deal.dealValue == 0.0) "" else deal.dealValue.toString()) }
    var commissionType by remember { mutableStateOf(deal.commissionType) }
    var commissionValueText by remember { mutableStateOf(if (deal.commissionValue == 0.0) "" else deal.commissionValue.toString()) }
    var status by remember { mutableStateOf(deal.status) }
    var notes by remember { mutableStateOf(deal.notes) }

    var contractorExpanded by remember { mutableStateOf(false) }
    var selectedContractorId by remember { mutableStateOf(deal.contractorId) }
    var selectedContractorName by remember { mutableStateOf(deal.contractorName) }

    var titleError by remember { mutableStateOf(false) }

    val dealValue = dealValueText.toDoubleOrNull() ?: 0.0
    val commissionValue = commissionValueText.toDoubleOrNull() ?: 0.0
    val previewCommission = if (commissionType == "FIXED") commissionValue else dealValue * (commissionValue / 100.0)
    val previewCommissionClamped = previewCommission.coerceIn(0.0, dealValue.coerceAtLeast(0.0))
    val previewPayout = (dealValue - previewCommissionClamped).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Deal") },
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
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Deal Title *") },
                isError = titleError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("Client: ${deal.clientName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            ExposedDropdownMenuBox(expanded = contractorExpanded, onExpandedChange = { contractorExpanded = it }) {
                OutlinedTextField(
                    value = selectedContractorName.ifBlank { "Unassigned" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Contractor") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = contractorExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = contractorExpanded, onDismissRequest = { contractorExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Unassigned") },
                        onClick = {
                            selectedContractorId = null
                            selectedContractorName = ""
                            contractorExpanded = false
                        }
                    )
                    contractors.forEach { contractor ->
                        DropdownMenuItem(
                            text = { Text(contractor.name) },
                            onClick = {
                                selectedContractorId = contractor.id
                                selectedContractorName = contractor.name
                                contractorExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = dealValueText,
                onValueChange = { dealValueText = it },
                label = { Text("Deal Value ($) *") },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("Your Commission", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = commissionType == "PERCENT", onClick = { commissionType = "PERCENT" }, label = { Text("Percentage") })
                FilterChip(selected = commissionType == "FIXED", onClick = { commissionType = "FIXED" }, label = { Text("Fixed Amount") })
            }
            OutlinedTextField(
                value = commissionValueText,
                onValueChange = { commissionValueText = it },
                label = { Text(if (commissionType == "PERCENT") "Commission (%)" else "Commission ($)") },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (dealValue > 0) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Your commission", style = MaterialTheme.typography.bodyMedium)
                            Text("$${String.format("%.2f", previewCommissionClamped)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Contractor payout", style = MaterialTheme.typography.bodyMedium)
                            Text("$${String.format("%.2f", previewPayout)}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Proposed", "Active", "Completed", "Paid Out", "Cancelled").forEach { option ->
                    FilterChip(selected = status == option, onClick = { status = option }, label = { Text(option) })
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@Button
                    }
                    viewModel.updateDeal(
                        deal.copy(
                            title = title,
                            contractorId = selectedContractorId,
                            contractorName = selectedContractorName,
                            description = description,
                            dealValue = dealValue,
                            commissionType = commissionType,
                            commissionValue = commissionValue,
                            status = status,
                            notes = notes
                        )
                    )
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes", modifier = Modifier.padding(vertical = 8.dp))
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
