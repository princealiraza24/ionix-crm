package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadDetailsScreen(viewModel: CrmViewModel, navController: NavController, leadId: Int?) {
    val leads by viewModel.leads.collectAsState()
    val lead = leads.find { it.id == leadId }
    val allNotes by viewModel.notes.collectAsState()
    val leadNotes = allNotes.filter { it.relatedType == "LEAD" && it.relatedId == leadId }.sortedByDescending { it.createdAt }

    if (lead == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Lead not found")
        }
        return
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var newNoteContent by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lead.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavoriteLead(lead) }) {
                        Icon(
                            if (lead.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, 
                            contentDescription = "Favorite",
                            tint = if (lead.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { navController.navigate(Screen.EditLead.createRoute(lead.id)) }) {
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
            DetailItem(label = "Company", value = lead.companyName)
            DetailItem(label = "Contact Person", value = lead.contactPerson)
            DetailItem(label = "Email", value = lead.email)
            DetailItem(label = "Phone", value = lead.phone)
            DetailItem(label = "WhatsApp", value = lead.whatsapp)
            DetailItem(label = "Website", value = lead.website)
            DetailItem(label = "Address", value = lead.address)
            DetailItem(label = "Industry", value = lead.industry)
            DetailItem(label = "Source", value = lead.source)
            if (lead.budget > 0) {
                DetailItem(label = "Budget", value = "$${String.format("%.2f", lead.budget)}")
            }
            DetailItem(label = "Status", value = lead.status)
            DetailItem(label = "Priority", value = lead.priority)
            DetailItem(label = "Notes", value = lead.notes)

            Spacer(modifier = Modifier.height(16.dp))

            if (!lead.isConverted) {
                Button(
                    onClick = {
                        viewModel.convertLeadToClient(lead)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Convert to Client")
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text("Converted to Client", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(16.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    if (lead.isArchived) {
                        viewModel.unarchiveLead(lead)
                    } else {
                        viewModel.archiveLead(lead)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lead.isArchived) "Unarchive Lead" else "Archive Lead")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            Text("Notes", style = MaterialTheme.typography.titleLarge)
            
            OutlinedTextField(
                value = newNoteContent,
                onValueChange = { newNoteContent = it },
                label = { Text("Add Note") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp)
            )
            
            Button(
                onClick = {
                    if (newNoteContent.isNotBlank()) {
                        viewModel.addNote(
                            relatedId = lead.id,
                            relatedType = "LEAD",
                            content = newNoteContent
                        )
                        newNoteContent = ""
                    }
                },
                modifier = Modifier.align(androidx.compose.ui.Alignment.End)
            ) {
                Text("Save Note")
            }
            
            leadNotes.forEach { note ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(note.content, style = MaterialTheme.typography.bodyMedium)
                        val formattedDate = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(note.createdAt))
                        Text(formattedDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Lead") },
                text = { Text("Are you sure you want to delete ${lead.name}? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteLead(lead)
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
    }
}
