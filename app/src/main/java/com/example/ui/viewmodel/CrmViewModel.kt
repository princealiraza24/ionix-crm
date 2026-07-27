package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.ActivityLogEntity
import com.example.data.entity.ClientEntity
import com.example.data.entity.CompanyEntity
import com.example.data.entity.ContractorEntity
import com.example.data.entity.DealEntity
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.LeadEntity
import com.example.data.entity.MeetingEntity
import com.example.data.entity.NoteEntity
import com.example.data.entity.PaymentEntity
import com.example.data.entity.TaskEntity
import com.example.data.repository.CrmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import java.util.Calendar
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CrmViewModel @Inject constructor(
    private val repository: CrmRepository,
    @ApplicationContext private val context: Context,
    private val settingsManager: SettingsManager
) : ViewModel() {

    val themeMode = settingsManager.themeMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)
    val notificationsEnabled = settingsManager.notificationsEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val backupFolderUri = settingsManager.backupFolderUri.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val autoBackupEnabled = settingsManager.autoBackupEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val lastBackupTime = settingsManager.lastBackupTime.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsManager.setThemeMode(mode) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { settingsManager.setNotificationsEnabled(enabled) }
    fun setAutoBackupEnabled(enabled: Boolean) = viewModelScope.launch { settingsManager.setAutoBackupEnabled(enabled) }
    fun setBackupFolderUri(uri: String?) = viewModelScope.launch { settingsManager.setBackupFolderUri(uri) }

    /** Kicks off an immediate one-off backup (in addition to the daily automatic one). */
    fun backupNow() {
        val request = androidx.work.OneTimeWorkRequestBuilder<com.example.worker.AutoBackupWorker>().build()
        androidx.work.WorkManager.getInstance(context).enqueueUniqueWork(
            com.example.worker.AutoBackupWorker.MANUAL_WORK_NAME,
            androidx.work.ExistingWorkPolicy.REPLACE,
            request
        )
    }

    val clients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meetings: StateFlow<List<MeetingEntity>> = repository.allMeetings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val invoices: StateFlow<List<InvoiceEntity>> = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val companies: StateFlow<List<CompanyEntity>> = repository.allCompanies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val leads: StateFlow<List<LeadEntity>> = repository.allLeads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val payments: StateFlow<List<PaymentEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val activityLogs: StateFlow<List<ActivityLogEntity>> = repository.allActivityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val notes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contractors: StateFlow<List<ContractorEntity>> = repository.allContractors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deals: StateFlow<List<DealEntity>> = repository.allDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Total commission earned across all non-cancelled deals. Handy for a dashboard tile. */
    val totalCommissionEarned: StateFlow<Double> = repository.allDeals
        .map { list -> list.filter { it.status != "Cancelled" }.sumOf { it.commissionAmount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.insertClient(client)
        }
    }

    fun updateClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.updateClient(client.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.deleteClient(client)
        }
    }

    fun toggleFavoriteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.updateClient(client.copy(isFavorite = !client.isFavorite, updatedAt = System.currentTimeMillis()))
        }
    }

    fun archiveClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.updateClient(client.copy(isArchived = true, updatedAt = System.currentTimeMillis()))
        }
    }

    fun unarchiveClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.updateClient(client.copy(isArchived = false, updatedAt = System.currentTimeMillis()))
        }
    }

    fun addTask(task: TaskEntity) {
        viewModelScope.launch {
            val taskId = repository.insertTask(task)
            scheduleTaskReminder(task.copy(id = taskId.toInt()))
        }
    }
    
    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
            scheduleTaskReminder(task)
        }
    }

    private fun scheduleTaskReminder(task: TaskEntity) {
        if (notificationsEnabled.value) {
            NotificationHelper.scheduleTaskReminder(context, task)
        }
    }
    
    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
    
    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun addMeeting(meeting: MeetingEntity) {
        viewModelScope.launch {
            val id = repository.insertMeeting(meeting)
            scheduleMeetingReminder(meeting.copy(id = id.toInt()))
        }
    }

    fun updateMeeting(meeting: MeetingEntity) {
        viewModelScope.launch {
            repository.updateMeeting(meeting)
            scheduleMeetingReminder(meeting)
        }
    }

    fun deleteMeeting(meeting: MeetingEntity) {
        viewModelScope.launch {
            repository.deleteMeeting(meeting)
        }
    }

    private fun scheduleMeetingReminder(meeting: MeetingEntity) {
        if (notificationsEnabled.value) {
            NotificationHelper.scheduleMeetingReminder(context, meeting)
        }
    }

    fun addInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            val id = repository.insertInvoice(invoice)
            if (notificationsEnabled.value) {
                NotificationHelper.scheduleInvoiceReminder(context, invoice.copy(id = id.toInt()))
            }
        }
    }

    fun updateInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            repository.updateInvoice(invoice)
            if (notificationsEnabled.value) {
                NotificationHelper.scheduleInvoiceReminder(context, invoice)
            }
        }
    }

    fun deleteInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            repository.deleteInvoice(invoice)
        }
    }

    // New Entity CRUD operations
    fun addCompany(name: String, industry: String = "", website: String = "") {
        viewModelScope.launch {
            repository.insertCompany(CompanyEntity(name = name, industry = industry, website = website))
        }
    }

    fun addLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.insertLead(lead)
            addActivityLog("Lead Created", "Created lead: ${lead.name}")
        }
    }

    fun updateLead(lead: LeadEntity) {
        viewModelScope.launch {
            val existing = leads.value.find { it.id == lead.id }
            repository.updateLead(lead.copy(updatedAt = System.currentTimeMillis()))
            if (existing?.status != lead.status) {
                addActivityLog("Lead Status Changed", "Status of ${lead.name} changed to ${lead.status}")
            } else {
                addActivityLog("Lead Edited", "Edited lead: ${lead.name}")
            }
        }
    }

    fun deleteLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.deleteLead(lead)
            addActivityLog("Lead Deleted", "Deleted lead: ${lead.name}")
        }
    }

    fun archiveLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.updateLead(lead.copy(isArchived = true, updatedAt = System.currentTimeMillis()))
            addActivityLog("Lead Archived", "Archived lead: ${lead.name}")
        }
    }

    fun unarchiveLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.updateLead(lead.copy(isArchived = false, updatedAt = System.currentTimeMillis()))
            addActivityLog("Lead Restored", "Restored lead: ${lead.name}")
        }
    }

    fun toggleFavoriteLead(lead: LeadEntity) {
        viewModelScope.launch {
            repository.updateLead(lead.copy(isFavorite = !lead.isFavorite, updatedAt = System.currentTimeMillis()))
        }
    }
    
    fun convertLeadToClient(lead: LeadEntity) {
        viewModelScope.launch {
            repository.updateLead(lead.copy(isConverted = true, status = "Won", updatedAt = System.currentTimeMillis()))
            
            val client = ClientEntity(
                name = lead.name,
                company = lead.companyName,
                phone = lead.phone,
                whatsapp = lead.whatsapp,
                email = lead.email,
                website = lead.website,
                address = lead.address,
                industry = lead.industry,
                priority = lead.priority,
                status = "Active",
                notes = lead.notes,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val newClientId = repository.insertClient(client).toInt()
            
            // Copy all notes associated with this lead
            notes.value.filter { it.relatedType == "LEAD" && it.relatedId == lead.id }.forEach { oldNote ->
                repository.insertNote(oldNote.copy(id = 0, relatedId = newClientId, relatedType = "CLIENT", createdAt = System.currentTimeMillis()))
            }
            
            addActivityLog("Lead Converted", "Converted lead to client: ${lead.name}")
        }
    }

    fun addPayment(invoiceId: Int, amount: Double, date: Long) {
        viewModelScope.launch {
            repository.insertPayment(PaymentEntity(invoiceId = invoiceId, amount = amount, paymentDate = date))
        }
    }

    fun addActivityLog(action: String, description: String, timestamp: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.insertActivityLog(ActivityLogEntity(action = action, description = description, timestamp = timestamp))
        }
    }

    fun addNote(relatedId: Int, relatedType: String, content: String, createdAt: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.insertNote(NoteEntity(relatedId = relatedId, relatedType = relatedType, content = content, createdAt = createdAt))
        }
    }

    // --- Contractors ---

    fun addContractor(contractor: ContractorEntity) {
        viewModelScope.launch {
            repository.insertContractor(contractor)
            addActivityLog("Contractor Added", "Added contractor: ${contractor.name}")
        }
    }

    fun updateContractor(contractor: ContractorEntity) {
        viewModelScope.launch {
            repository.updateContractor(contractor.copy(updatedAt = System.currentTimeMillis()))
            addActivityLog("Contractor Edited", "Edited contractor: ${contractor.name}")
        }
    }

    fun deleteContractor(contractor: ContractorEntity) {
        viewModelScope.launch {
            repository.deleteContractor(contractor)
            addActivityLog("Contractor Deleted", "Deleted contractor: ${contractor.name}")
        }
    }

    fun archiveContractor(contractor: ContractorEntity) {
        viewModelScope.launch {
            repository.updateContractor(contractor.copy(isArchived = true, updatedAt = System.currentTimeMillis()))
        }
    }

    fun unarchiveContractor(contractor: ContractorEntity) {
        viewModelScope.launch {
            repository.updateContractor(contractor.copy(isArchived = false, updatedAt = System.currentTimeMillis()))
        }
    }

    fun toggleFavoriteContractor(contractor: ContractorEntity) {
        viewModelScope.launch {
            repository.updateContractor(contractor.copy(isFavorite = !contractor.isFavorite, updatedAt = System.currentTimeMillis()))
        }
    }

    // --- Deals ---

    /**
     * Resolves commissionAmount and contractorPayout from dealValue + commissionType/commissionValue.
     * Call this before persisting a deal so the two derived fields never drift out of sync.
     */
    fun resolveDealFinancials(deal: DealEntity): DealEntity {
        val rawCommission = when (deal.commissionType) {
            "FIXED" -> deal.commissionValue
            else -> deal.dealValue * (deal.commissionValue / 100.0) // PERCENT
        }
        // Commission can never be negative or exceed the deal's total value.
        val commission = rawCommission.coerceIn(0.0, deal.dealValue.coerceAtLeast(0.0))
        val payout = (deal.dealValue - commission).coerceAtLeast(0.0)
        return deal.copy(commissionAmount = commission, contractorPayout = payout)
    }

    fun addDeal(deal: DealEntity) {
        viewModelScope.launch {
            val resolved = resolveDealFinancials(deal)
            repository.insertDeal(resolved)
            addActivityLog("Deal Created", "Created deal: ${resolved.title} (${resolved.clientName} \u2194 ${resolved.contractorName.ifBlank { "unassigned" }})")
        }
    }

    fun updateDeal(deal: DealEntity) {
        viewModelScope.launch {
            val resolved = resolveDealFinancials(deal.copy(updatedAt = System.currentTimeMillis()))
            repository.updateDeal(resolved)
            addActivityLog("Deal Updated", "Updated deal: ${resolved.title} \u2192 ${resolved.status}")
        }
    }

    fun deleteDeal(deal: DealEntity) {
        viewModelScope.launch {
            repository.deleteDeal(deal)
            addActivityLog("Deal Deleted", "Deleted deal: ${deal.title}")
        }
    }

    /** Generates a client-facing invoice for a deal's full dealValue and links it back to the deal. */
    fun generateInvoiceForDeal(deal: DealEntity, invoiceNumber: String) {
        viewModelScope.launch {
            val invoice = InvoiceEntity(
                invoiceNumber = invoiceNumber,
                clientName = deal.clientName,
                services = deal.title,
                quantity = 1,
                unitPrice = deal.dealValue,
                subtotal = deal.dealValue,
                grandTotal = deal.dealValue,
                status = "Pending",
                dealId = deal.id
            )
            val invoiceId = repository.insertInvoice(invoice).toInt()
            repository.updateDeal(deal.copy(invoiceId = invoiceId, updatedAt = System.currentTimeMillis()))
            addActivityLog("Invoice Generated", "Generated invoice $invoiceNumber for deal: ${deal.title}")
        }
    }
}
