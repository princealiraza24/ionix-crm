package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.BackupHelper
import com.example.ui.viewmodel.CrmViewModel
import com.example.ui.viewmodel.ThemeMode
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(viewModel: CrmViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val clients by viewModel.clients.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val payments by viewModel.payments.collectAsState()

    val themeMode by viewModel.themeMode.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val backupFolderUri by viewModel.backupFolderUri.collectAsState()
    val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsState()
    val lastBackupTime by viewModel.lastBackupTime.collectAsState()

    var showThemeDialog by remember { mutableStateOf(false) }

    val folderPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            viewModel.setBackupFolderUri(it.toString())
            Toast.makeText(context, "Backup folder set. Enable Auto Backup below.", Toast.LENGTH_SHORT).show()
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-sqlite3")) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = BackupHelper.backupDatabase(context, it)
                Toast.makeText(context, if (success) "Backup successful" else "Backup failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = BackupHelper.restoreDatabase(context, it)
                if (success) {
                    Toast.makeText(context, "Restore successful. Please restart the app.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Restore failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = BackupHelper.exportCsv(context, it, clients, tasks)
                Toast.makeText(context, if (success) "CSV exported successfully" else "CSV export failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        uri?.let {
            coroutineScope.launch {
                val totalRevenue = payments.sumOf { p -> p.amount }
                val totalInvoices = invoices.sumOf { i -> i.grandTotal }
                val outstanding = totalInvoices - totalRevenue
                
                val reportData = """
                    Total Revenue: ${"$"}${String.format("%.2f", totalRevenue)}
                    Total Invoiced: ${"$"}${String.format("%.2f", totalInvoices)}
                    Outstanding Balance: ${"$"}${String.format("%.2f", outstanding)}
                    
                    Invoices Generated: ${invoices.size}
                    Payments Received: ${payments.size}
                """.trimIndent()
                
                val success = BackupHelper.exportPdf(context, it, reportData)
                Toast.makeText(context, if (success) "PDF exported successfully" else "PDF export failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Select Theme") },
            text = {
                Column {
                    ThemeOption("System Default", ThemeMode.SYSTEM, themeMode) {
                        viewModel.setThemeMode(ThemeMode.SYSTEM)
                        showThemeDialog = false
                    }
                    ThemeOption("Light Theme", ThemeMode.LIGHT, themeMode) {
                        viewModel.setThemeMode(ThemeMode.LIGHT)
                        showThemeDialog = false
                    }
                    ThemeOption("Dark Theme", ThemeMode.DARK, themeMode) {
                        viewModel.setThemeMode(ThemeMode.DARK)
                        showThemeDialog = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Close") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        item {
            SettingsItem("Data Backup", "Export database to local storage", Icons.Filled.Backup) {
                backupLauncher.launch("crm_backup_${System.currentTimeMillis()}.db")
            }
            SettingsItem("Restore Data", "Import database from local storage", Icons.Filled.Restore) {
                restoreLauncher.launch(arrayOf("application/x-sqlite3", "application/octet-stream", "*/*"))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Automated Backup",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            SettingsItem(
                "Backup Folder",
                if (backupFolderUri != null) "Folder selected \u2014 pick \"Google Drive\" here to back up to the cloud" else "Not set \u2014 choose a folder (pick Google Drive to back up to the cloud)",
                Icons.Filled.Folder
            ) {
                folderPickerLauncher.launch(null)
            }

            SettingsSwitchItem(
                title = "Auto Backup Daily",
                subtitle = if (backupFolderUri == null) "Choose a backup folder first" else "Backs up automatically once a day",
                icon = Icons.Filled.CloudUpload,
                checked = autoBackupEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && backupFolderUri == null) {
                        Toast.makeText(context, "Choose a backup folder first", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.setAutoBackupEnabled(enabled)
                    }
                }
            )

            val lastBackupText = lastBackupTime?.let {
                "Last backup: ${SimpleDateFormat("MMM dd, yyyy \u2022 HH:mm", Locale.getDefault()).format(Date(it))}"
            } ?: "No automated backup yet"

            SettingsItem("Backup Now", lastBackupText, Icons.Filled.Sync) {
                if (backupFolderUri == null) {
                    Toast.makeText(context, "Choose a backup folder first", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.backupNow()
                    Toast.makeText(context, "Backup started", Toast.LENGTH_SHORT).show()
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            
            val themeStr = when(themeMode) {
                ThemeMode.LIGHT -> "Light Theme"
                ThemeMode.DARK -> "Dark Theme"
                ThemeMode.SYSTEM -> "System Theme"
            }
            SettingsItem("Theme", themeStr, Icons.Filled.DarkMode) {
                showThemeDialog = true
            }
            
            SettingsSwitchItem(
                title = "Notifications",
                subtitle = "Manage app notifications",
                icon = Icons.Filled.Notifications,
                checked = notificationsEnabled,
                onCheckedChange = { viewModel.setNotificationsEnabled(it) }
            )
            
            SettingsItem("Export to CSV", "Export clients and tasks to CSV", Icons.Filled.FileDownload) {
                csvLauncher.launch("crm_export_${System.currentTimeMillis()}.csv")
            }
            SettingsItem("Export to PDF", "Export financial reports to PDF", Icons.Filled.PictureAsPdf) {
                pdfLauncher.launch("crm_report_${System.currentTimeMillis()}.pdf")
            }
            
            SettingsItem("About App", "Version 1.0.0", Icons.Filled.Info) {
                Toast.makeText(context, "Ionix CRM v1.0.0", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
fun ThemeOption(text: String, mode: ThemeMode, currentMode: ThemeMode, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = mode == currentMode, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun SettingsItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SettingsSwitchItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
