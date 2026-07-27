package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.entity.MeetingEntity
import com.example.ui.viewmodel.CrmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMeetingScreen(viewModel: CrmViewModel, navController: NavController, meetingId: Int?) {
    val meetings by viewModel.meetings.collectAsState()
    val meeting = meetings.find { it.id == meetingId }

    if (meeting == null) {
        Text("Meeting not found")
        return
    }

    var title by remember { mutableStateOf(meeting.title) }
    var clientName by remember { mutableStateOf(meeting.clientName) }
    var location by remember { mutableStateOf(meeting.location) }
    var agenda by remember { mutableStateOf(meeting.agenda) }
    
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    var date by remember { mutableStateOf(meeting.date?.let { format.format(Date(it)) } ?: "") }
    var time by remember { mutableStateOf(meeting.time?.let { timeFormat.format(Date(it)) } ?: "") }
    var notes by remember { mutableStateOf(meeting.notes) }
    
    var titleError by remember { mutableStateOf(false) }
    var clientError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Meeting") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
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
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Meeting Title *") },
                isError = titleError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it; clientError = false },
                label = { Text("Client Name *") },
                isError = clientError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = agenda,
                onValueChange = { agenda = it },
                label = { Text("Agenda") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            var showDatePicker by remember { mutableStateOf(false) }
            val datePickerState = rememberDatePickerState()
            var showTimePicker by remember { mutableStateOf(false) }
            val timePickerState = rememberTimePickerState()

            OutlinedTextField(
                value = date,
                onValueChange = {},
                label = { Text("Date") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Select Date")
                    }
                }
            )

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let {
                                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                date = format.format(Date(it))
                            }
                            showDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            OutlinedTextField(
                value = time,
                onValueChange = {},
                label = { Text("Time") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { showTimePicker = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Select Time")
                    }
                }
            )

            if (showTimePicker) {
                AlertDialog(
                    onDismissRequest = { showTimePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            time = String.format(Locale.getDefault(), "%02d:%02d", timePickerState.hour, timePickerState.minute)
                            showTimePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                    },
                    text = {
                        TimePicker(state = timePickerState)
                    }
                )
            }
            
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            Button(
                onClick = {
                    if (title.isBlank()) titleError = true
                    if (clientName.isBlank()) clientError = true
                    
                    if (title.isNotBlank() && clientName.isNotBlank()) {
                        val parsedDate = try { format.parse(date)?.time } catch (e: Exception) { null }
                        val parsedTime = try { timeFormat.parse(time)?.time } catch (e: Exception) { null }

                        viewModel.updateMeeting(
                            meeting.copy(
                                title = title,
                                clientName = clientName,
                                date = parsedDate,
                                time = parsedTime,
                                location = location,
                                agenda = agenda,
                                notes = notes
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes", modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}
