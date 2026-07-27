package com.example.ui.screens

import com.example.ui.components.DetailRow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.CrmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingDetailsScreen(viewModel: CrmViewModel, navController: NavController, meetingId: Int?) {
    val meetings by viewModel.meetings.collectAsState()
    val meeting = meetings.find { it.id == meetingId }

    if (meeting == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Meeting not found")
        }
        return
    }

    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meeting Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.EditMeeting.createRoute(meeting.id)) }) {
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
            Text(meeting.title, style = MaterialTheme.typography.headlineMedium)
            

            HorizontalDivider()

            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

            DetailRow(label = "Client", value = meeting.clientName)
            
            if (meeting.date != null) {
                DetailRow(label = "Date", value = dateFormat.format(Date(meeting.date)))
            }
            if (meeting.time != null) {
                DetailRow(label = "Time", value = timeFormat.format(Date(meeting.time)))
            }
            
            DetailRow(label = "Location", value = meeting.location)
            DetailRow(label = "Agenda", value = meeting.agenda)
            DetailRow(label = "Notes", value = meeting.notes)
            
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.updateMeeting(meeting.copy(isCompleted = !meeting.isCompleted))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (meeting.isCompleted) "Mark as Upcoming" else "Mark as Completed")
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Meeting") },
                text = { Text("Are you sure you want to delete this meeting? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteMeeting(meeting)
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
