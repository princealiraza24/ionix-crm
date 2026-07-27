package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contractors", indices = [androidx.room.Index(value = ["name"])])
data class ContractorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val skills: String = "",       // comma-separated tags, e.g. "Web Dev, SEO, Copywriting"
    val rateInfo: String = "",     // free text, e.g. "$40/hr" or "$500/project"
    val availability: String = "Available", // Available, Busy, Unavailable
    val rating: Float = 0f,        // 0-5, your own reliability rating
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val isFavorite: Boolean = false
)
