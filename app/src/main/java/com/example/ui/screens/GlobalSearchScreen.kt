package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.entity.*
import com.example.ui.components.ClientCard
import com.example.ui.components.TaskItem
import com.example.ui.components.MeetingItem
import com.example.ui.components.InvoiceItem
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(viewModel: CrmViewModel, navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Relevance") }
    var showSortMenu by remember { mutableStateOf(false) }

    val clients by viewModel.clients.collectAsState()
    val companies by viewModel.companies.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val meetings by viewModel.meetings.collectAsState()
    val notes by viewModel.notes.collectAsState()

    val searchResults = remember(searchQuery, selectedFilter, selectedSort, clients, companies, leads, invoices, tasks, meetings, notes) {
        if (searchQuery.isBlank()) return@remember emptyList<SearchResult>()
        
        val q = searchQuery.lowercase()
        val results = mutableListOf<SearchResult>()

        if (selectedFilter == "All" || selectedFilter == "Clients") {
            clients.filter { it.name.lowercase().contains(q) || it.company.lowercase().contains(q) || it.email.lowercase().contains(q) }
                .forEach { results.add(SearchResult.ClientResult(it)) }
        }
        
        if (selectedFilter == "All" || selectedFilter == "Companies") {
            companies.filter { it.name.lowercase().contains(q) || it.industry.lowercase().contains(q) }
                .forEach { results.add(SearchResult.CompanyResult(it)) }
        }
        
        if (selectedFilter == "All" || selectedFilter == "Leads") {
            leads.filter { it.name.lowercase().contains(q) || it.companyName.lowercase().contains(q) || it.email.lowercase().contains(q) }
                .forEach { results.add(SearchResult.LeadResult(it)) }
        }
        
        if (selectedFilter == "All" || selectedFilter == "Invoices") {
            invoices.filter { it.invoiceNumber.lowercase().contains(q) || it.clientName.lowercase().contains(q) }
                .forEach { results.add(SearchResult.InvoiceResult(it)) }
        }
        
        if (selectedFilter == "All" || selectedFilter == "Tasks") {
            tasks.filter { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) }
                .forEach { results.add(SearchResult.TaskResult(it)) }
        }
        
        if (selectedFilter == "All" || selectedFilter == "Meetings") {
            meetings.filter { it.title.lowercase().contains(q) || it.agenda.lowercase().contains(q) || it.location.lowercase().contains(q) }
                .forEach { results.add(SearchResult.MeetingResult(it)) }
        }
        
        if (selectedFilter == "All" || selectedFilter == "Notes") {
            notes.filter { it.content.lowercase().contains(q) }
                .forEach { results.add(SearchResult.NoteResult(it)) }
        }

        when (selectedSort) {
            "Date (Newest)" -> results.sortedByDescending { it.timestamp }
            "Date (Oldest)" -> results.sortedBy { it.timestamp }
            "Name A-Z" -> results.sortedBy { it.title.lowercase() }
            "Name Z-A" -> results.sortedByDescending { it.title.lowercase() }
            else -> results // Relevance (default order based on query matching could be implemented, keeping simple for now)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search...") },
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent
                        ),
                        shape = RoundedCornerShape(24.dp),
                        trailingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All", "Clients", "Companies", "Leads", "Invoices", "Tasks", "Meetings", "Notes")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${searchResults.size} results", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                Box {
                    TextButton(onClick = { showSortMenu = true }) {
                        Text("Sort: $selectedSort")
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        listOf("Relevance", "Date (Newest)", "Date (Oldest)", "Name A-Z", "Name Z-A").forEach { sort ->
                            DropdownMenuItem(text = { Text(sort) }, onClick = { selectedSort = sort; showSortMenu = false })
                        }
                    }
                }
            }

            if (searchQuery.isBlank()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Type to start searching", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (searchResults.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No results found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchResults) { result ->
                        SearchResultItem(result, navController, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(result: SearchResult, navController: NavController, viewModel: CrmViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            when (result) {
                is SearchResult.ClientResult -> navController.navigate(Screen.ClientDetails.createRoute(result.client.id))
                is SearchResult.LeadResult -> navController.navigate(Screen.LeadDetails.createRoute(result.lead.id))
                is SearchResult.TaskResult -> navController.navigate(Screen.TaskDetails.createRoute(result.task.id))
                is SearchResult.MeetingResult -> navController.navigate(Screen.MeetingDetails.createRoute(result.meeting.id))
                is SearchResult.InvoiceResult -> navController.navigate(Screen.InvoiceDetails.createRoute(result.invoice.id))
                is SearchResult.NoteResult -> {
                    when (result.note.relatedType) {
                        "CLIENT" -> navController.navigate(Screen.ClientDetails.createRoute(result.note.relatedId))
                        "LEAD" -> navController.navigate(Screen.LeadDetails.createRoute(result.note.relatedId))
                        "TASK" -> navController.navigate(Screen.TaskDetails.createRoute(result.note.relatedId))
                    }
                }
                is SearchResult.CompanyResult -> { /* No company screen */ }
            }
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = CardDefaults.outlinedCardBorder().copy(width = 1.dp, brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(result.type, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                Text(dateFormat.format(Date(result.timestamp)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(result.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (result.subtitle.isNotBlank()) {
                Text(result.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

sealed class SearchResult {
    abstract val title: String
    abstract val subtitle: String
    abstract val type: String
    abstract val timestamp: Long

    data class ClientResult(val client: ClientEntity) : SearchResult() {
        override val title = client.name
        override val subtitle = client.company
        override val type = "Client"
        override val timestamp = client.createdAt
    }
    
    data class CompanyResult(val company: CompanyEntity) : SearchResult() {
        override val title = company.name
        override val subtitle = company.industry
        override val type = "Company"
        override val timestamp = 0L // No timestamp in entity
    }
    
    data class LeadResult(val lead: LeadEntity) : SearchResult() {
        override val title = lead.name
        override val subtitle = lead.companyName
        override val type = "Lead"
        override val timestamp = lead.createdAt
    }
    
    data class InvoiceResult(val invoice: InvoiceEntity) : SearchResult() {
        override val title = invoice.invoiceNumber
        override val subtitle = "Client: ${invoice.clientName} - Total: $${invoice.grandTotal}"
        override val type = "Invoice"
        override val timestamp = invoice.createdAt
    }
    
    data class TaskResult(val task: TaskEntity) : SearchResult() {
        override val title = task.title
        override val subtitle = task.description
        override val type = "Task"
        override val timestamp = task.dueDate ?: task.createdAt
    }
    
    data class MeetingResult(val meeting: MeetingEntity) : SearchResult() {
        override val title = meeting.title
        override val subtitle = meeting.location
        override val type = "Meeting"
        override val timestamp = meeting.date ?: meeting.createdAt
    }
    
    data class NoteResult(val note: NoteEntity) : SearchResult() {
        override val title = "Note"
        override val subtitle = note.content
        override val type = "Note (${note.relatedType})"
        override val timestamp = note.createdAt
    }
}
