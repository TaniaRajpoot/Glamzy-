package com.example.glamzy.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salons")
data class Salon(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: Int,
    val name: String,
    val description: String,
    val address: String,
    val city: String = "Lahore",
    val phone: String,
    val category: String,
    val rating: Float = 4.5f,
    val totalReviews: Int = 0,
    val imageUri: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)