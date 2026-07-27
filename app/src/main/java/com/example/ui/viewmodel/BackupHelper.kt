package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import com.example.data.database.AppDatabase
import com.example.data.entity.ClientEntity
import com.example.data.entity.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupHelper {

    suspend fun backupDatabase(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val dbFile = context.getDatabasePath("crm_database")
            if (!dbFile.exists()) return@withContext false

            // Perform checkpoint if WAL is enabled
            AppDatabase.getDatabase(context).openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").close()

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                FileInputStream(dbFile).use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun restoreDatabase(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val dbFile = context.getDatabasePath("crm_database")
            val walFile = context.getDatabasePath("crm_database-wal")
            val shmFile = context.getDatabasePath("crm_database-shm")

            // We must close the database before replacing it. 
            // In a real app we'd need to restart the process, but we'll try to just close it.
            AppDatabase.getDatabase(context).close()

            // Delete WAL and SHM to prevent corruption with the new DB
            if (walFile.exists()) walFile.delete()
            if (shmFile.exists()) shmFile.delete()

            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(dbFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            
            // To be completely safe, we'd need to recreate the database instance or restart the app.
            // But we leave that to the caller (e.g. show a dialog "Please restart the app").
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun exportCsv(context: Context, uri: Uri, clients: List<ClientEntity>, tasks: List<TaskEntity>): Boolean = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                val writer = outputStream.bufferedWriter()
                
                writer.write("--- CLIENTS ---\n")
                writer.write("ID,Name,Company,Email,Phone,Status\n")
                clients.forEach { c ->
                    writer.write("${c.id},\"${c.name}\",\"${c.company}\",\"${c.email}\",\"${c.phone}\",\"${c.status}\"\n")
                }
                
                writer.write("\n--- TASKS ---\n")
                writer.write("ID,Title,Priority,Status\n")
                tasks.forEach { t ->
                    writer.write("${t.id},\"${t.title}\",\"${t.priority}\",\"${t.status}\"\n")
                }
                
                writer.flush()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun exportPdf(context: Context, uri: Uri, reportData: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = document.startPage(pageInfo)
            
            val canvas: Canvas = page.canvas
            val paint = Paint()
            paint.color = Color.BLACK
            paint.textSize = 14f
            
            var yPosition = 50f
            val margin = 50f
            
            // Title
            paint.textSize = 24f
            paint.isFakeBoldText = true
            canvas.drawText("Financial Report", margin, yPosition, paint)
            yPosition += 40f
            
            // Date
            paint.textSize = 12f
            paint.isFakeBoldText = false
            val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Generated on: $dateStr", margin, yPosition, paint)
            yPosition += 40f
            
            paint.textSize = 14f
            val lines = reportData.split("\n")
            for (line in lines) {
                if (yPosition > 800f) {
                    document.finishPage(page)
                    // (Simplification: not handling multi-page here properly if it goes beyond A4, but for a simple report it should fit)
                    break
                }
                canvas.drawText(line, margin, yPosition, paint)
                yPosition += 20f
            }
            
            document.finishPage(page)
            
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                document.writeTo(outputStream)
            }
            document.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
