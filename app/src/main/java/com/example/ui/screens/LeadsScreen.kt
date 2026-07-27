package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.entity.LeadEntity
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadsScreen(viewModel: CrmViewModel, navController: NavController) {
    val leads by viewModel.leads.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Updated (Desc)") }
    var showSortMenu by remember { mutableStateOf(false) }
    
    val filteredLeads = leads.filter { lead ->
        val matchesSearch = lead.name.contains(searchQuery, ignoreCase = true) || 
                            lead.companyName.contains(searchQuery, ignoreCase = true) ||
                            lead.email.contains(searchQuery, ignoreCase = true) ||
                            lead.phone.contains(searchQuery, ignoreCase = true) ||
                            lead.contactPerson.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "All" -> !lead.isArchived && !lead.isConverted
            "New" -> !lead.isArchived && !lead.isConverted && lead.status == "New"
            "Qualified" -> !lead.isArchived && !lead.isConverted && lead.status == "Qualified"
            "Favorites" -> lead.isFavorite && !lead.isArchived && !lead.isConverted
            "Archived" -> lead.isArchived
            "Converted" -> lead.isConverted
            else -> !lead.isArchived && !lead.isConverted
        }
        matchesSearch && matchesFilter
    }.let { list ->
        when (selectedSort) {
            "Name" -> list.sortedBy { it.name }
            "Created Date" -> list.sortedByDescending { it.createdAt }
            "Updated (Desc)" -> list.sortedByDescending { it.updatedAt }
            "Expected Closing" -> list.sortedBy { it.expectedClosingDate ?: Long.MAX_VALUE }
            "Budget (High to Low)" -> list.sortedByDescending { it.budget }
            "Priority" -> list.sortedBy { 
                when (it.priority) { "High" -> 1; "Medium" -> 2; "Low" -> 3; else -> 4 }
            }
            else -> list.sortedByDescending { it.updatedAt }
        }
    }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Leads", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("Manage your sales pipeline", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Sort")
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        listOf("Name", "Created Date", "Updated (Desc)", "Expected Closing", "Budget (High to Low)", "Priority").forEach { sortOption ->
                            DropdownMenuItem(
                                text = { Text(sortOption) },
                                onClick = {
                                    selectedSort = sortOption
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search leads...") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "New", "Qualified", "Favorites", "Archived", "Converted")) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }
        
        items(filteredLeads, key = { it.id }) { lead ->
            Box(modifier = Modifier.clickable {
                navController.navigate(Screen.LeadDetails.createRoute(lead.id))
            }) {
                LeadCard(lead)
            }
        }
    }
}

@Composable
fun LeadCard(lead: LeadEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = CardDefaults.outlinedCardBorder().copy(width = 1.dp, brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(lead.name, style = MaterialTheme.typography.titleMedium)
                    Text(lead.companyName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                com.example.ui.components.StatusChip(lead.status)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (lead.priority.isNotBlank()) {
                    Text("Priority: ${lead.priority}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
                if (lead.budget > 0) {
                    Text("Budget: $${String.format("%.0f", lead.budget)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
