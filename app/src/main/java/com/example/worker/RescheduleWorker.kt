package com.example.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.database.AppDatabase
import com.example.ui.viewmodel.NotificationHelper
import kotlinx.coroutines.flow.first

class RescheduleWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.getDatabase(applicationContext).crmDao()
        
        // Reschedule tasks
        val tasks = dao.getAllTasks().first()
        tasks.filter { it.reminderSet && !it.isCompleted && it.reminderTime != null && it.reminderTime > System.currentTimeMillis() }
            .forEach { task ->
                NotificationHelper.scheduleTaskReminder(applicationContext, task)
            }

        // Reschedule meetings
        val meetings = dao.getAllMeetings().first()
        meetings.filter { it.reminderSet && !it.isCompleted && it.date != null && it.time != null }
            .forEach { meeting ->
                NotificationHelper.scheduleMeetingReminder(applicationContext, meeting)
            }

        // Reschedule invoices
        val invoices = dao.getAllInvoices().first()
        invoices.filter { it.status == "Pending" || it.status == "Overdue" }
            .forEach { invoice ->
                // Invoices might not have due date in entity, but let's check
            }

        return Result.success()
    }
}
