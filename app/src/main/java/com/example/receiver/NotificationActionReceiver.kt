package com.example.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra("action")
        val type = intent.getStringExtra("target_type")
        val id = intent.getIntExtra("target_id", -1)

        if (action == "MARK_DONE" && id != -1) {
            val db = AppDatabase.getDatabase(context)
            val dao = db.crmDao()
            CoroutineScope(Dispatchers.IO).launch {
                when (type) {
                    "TASK" -> {
                        val task = dao.getTaskById(id)
                        if (task != null) {
                            dao.updateTask(task.copy(isCompleted = true))
                        }
                    }
                    "MEETING" -> {
                        val meeting = dao.getMeetingById(id)
                        if (meeting != null) {
                            dao.updateMeeting(meeting.copy(isCompleted = true))
                        }
                    }
                    "INVOICE" -> {
                        val invoice = dao.getInvoiceById(id)
                        if (invoice != null) {
                            dao.updateInvoice(invoice.copy(status = "Paid"))
                        }
                    }
                }
            }
            // Cancel notification
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(id)
        }
    }
}
