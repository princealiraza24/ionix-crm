package com.example.worker

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ui.viewmodel.BackupHelper
import com.example.ui.viewmodel.SettingsManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes a timestamped SQLite backup into whatever folder the user picked via
 * ActivityResultContracts.OpenDocumentTree in Settings. If they picked "Google Drive" as the
 * storage provider (the Drive app registers itself as a SAF document provider), the file lands
 * in their Drive automatically -- no separate OAuth/Drive-API integration required.
 *
 * Keeps at most MAX_BACKUPS files in the folder, deleting the oldest ones it created.
 */
class AutoBackupWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val MAX_BACKUPS = 10
        private const val FILE_PREFIX = "ionix_crm_backup_"
        const val MANUAL_WORK_NAME = "manual_backup_work"
    }

    override suspend fun doWork(): Result {
        val settingsManager = SettingsManager(applicationContext)
        if (!settingsManager.isAutoBackupEnabledOnce()) return Result.success()

        val folderUriString = settingsManager.getBackupFolderUriOnce() ?: return Result.success()
        val treeUri = Uri.parse(folderUriString)
        val resolver = applicationContext.contentResolver

        return try {
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "$FILE_PREFIX$timestamp.db"

            val newFileUri = DocumentsContract.createDocument(
                resolver,
                parentDocUri,
                "application/x-sqlite3",
                fileName
            ) ?: return Result.failure()

            val success = BackupHelper.backupDatabase(applicationContext, newFileUri)
            if (!success) return Result.retry()

            settingsManager.setLastBackupTime(System.currentTimeMillis())
            pruneOldBackups(resolver, parentDocUri, treeUri)

            Result.success()
        } catch (e: SecurityException) {
            // We lost persisted permission to the folder (e.g. user revoked it, or it was on
            // removable storage). Nothing we can do automatically -- surface via lastBackupTime
            // staying stale, which the Settings screen can flag to the user.
            Result.failure()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun pruneOldBackups(resolver: android.content.ContentResolver, parentDocUri: Uri, treeUri: Uri) {
        try {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri,
                DocumentsContract.getDocumentId(parentDocUri)
            )
            val cursor = resolver.query(
                childrenUri,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null
            ) ?: return

            val backups = mutableListOf<Pair<String, String>>() // documentId to displayName
            cursor.use {
                while (it.moveToNext()) {
                    val docId = it.getString(0)
                    val name = it.getString(1) ?: continue
                    if (name.startsWith(FILE_PREFIX)) backups.add(docId to name)
                }
            }

            // Filenames are timestamp-sortable, so lexicographic sort == chronological sort.
            val sorted = backups.sortedByDescending { it.second }
            if (sorted.size > MAX_BACKUPS) {
                sorted.drop(MAX_BACKUPS).forEach { (docId, _) ->
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    DocumentsContract.deleteDocument(resolver, docUri)
                }
            }
        } catch (e: Exception) {
            // Pruning failure shouldn't fail the whole backup job.
        }
    }
}
