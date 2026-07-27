package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.MeetingItem
import com.example.ui.components.MetricCard
import com.example.ui.components.TaskItem
import com.example.ui.viewmodel.CrmViewModel

import androidx.navigation.NavController
import com.example.ui.navigation.Screen

@Composable
fun DashboardScreen(viewModel: CrmViewModel, navController: NavController) {
    val tasks by viewModel.tasks.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val meetings by viewModel.meetings.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val payments by viewModel.payments.collectAsState()
    
    val totalRevenue = payments.sumOf { it.amount }
    
    val outstandingAmount = invoices.filter { it.status != "Paid" }.sumOf { invoice ->
        val paid = payments.filter { p -> p.invoiceId == invoice.id }.sumOf { p -> p.amount }
        invoice.grandTotal - paid
    }
    
    val overdueAmount = invoices.filter { it.status == "Overdue" }.sumOf { invoice ->
        val paid = payments.filter { p -> p.invoiceId == invoice.id }.sumOf { p -> p.amount }
        invoice.grandTotal - paid
    }
    
    val activeDeals = viewModel.clients.collectAsState().value.count { it.status != "Lost" && !it.isArchived }

    val deals by viewModel.deals.collectAsState()
    val contractors by viewModel.contractors.collectAsState()
    val totalCommission by viewModel.totalCommissionEarned.collectAsState()
    val openDealsCount = deals.count { it.status != "Completed" && it.status != "Cancelled" && it.status != "Paid Out" }

    val totalLeads = leads.size
    val newLeads = leads.count { it.status == "New" && !it.isArchived && !it.isConverted }
    val qualifiedLeads = leads.count { it.status == "Qualified" && !it.isArchived && !it.isConverted }
    val wonLeads = leads.count { it.isConverted || it.status == "Won" }
    val lostLeads = leads.count { it.status == "Lost" }
    val conversionRate = if (totalLeads > 0) (wonLeads.toDouble() / totalLeads) * 100 else 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "JD",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .clickable { navController.navigate(Screen.GlobalSearch.route) }
                            .padding(1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    "Overview",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Total Revenue",
                    value = "$${String.format("%.0f", totalRevenue)}",
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                MetricCard(
                    title = "Active Deals",
                    value = activeDeals.toString(),
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Outstanding",
                    value = "$${String.format("%.0f", outstandingAmount)}",
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                MetricCard(
                    title = "Overdue",
                    value = "$${String.format("%.0f", overdueAmount)}",
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        item {
            Text(
                "Leads Overview",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DashboardStatCard("Total", totalLeads.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("New", newLeads.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Qualified", qualifiedLeads.toString(), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DashboardStatCard("Won", wonLeads.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Lost", lostLeads.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Conversion", "${String.format("%.1f", conversionRate)}%", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.navigate(Screen.Leads.route) }, modifier = Modifier.fillMaxWidth()) {
                Text("View All Leads")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Brokerage",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Commission Earned", "$${String.format("%.2f", totalCommission)}", Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Open Deals", openDealsCount.toString(), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                DashboardStatCard("Contractors", contractors.count { !it.isArchived }.toString(), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                DashboardStatCard("Deals Total", deals.size.toString(), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { navController.navigate(Screen.Deals.route) }, modifier = Modifier.weight(1f)) {
                    Text("View Deals")
                }
                OutlinedButton(onClick = { navController.navigate(Screen.Contractors.route) }, modifier = Modifier.weight(1f)) {
                    Text("View Contractors")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Upcoming Meetings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
                TextButton(onClick = { navController.navigate(Screen.AddMeeting.route) }) {
                    Text("Add")
                }
            }
        }
        if (meetings.isEmpty()) {
            item {
                Text("No upcoming meetings.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(meetings.take(3), key = { it.id }) { meeting ->
                MeetingItem(
                    meeting = meeting,
                    onClick = { navController.navigate(Screen.MeetingDetails.createRoute(meeting.id)) }
                )
            }
        }

        item {
            Text(
                "Recent Tasks",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        items(tasks.take(3), key = { it.id }) { task ->
            TaskItem(
                task = task, 
                onToggle = { viewModel.toggleTask(it) },
                onClick = { navController.navigate(Screen.TaskDetails.createRoute(task.id)) }
            )
        }
    }
}
