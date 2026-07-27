package com.example

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.worker.AutoBackupWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class CrmApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        scheduleAutoBackup()
    }

    /**
     * Always kept scheduled (KEEP policy = idempotent across app restarts). The worker itself
     * checks the "auto backup enabled" + "folder chosen" preferences and no-ops if either is
     * missing, so toggling the Settings switch doesn't need to touch WorkManager scheduling.
     */
    private fun scheduleAutoBackup() {
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "auto_backup_daily",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
