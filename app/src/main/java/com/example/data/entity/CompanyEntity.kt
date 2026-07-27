package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companies", indices = [androidx.room.Index(value = ["name"])])
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val industry: String = "",
    val website: String = ""
)
