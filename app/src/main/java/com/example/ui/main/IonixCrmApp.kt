package com.example.ui.main

import android.os.Build
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Screen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.viewmodel.CrmViewModel

@Composable
fun IonixCrmApp(viewModel: CrmViewModel = hiltViewModel()) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val navController = rememberNavController()
    val screens = listOf(Screen.Dashboard, Screen.Clients, Screen.Tasks, Screen.Reports, Screen.Settings)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 8.dp
            ) {
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentDestination?.route != Screen.Settings.route) {
                FloatingActionButton(
                    onClick = { 
                        when (currentDestination?.route) {
                            Screen.Reports.route -> navController.navigate(Screen.AddInvoice.route)
                            Screen.Dashboard.route -> navController.navigate(Screen.AddLead.route)
                            Screen.Tasks.route -> navController.navigate(Screen.AddTask.route)
                            Screen.Clients.route -> navController.navigate(Screen.AddClient.route)
                            Screen.Deals.route -> navController.navigate(Screen.AddDeal.route)
                            Screen.Contractors.route -> navController.navigate(Screen.AddContractor.route)
                            else -> navController.navigate(Screen.AddLead.route)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape
                ) {
                    Icon(Icons.Filled.Add, "Add New")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding).background(MaterialTheme.colorScheme.background)
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel, navController) }
            composable(Screen.GlobalSearch.route) { com.example.ui.screens.GlobalSearchScreen(viewModel, navController) }
            composable(Screen.Clients.route) { ClientsScreen(viewModel, navController) }
            composable(Screen.Tasks.route) { TasksScreen(viewModel, navController) }
            composable(Screen.Reports.route) { ReportsScreen(viewModel, navController) }
            composable(Screen.Settings.route) { SettingsScreen(viewModel) }
            
            composable(Screen.Leads.route) { com.example.ui.screens.LeadsScreen(viewModel, navController) }
            
            composable(Screen.AddLead.route) { com.example.ui.screens.AddLeadScreen(viewModel, navController) }
            
            composable(Screen.EditLead.route) { backStackEntry ->
                val leadId = backStackEntry.arguments?.getString("leadId")?.toIntOrNull()
                com.example.ui.screens.EditLeadScreen(viewModel, navController, leadId)
            }
            
            composable(Screen.LeadDetails.route) { backStackEntry ->
                val leadId = backStackEntry.arguments?.getString("leadId")?.toIntOrNull()
                com.example.ui.screens.LeadDetailsScreen(viewModel, navController, leadId)
            }
            
            composable(Screen.AddClient.route) { 
                com.example.ui.screens.AddClientScreen(viewModel, navController) 
            }
            
            composable(Screen.EditClient.route) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId")?.toIntOrNull()
                com.example.ui.screens.EditClientScreen(viewModel, navController, clientId)
            }
            
            composable(Screen.ClientDetails.route) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId")?.toIntOrNull()
                com.example.ui.screens.ClientDetailsScreen(viewModel, navController, clientId)
            }
            
            composable(Screen.AddTask.route) { 
                com.example.ui.screens.AddTaskScreen(viewModel, navController) 
            }
            
            composable(Screen.EditTask.route) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId")?.toIntOrNull()
                com.example.ui.screens.EditTaskScreen(viewModel, navController, taskId)
            }
            
            composable(Screen.TaskDetails.route) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId")?.toIntOrNull()
                com.example.ui.screens.TaskDetailsScreen(viewModel, navController, taskId)
            }
            
            composable(Screen.AddMeeting.route) {
                com.example.ui.screens.AddMeetingScreen(viewModel, navController)
            }
            
            composable(Screen.EditMeeting.route) { backStackEntry ->
                val meetingId = backStackEntry.arguments?.getString("meetingId")?.toIntOrNull()
                com.example.ui.screens.EditMeetingScreen(viewModel, navController, meetingId)
            }
            
            composable(Screen.MeetingDetails.route) { backStackEntry ->
                val meetingId = backStackEntry.arguments?.getString("meetingId")?.toIntOrNull()
                com.example.ui.screens.MeetingDetailsScreen(viewModel, navController, meetingId)
            }
            
            composable(Screen.AddInvoice.route) {
                com.example.ui.screens.AddInvoiceScreen(viewModel, navController)
            }
            
            composable(Screen.EditInvoice.route) { backStackEntry ->
                val invoiceId = backStackEntry.arguments?.getString("invoiceId")?.toIntOrNull()
                com.example.ui.screens.EditInvoiceScreen(viewModel, navController, invoiceId)
            }
            
            composable(Screen.InvoiceDetails.route) { backStackEntry ->
                val invoiceId = backStackEntry.arguments?.getString("invoiceId")?.toIntOrNull()
                com.example.ui.screens.InvoiceDetailsScreen(viewModel, navController, invoiceId)
            }

            composable(Screen.Contractors.route) { com.example.ui.screens.ContractorsScreen(viewModel, navController) }

            composable(Screen.AddContractor.route) {
                com.example.ui.screens.AddContractorScreen(viewModel, navController)
            }

            composable(Screen.EditContractor.route) { backStackEntry ->
                val contractorId = backStackEntry.arguments?.getString("contractorId")?.toIntOrNull()
                com.example.ui.screens.EditContractorScreen(viewModel, navController, contractorId)
            }

            composable(Screen.ContractorDetails.route) { backStackEntry ->
                val contractorId = backStackEntry.arguments?.getString("contractorId")?.toIntOrNull()
                com.example.ui.screens.ContractorDetailsScreen(viewModel, navController, contractorId)
            }

            composable(Screen.Deals.route) { com.example.ui.screens.DealsScreen(viewModel, navController) }

            composable(Screen.AddDeal.route) {
                com.example.ui.screens.AddDealScreen(viewModel, navController)
            }

            composable(Screen.EditDeal.route) { backStackEntry ->
                val dealId = backStackEntry.arguments?.getString("dealId")?.toIntOrNull()
                com.example.ui.screens.EditDealScreen(viewModel, navController, dealId)
            }

            composable(Screen.DealDetails.route) { backStackEntry ->
                val dealId = backStackEntry.arguments?.getString("dealId")?.toIntOrNull()
                com.example.ui.screens.DealDetailsScreen(viewModel, navController, dealId)
            }
        }
    }
}
