package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leads", indices = [androidx.room.Index(value = ["name"])])
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val companyName: String,
    val contactPerson: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val website: String = "",
    val address: String = "",
    val industry: String = "",
    val budget: Double = 0.0,
    val expectedRevenue: Double = 0.0,
    val source: String = "",
    val priority: String = "Medium",
    val status: String = "New",
    val assignedEmployee: String = "",
    val expectedClosingDate: Long? = null,
    val lastContactDate: Long? = null,
    val nextFollowUpDate: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val isFavorite: Boolean = false,
    val isConverted: Boolean = false
)
