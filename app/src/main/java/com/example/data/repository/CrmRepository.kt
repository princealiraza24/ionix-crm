package com.example.data.repository

import com.example.data.dao.CrmDao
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
import kotlinx.coroutines.flow.Flow

import javax.inject.Inject

class CrmRepository @Inject constructor(private val crmDao: CrmDao) {
    val allClients: Flow<List<ClientEntity>> = crmDao.getAllClients()
    val allTasks: Flow<List<TaskEntity>> = crmDao.getAllTasks()
    val allMeetings: Flow<List<MeetingEntity>> = crmDao.getAllMeetings()
    val allInvoices: Flow<List<InvoiceEntity>> = crmDao.getAllInvoices()
    
    val allCompanies: Flow<List<CompanyEntity>> = crmDao.getAllCompanies()
    val allLeads: Flow<List<LeadEntity>> = crmDao.getAllLeads()
    val allPayments: Flow<List<PaymentEntity>> = crmDao.getAllPayments()
    val allActivityLogs: Flow<List<ActivityLogEntity>> = crmDao.getAllActivityLogs()
    val allNotes: Flow<List<NoteEntity>> = crmDao.getAllNotes()
    val allContractors: Flow<List<ContractorEntity>> = crmDao.getAllContractors()
    val allDeals: Flow<List<DealEntity>> = crmDao.getAllDeals()

    suspend fun insertClient(client: ClientEntity): Long = crmDao.insertClient(client)
    suspend fun updateClient(client: ClientEntity) = crmDao.updateClient(client)
    suspend fun deleteClient(client: ClientEntity) = crmDao.deleteClient(client)

    suspend fun insertTask(task: TaskEntity): Long = crmDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = crmDao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = crmDao.deleteTask(task)

    suspend fun insertMeeting(meeting: MeetingEntity): Long = crmDao.insertMeeting(meeting)
    suspend fun updateMeeting(meeting: MeetingEntity) = crmDao.updateMeeting(meeting)
    suspend fun deleteMeeting(meeting: MeetingEntity) = crmDao.deleteMeeting(meeting)

    suspend fun insertInvoice(invoice: InvoiceEntity) = crmDao.insertInvoice(invoice)
    suspend fun updateInvoice(invoice: InvoiceEntity) = crmDao.updateInvoice(invoice)
    suspend fun deleteInvoice(invoice: InvoiceEntity) = crmDao.deleteInvoice(invoice)

    suspend fun insertCompany(company: CompanyEntity) = crmDao.insertCompany(company)
    suspend fun updateCompany(company: CompanyEntity) = crmDao.updateCompany(company)
    suspend fun deleteCompany(company: CompanyEntity) = crmDao.deleteCompany(company)

    suspend fun insertLead(lead: LeadEntity) = crmDao.insertLead(lead)
    suspend fun updateLead(lead: LeadEntity) = crmDao.updateLead(lead)
    suspend fun deleteLead(lead: LeadEntity) = crmDao.deleteLead(lead)

    suspend fun insertPayment(payment: PaymentEntity) = crmDao.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = crmDao.updatePayment(payment)
    suspend fun deletePayment(payment: PaymentEntity) = crmDao.deletePayment(payment)

    suspend fun insertActivityLog(log: ActivityLogEntity) = crmDao.insertActivityLog(log)

    suspend fun insertNote(note: NoteEntity) = crmDao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = crmDao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = crmDao.deleteNote(note)

    suspend fun getContractorById(id: Int) = crmDao.getContractorById(id)
    suspend fun insertContractor(contractor: ContractorEntity): Long = crmDao.insertContractor(contractor)
    suspend fun updateContractor(contractor: ContractorEntity) = crmDao.updateContractor(contractor)
    suspend fun deleteContractor(contractor: ContractorEntity) = crmDao.deleteContractor(contractor)

    suspend fun getDealById(id: Int) = crmDao.getDealById(id)
    suspend fun insertDeal(deal: DealEntity): Long = crmDao.insertDeal(deal)
    suspend fun updateDeal(deal: DealEntity) = crmDao.updateDeal(deal)
    suspend fun deleteDeal(deal: DealEntity) = crmDao.deleteDeal(deal)
}

