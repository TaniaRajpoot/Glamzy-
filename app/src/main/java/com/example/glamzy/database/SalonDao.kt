package com.example.glamzy.database

import androidx.room.*
import com.example.glamzy.models.Salon

@Dao
interface SalonDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalon(salon: Salon): Long

    @Query("SELECT * FROM salons")
    suspend fun getAllSalons(): List<Salon>

    @Query("SELECT * FROM salons WHERE ownerId = :ownerId LIMIT 1")
    suspend fun getSalonByOwner(ownerId: Int): Salon?

    @Query("SELECT * FROM salons WHERE id = :salonId LIMIT 1")
    suspend fun getSalonById(salonId: Int): Salon?

    @Query("SELECT * FROM salons WHERE category = :category")
    suspend fun getSalonsByCategory(category: String): List<Salon>

    @Query("""
        SELECT * FROM salons 
        WHERE name LIKE '%' || :query || '%' 
           OR address LIKE '%' || :query || '%'
           OR city LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
    """)
    suspend fun searchSalons(query: String): List<Salon>

    @Query("SELECT * FROM salons WHERE city LIKE '%' || :city || '%'")
    suspend fun getSalonsByCity(city: String): List<Salon>

    @Update
    suspend fun updateSalon(salon: Salon)

    @Delete
    suspend fun deleteSalon(salon: Salon)
}