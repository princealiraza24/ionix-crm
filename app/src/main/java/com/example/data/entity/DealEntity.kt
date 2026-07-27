package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A placement/deal: you match a client's job to a contractor and take a commission.
 *
 * dealValue          = total amount the client pays for the job
 * commissionType     = "PERCENT" or "FIXED"
 * commissionValue    = either a % (e.g. 15.0 for 15%) or a flat amount, depending on commissionType
 * commissionAmount   = resolved commission in currency, always kept in sync by the ViewModel
 * contractorPayout   = dealValue - commissionAmount, what the contractor is owed
 */
@Entity(tableName = "deals", indices = [androidx.room.Index(value = ["clientId"]), androidx.room.Index(value = ["contractorId"])])
data class DealEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val clientId: Int,
    val clientName: String,
    val contractorId: Int? = null,
    val contractorName: String = "",
    val description: String = "",
    val dealValue: Double = 0.0,
    val commissionType: String = "PERCENT", // PERCENT or FIXED
    val commissionValue: Double = 0.0,
    val commissionAmount: Double = 0.0,
    val contractorPayout: Double = 0.0,
    val status: String = "Proposed", // Proposed, Active, Completed, Paid Out, Cancelled
    val invoiceId: Int? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
