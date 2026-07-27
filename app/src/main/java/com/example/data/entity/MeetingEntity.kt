package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meetings", indices = [androidx.room.Index(value = ["date", "time"])])
data class MeetingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val clientName: String,
    val clientId: Int? = null,
    val date: Long? = null,
    val time: Long? = null,
    val location: String = "",
    val agenda: String = "",
    val notes: String = "",
    val reminderSet: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
