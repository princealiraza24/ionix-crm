package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks", indices = [androidx.room.Index(value = ["isCompleted", "id"])])
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val priority: String,
    val dueDate: Long? = null,
    val dueTime: Long? = null,
    val assignedClientId: Int? = null,
    val assignedLeadId: Int? = null,
    val status: String = "Pending",
    val reminderSet: Boolean = false,
    val reminderTime: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
