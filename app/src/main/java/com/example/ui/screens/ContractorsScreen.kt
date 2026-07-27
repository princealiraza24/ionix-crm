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
import com.example.ui.components.ContractorCard
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

@Composable
fun ContractorsScreen(viewModel: CrmViewModel, navController: NavController) {
    val contractors by viewModel.contractors.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filtered = contractors.filter { c ->
        val matchesSearch = c.name.contains(searchQuery, ignoreCase = true) || c.skills.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "All" -> !c.isArchived
            "Available" -> !c.isArchived && c.availability == "Available"
            "Favorites" -> c.isFavorite && !c.isArchived
            "Archived" -> c.isArchived
            else -> !c.isArchived
        }
        matchesSearch && matchesFilter
    }.sortedByDescending { it.updatedAt }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Contractors", style = MaterialTheme.typography.headlineLarge)
                FilledTonalButton(onClick = { navController.navigate(Screen.AddContractor.route) }) {
                    Text("+ Add")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DashboardStatCard("Total", contractors.count { !it.isArchived }.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Available", contractors.count { it.availability == "Available" && !it.isArchived }.toString(), Modifier.weight(1f))
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search contractors or skills...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Available", "Favorites", "Archived")) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { contractor ->
            ContractorCard(contractor) {
                navController.navigate(Screen.ContractorDetails.createRoute(contractor.id))
            }
        }
    }
}
