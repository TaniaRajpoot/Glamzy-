package com.example.glamzy.database

import androidx.room.*
import com.example.glamzy.models.Service

@Dao
interface ServiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: Service)

    @Query("SELECT * FROM services WHERE salonId = :salonId")
    suspend fun getServicesBySalon(salonId: Int): List<Service>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: Int): Service?

    @Delete
    suspend fun deleteService(service: Service)

    @Update
    suspend fun updateService(service: Service)
}