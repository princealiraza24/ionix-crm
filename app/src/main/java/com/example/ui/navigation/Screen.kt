package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Clients : Screen("clients", "Clients", Icons.Filled.People)
    object Tasks : Screen("tasks", "Tasks", Icons.Filled.CheckCircle)
    object Reports : Screen("reports", "Reports", Icons.Filled.BarChart)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
    object AddClient : Screen("add_client", "Add Client", Icons.Filled.People)
    object EditClient : Screen("edit_client/{clientId}", "Edit Client", Icons.Filled.People) {
        fun createRoute(clientId: Int) = "edit_client/$clientId"
    }
    object ClientDetails : Screen("client_details/{clientId}", "Client Details", Icons.Filled.People) {
        fun createRoute(clientId: Int) = "client_details/$clientId"
    }
    object Leads : Screen("leads", "Leads", Icons.Filled.Person)
    object AddLead : Screen("add_lead", "Add Lead", Icons.Filled.Person)
    object EditLead : Screen("edit_lead/{leadId}", "Edit Lead", Icons.Filled.Person) {
        fun createRoute(leadId: Int) = "edit_lead/$leadId"
    }
    object LeadDetails : Screen("lead_details/{leadId}", "Lead Details", Icons.Filled.Person) {
        fun createRoute(leadId: Int) = "lead_details/$leadId"
    }
    object AddTask : Screen("add_task", "Add Task", Icons.Filled.CheckCircle)
    object EditTask : Screen("edit_task/{taskId}", "Edit Task", Icons.Filled.CheckCircle) {
        fun createRoute(taskId: Int) = "edit_task/$taskId"
    }
    object TaskDetails : Screen("task_details/{taskId}", "Task Details", Icons.Filled.CheckCircle) {
        fun createRoute(taskId: Int) = "task_details/$taskId"
    }
    object AddMeeting : Screen("add_meeting", "Add Meeting", Icons.Filled.Dashboard)
    object EditMeeting : Screen("edit_meeting/{meetingId}", "Edit Meeting", Icons.Filled.Dashboard) {
        fun createRoute(meetingId: Int) = "edit_meeting/$meetingId"
    }
    object MeetingDetails : Screen("meeting_details/{meetingId}", "Meeting Details", Icons.Filled.Dashboard) {
        fun createRoute(meetingId: Int) = "meeting_details/$meetingId"
    }
    object AddInvoice : Screen("add_invoice", "Create Invoice", Icons.Filled.BarChart)
    object EditInvoice : Screen("edit_invoice/{invoiceId}", "Edit Invoice", Icons.Filled.BarChart) {
        fun createRoute(invoiceId: Int) = "edit_invoice/$invoiceId"
    }
    object InvoiceDetails : Screen("invoice_details/{invoiceId}", "Invoice Details", Icons.Filled.BarChart) {
        fun createRoute(invoiceId: Int) = "invoice_details/$invoiceId"
    }
    object GlobalSearch : Screen("global_search", "Search", Icons.Filled.Search)

    object Contractors : Screen("contractors", "Contractors", Icons.Filled.Person)
    object AddContractor : Screen("add_contractor", "Add Contractor", Icons.Filled.Person)
    object EditContractor : Screen("edit_contractor/{contractorId}", "Edit Contractor", Icons.Filled.Person) {
        fun createRoute(contractorId: Int) = "edit_contractor/$contractorId"
    }
    object ContractorDetails : Screen("contractor_details/{contractorId}", "Contractor Details", Icons.Filled.Person) {
        fun createRoute(contractorId: Int) = "contractor_details/$contractorId"
    }

    object Deals : Screen("deals", "Deals", Icons.Filled.Handshake)
    object AddDeal : Screen("add_deal", "Add Deal", Icons.Filled.Handshake)
    object EditDeal : Screen("edit_deal/{dealId}", "Edit Deal", Icons.Filled.Handshake) {
        fun createRoute(dealId: Int) = "edit_deal/$dealId"
    }
    object DealDetails : Screen("deal_details/{dealId}", "Deal Details", Icons.Filled.Handshake) {
        fun createRoute(dealId: Int) = "deal_details/$dealId"
    }
}
