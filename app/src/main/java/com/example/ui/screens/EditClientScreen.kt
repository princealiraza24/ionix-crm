package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.entity.ClientEntity
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditClientScreen(viewModel: CrmViewModel, navController: NavController, clientId: Int?) {
    val clients by viewModel.clients.collectAsState()
    val client = clients.find { it.id == clientId }

    if (client == null) {
        Text("Client not found")
        return
    }

    var name by remember { mutableStateOf(client.name) }
    var company by remember { mutableStateOf(client.company) }
    var email by remember { mutableStateOf(client.email) }
    var phone by remember { mutableStateOf(client.phone) }
    var whatsapp by remember { mutableStateOf(client.whatsapp) }
    var website by remember { mutableStateOf(client.website) }
    var address by remember { mutableStateOf(client.address) }
    var industry by remember { mutableStateOf(client.industry) }
    var priority by remember { mutableStateOf(client.priority) }
    var status by remember { mutableStateOf(client.status) }
    var tags by remember { mutableStateOf(client.tags) }
    var notes by remember { mutableStateOf(client.notes) }

    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var websiteError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Client") },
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
                value = name,
                onValueChange = { name = it; nameError = false },
                label = { Text("Client Name *") },
                isError = nameError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text("Company") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                isError = emailError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                isError = phoneError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("WhatsApp") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = website,
                onValueChange = { website = it },
                label = { Text("Website") },
                isError = websiteError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = industry,
                onValueChange = { industry = it },
                label = { Text("Industry") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("Tags (comma separated)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    var isValid = true
                    if (name.isBlank()) {
                        nameError = true
                        isValid = false
                    }
                    if (email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        emailError = true
                        isValid = false
                    } else { emailError = false }
                    if (phone.isNotBlank() && !android.util.Patterns.PHONE.matcher(phone).matches()) {
                        phoneError = true
                        isValid = false
                    } else { phoneError = false }
                    if (website.isNotBlank() && !android.util.Patterns.WEB_URL.matcher(website).matches()) {
                        websiteError = true
                        isValid = false
                    } else { websiteError = false }

                    if (isValid) {
                        viewModel.updateClient(
                            client.copy(
                                name = name,
                                company = company,
                                email = email,
                                phone = phone,
                                whatsapp = whatsapp,
                                website = website,
                                address = address,
                                industry = industry,
                                priority = priority,
                                status = status,
                                tags = tags,
                                notes = notes
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes", modifier = Modifier.padding(vertical = 8.dp))
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
