package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.components.ClientCard
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

@Composable
fun ClientsScreen(viewModel: CrmViewModel, navController: NavController) {
    val clients by viewModel.clients.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Active") }
    
    val filteredClients = clients.filter { client ->
        val matchesSearch = client.name.contains(searchQuery, ignoreCase = true) || client.company.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "All" -> !client.isArchived
            "Active" -> !client.isArchived && client.status == "Active"
            "Archived" -> client.isArchived
            "Favorites" -> client.isFavorite && !client.isArchived
            else -> !client.isArchived
        }
        matchesSearch && matchesFilter
    }.sortedByDescending { it.updatedAt }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Clients",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DashboardStatCard("Total", clients.size.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Active", clients.count { it.status == "Active" && !it.isArchived }.toString(), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DashboardStatCard("Favorites", clients.count { it.isFavorite && !it.isArchived }.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Archived", clients.count { it.isArchived }.toString(), Modifier.weight(1f))
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search clients...") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Active", "Favorites", "Archived")) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }
        
        items(filteredClients, key = { it.id }) { client ->
            Box(modifier = Modifier.clickable {
                navController.navigate(Screen.ClientDetails.createRoute(client.id))
            }) {
                ClientCard(client)
            }
        }
    }
}

@Composable
fun DashboardStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
