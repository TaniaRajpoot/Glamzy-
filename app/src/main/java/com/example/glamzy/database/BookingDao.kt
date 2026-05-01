package com.example.glamzy.database

import androidx.room.*
import com.example.glamzy.models.Booking

@Dao
interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Query("SELECT * FROM bookings WHERE customerId = :customerId ORDER BY createdAt DESC")
    suspend fun getBookingsByCustomer(customerId: Int): List<Booking>

    @Query("SELECT * FROM bookings WHERE salonId = :salonId ORDER BY createdAt DESC")
    suspend fun getBookingsBySalon(salonId: Int): List<Booking>

    @Update
    suspend fun updateBooking(booking: Booking)

    @Query("SELECT COUNT(*) FROM bookings WHERE salonId = :salonId")
    suspend fun getTotalBookingsForSalon(salonId: Int): Int

    @Query("SELECT COUNT(*) FROM bookings WHERE salonId = :salonId AND status = 'Pending'")
    suspend fun getPendingBookingsForSalon(salonId: Int): Int

    @Query("SELECT COALESCE(SUM(servicePrice), 0) FROM bookings WHERE salonId = :salonId AND status != 'Cancelled'")
    suspend fun getTotalRevenueForSalon(salonId: Int): Double
}