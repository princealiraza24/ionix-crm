package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.receiver.NotificationActionReceiver

class NotificationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: return Result.failure()
        val id = inputData.getInt(KEY_ID, -1)
        val title = inputData.getString(KEY_TITLE) ?: "Reminder"
        val message = inputData.getString(KEY_MESSAGE) ?: ""

        showNotification(applicationContext, type, id, title, message)
        return Result.success()
    }

    private fun showNotification(context: Context, type: String, id: Int, title: String, message: String) {
        val channelId = "crm_reminders"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "CRM Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for tasks, meetings, and invoices"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // We launch MainActivity. We could pass deep link, but for now simple Intent is fine
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("target_type", type)
            putExtra("target_id", id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Add Notification Actions
        val actionIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            putExtra("target_type", type)
            putExtra("target_id", id)
            putExtra("action", "MARK_DONE")
        }
        val actionPendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            actionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) 
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_menu_edit, "Mark as Done", actionPendingIntent)
            .build()

        notificationManager.notify(id, notification)
    }

    companion object {
        const val KEY_TYPE = "type"
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
    }
}
