package com.example.glamzy.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val salonId: Int,
    val serviceId: Int,
    val salonName: String,
    val serviceName: String,
    val servicePrice: Double,
    val date: String,
    val time: String,
    val status: String = "Pending",
    val createdAt: Long = System.currentTimeMillis()
)