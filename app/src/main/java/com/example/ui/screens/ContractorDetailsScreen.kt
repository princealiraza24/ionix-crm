package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
fun ContractorDetailsScreen(viewModel: CrmViewModel, navController: NavController, contractorId: Int?) {
    val contractors by viewModel.contractors.collectAsState()
    val deals by viewModel.deals.collectAsState()
    val contractor = contractors.find { it.id == contractorId }

    if (contractor == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Contractor not found")
        }
        return
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    val contractorDeals = deals.filter { it.contractorId == contractor.id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(contractor.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavoriteContractor(contractor) }) {
                        Icon(
                            if (contractor.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (contractor.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { navController.navigate(Screen.EditContractor.createRoute(contractor.id)) }) {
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
            StatusChip(contractor.availability)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DetailRow("Skills", contractor.skills.ifBlank { "—" })
                    DetailRow("Rate", contractor.rateInfo.ifBlank { "—" })
                    DetailRow("Email", contractor.email.ifBlank { "—" })
                    DetailRow("Phone", contractor.phone.ifBlank { "—" })
                    DetailRow("WhatsApp", contractor.whatsapp.ifBlank { "—" })
                    if (contractor.rating > 0f) {
                        DetailRow("Rating", "\u2605 ${contractor.rating}")
                    }
                }
            }

            if (contractor.notes.isNotBlank()) {
                Text("Notes", style = MaterialTheme.typography.titleMedium)
                Text(contractor.notes, style = MaterialTheme.typography.bodyMedium)
            }

            Text("Deals (${contractorDeals.size})", style = MaterialTheme.typography.titleMedium)
            if (contractorDeals.isEmpty()) {
                Text("No deals placed with this contractor yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                contractorDeals.forEach { deal ->
                    com.example.ui.components.DealCard(deal) {
                        navController.navigate(Screen.DealDetails.createRoute(deal.id))
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Contractor") },
            text = { Text("Are you sure you want to delete ${contractor.name}? This won't delete their past deal history.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteContractor(contractor)
                    showDeleteDialog = false
                    navController.popBackStack()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
