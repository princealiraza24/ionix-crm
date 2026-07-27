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
import com.example.data.entity.DealEntity
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDealScreen(viewModel: CrmViewModel, navController: NavController) {
    val clients by viewModel.clients.collectAsState()
    val contractors by viewModel.contractors.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dealValueText by remember { mutableStateOf("") }
    var commissionType by remember { mutableStateOf("PERCENT") }
    var commissionValueText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var clientExpanded by remember { mutableStateOf(false) }
    var selectedClientId by remember { mutableStateOf<Int?>(null) }
    var selectedClientName by remember { mutableStateOf("") }

    var contractorExpanded by remember { mutableStateOf(false) }
    var selectedContractorId by remember { mutableStateOf<Int?>(null) }
    var selectedContractorName by remember { mutableStateOf("") }

    var titleError by remember { mutableStateOf(false) }
    var clientErrorState by remember { mutableStateOf(false) }

    val dealValue = dealValueText.toDoubleOrNull() ?: 0.0
    val commissionValue = commissionValueText.toDoubleOrNull() ?: 0.0
    val previewCommission = if (commissionType == "FIXED") commissionValue else dealValue * (commissionValue / 100.0)
    val previewCommissionClamped = previewCommission.coerceIn(0.0, dealValue.coerceAtLeast(0.0))
    val previewPayout = (dealValue - previewCommissionClamped).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Deal") },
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
                placeholder = { Text("e.g. Website redesign for Acme Corp") },
                isError = titleError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            ExposedDropdownMenuBox(expanded = clientExpanded, onExpandedChange = { clientExpanded = it }) {
                OutlinedTextField(
                    value = selectedClientName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Client *") },
                    isError = clientErrorState,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = clientExpanded, onDismissRequest = { clientExpanded = false }) {
                    if (clients.isEmpty()) {
                        DropdownMenuItem(text = { Text("No clients yet — add one first") }, onClick = { clientExpanded = false })
                    }
                    clients.forEach { client ->
                        DropdownMenuItem(
                            text = { Text(client.name) },
                            onClick = {
                                selectedClientId = client.id
                                selectedClientName = client.name
                                clientErrorState = false
                                clientExpanded = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(expanded = contractorExpanded, onExpandedChange = { contractorExpanded = it }) {
                OutlinedTextField(
                    value = selectedContractorName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Contractor (optional)") },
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
                placeholder = { Text("Total amount the client pays") },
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
                    var valid = true
                    if (title.isBlank()) { titleError = true; valid = false }
                    if (selectedClientId == null) { clientErrorState = true; valid = false }
                    if (valid) {
                        viewModel.addDeal(
                            DealEntity(
                                title = title,
                                clientId = selectedClientId!!,
                                clientName = selectedClientName,
                                contractorId = selectedContractorId,
                                contractorName = selectedContractorName,
                                description = description,
                                dealValue = dealValue,
                                commissionType = commissionType,
                                commissionValue = commissionValue,
                                notes = notes
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Deal", modifier = Modifier.padding(vertical = 8.dp))
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
