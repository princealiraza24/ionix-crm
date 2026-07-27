package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes", indices = [androidx.room.Index(value = ["createdAt"])])
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val relatedId: Int,
    val relatedType: String, // e.g., "CLIENT", "LEAD", "TASK"
    val content: String,
    val createdAt: Long
)
