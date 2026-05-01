package com.example.glamzy.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class Service(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val salonId: Int,
    val name: String,
    val description: String,
    val price: Double,
    val durationMinutes: Int,
    val category: String,
    val imageUri: String = ""   // stores local URI or empty
)