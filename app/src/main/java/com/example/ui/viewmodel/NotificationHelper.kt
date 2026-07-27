package com.example.ui.viewmodel

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.MeetingEntity
import com.example.data.entity.TaskEntity
import com.example.worker.NotificationWorker
import java.util.concurrent.TimeUnit

object NotificationHelper {
    fun scheduleTaskReminder(context: Context, task: TaskEntity) {
        val reminderTime = task.reminderTime ?: return
        val delay = reminderTime - System.currentTimeMillis()
        if (delay <= 0) return

        val data = Data.Builder()
            .putString(NotificationWorker.KEY_TYPE, "TASK")
            .putInt(NotificationWorker.KEY_ID, task.id)
            .putString(NotificationWorker.KEY_TITLE, "Task Reminder")
            .putString(NotificationWorker.KEY_MESSAGE, task.title)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("task_${task.id}")
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }

    fun cancelTaskReminder(context: Context, taskId: Int) {
        WorkManager.getInstance(context).cancelAllWorkByTag("task_$taskId")
    }

    fun scheduleMeetingReminder(context: Context, meeting: MeetingEntity) {
        // Meeting reminder 15 minutes before the time
        val meetingTime = meeting.time ?: return
        val reminderTime = meetingTime - (15 * 60 * 1000)
        val delay = reminderTime - System.currentTimeMillis()
        if (delay <= 0) return

        val data = Data.Builder()
            .putString(NotificationWorker.KEY_TYPE, "MEETING")
            .putInt(NotificationWorker.KEY_ID, meeting.id)
            .putString(NotificationWorker.KEY_TITLE, "Upcoming Meeting")
            .putString(NotificationWorker.KEY_MESSAGE, "Meeting: ${meeting.title} with ${meeting.clientName}")
            .build()

        val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("meeting_${meeting.id}")
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }

    fun cancelMeetingReminder(context: Context, meetingId: Int) {
        WorkManager.getInstance(context).cancelAllWorkByTag("meeting_$meetingId")
    }

    fun scheduleInvoiceReminder(context: Context, invoice: InvoiceEntity) {
        // Assume invoice is due 30 days after creation. Reminder 1 day before due
        val dueDate = invoice.createdAt + (30L * 24 * 60 * 60 * 1000)
        val reminderTime = dueDate - (24L * 60 * 60 * 1000)
        val delay = reminderTime - System.currentTimeMillis()
        if (delay <= 0) return

        val data = Data.Builder()
            .putString(NotificationWorker.KEY_TYPE, "INVOICE")
            .putInt(NotificationWorker.KEY_ID, invoice.id)
            .putString(NotificationWorker.KEY_TITLE, "Invoice Due Tomorrow")
            .putString(NotificationWorker.KEY_MESSAGE, "Invoice ${invoice.invoiceNumber} for $${invoice.grandTotal} is due soon.")
            .build()

        val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("invoice_${invoice.id}")
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }

    fun cancelInvoiceReminder(context: Context, invoiceId: Int) {
        WorkManager.getInstance(context).cancelAllWorkByTag("invoice_$invoiceId")
    }
}
