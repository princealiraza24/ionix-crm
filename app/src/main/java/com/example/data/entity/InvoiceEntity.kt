package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val clientName: String,
    val services: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val subtotal: Double = 0.0,
    val grandTotal: Double = 0.0,
    val status: String = "Pending", // Paid, Pending, Overdue
    val createdAt: Long = System.currentTimeMillis(),
    val dealId: Int? = null
)
