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
import com.example.data.entity.LeadEntity
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditLeadScreen(viewModel: CrmViewModel, navController: NavController, leadId: Int?) {
    val leads by viewModel.leads.collectAsState()
    val lead = leads.find { it.id == leadId }

    if (lead == null) {
        Text("Lead not found")
        return
    }

    var name by remember { mutableStateOf(lead.name) }
    var company by remember { mutableStateOf(lead.companyName) }
    var contactPerson by remember { mutableStateOf(lead.contactPerson) }
    var email by remember { mutableStateOf(lead.email) }
    var phone by remember { mutableStateOf(lead.phone) }
    var whatsapp by remember { mutableStateOf(lead.whatsapp) }
    var website by remember { mutableStateOf(lead.website) }
    var address by remember { mutableStateOf(lead.address) }
    var industry by remember { mutableStateOf(lead.industry) }
    var priority by remember { mutableStateOf(lead.priority) }
    var status by remember { mutableStateOf(lead.status) }
    var source by remember { mutableStateOf(lead.source) }
    var budget by remember { mutableStateOf(if (lead.budget > 0) lead.budget.toString() else "") }
    var notes by remember { mutableStateOf(lead.notes) }

    var nameError by remember { mutableStateOf(false) }
    var companyError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var budgetError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Lead") },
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
                label = { Text("Lead Title/Name *") },
                isError = nameError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = company,
                onValueChange = { company = it; companyError = false },
                label = { Text("Company *") },
                isError = companyError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = contactPerson,
                onValueChange = { contactPerson = it },
                label = { Text("Contact Person") },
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
                value = source,
                onValueChange = { source = it },
                label = { Text("Lead Source") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = budget,
                onValueChange = { budget = it; budgetError = false },
                label = { Text("Budget") },
                isError = budgetError,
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
            
            Text("Status", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("New", "Qualified", "Proposal Sent", "Negotiation").forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { status = s },
                        label = { Text(s) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Won", "Lost").forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { status = s },
                        label = { Text(s) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    var isValid = true
                    if (name.isBlank()) {
                        nameError = true
                        isValid = false
                    }
                    if (company.isBlank()) {
                        companyError = true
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
                    
                    val parsedBudget = budget.toDoubleOrNull() ?: 0.0
                    if (budget.isNotBlank() && parsedBudget < 0) {
                        budgetError = true
                        isValid = false
                    } else { budgetError = false }

                    if (isValid) {
                        viewModel.updateLead(
                            lead.copy(
                                name = name,
                                companyName = company,
                                contactPerson = contactPerson,
                                email = email,
                                phone = phone,
                                whatsapp = whatsapp,
                                website = website,
                                address = address,
                                industry = industry,
                                source = source,
                                budget = parsedBudget,
                                priority = priority,
                                status = status,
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
