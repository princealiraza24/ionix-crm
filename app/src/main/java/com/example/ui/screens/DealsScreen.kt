package com.example.ui.screens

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
import com.example.ui.components.DealCard
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel

@Composable
fun DealsScreen(viewModel: CrmViewModel, navController: NavController) {
    val deals by viewModel.deals.collectAsState()
    val totalCommission by viewModel.totalCommissionEarned.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filtered = deals.filter { d ->
        val matchesSearch = d.title.contains(searchQuery, ignoreCase = true) ||
            d.clientName.contains(searchQuery, ignoreCase = true) ||
            d.contractorName.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "All" -> true
            else -> d.status == selectedFilter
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
                Text("Deals", style = MaterialTheme.typography.headlineLarge)
                FilledTonalButton(onClick = { navController.navigate(Screen.AddDeal.route) }) {
                    Text("+ Add")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DashboardStatCard("Total Deals", deals.size.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Commission Earned", "$${String.format("%.2f", totalCommission)}", Modifier.weight(1f))
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search deals, clients, contractors...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Proposed", "Active", "Completed", "Paid Out", "Cancelled")) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { deal ->
            DealCard(deal) {
                navController.navigate(Screen.DealDetails.createRoute(deal.id))
            }
        }
    }
}
