package com.medimap.janaushadhi.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medicines: List<com.medimap.janaushadhi.data.local.entities.MedicineEntity>)

    @Query("SELECT * FROM medicines ORDER BY brandName ASC")
    fun getAllMedicines(): Flow<List<com.medimap.janaushadhi.data.local.entities.MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: Int): com.medimap.janaushadhi.data.local.entities.MedicineEntity?

    @Query("""
        SELECT * FROM medicines 
        WHERE brandName LIKE '%' || :query || '%' 
           OR genericName LIKE '%' || :query || '%'
           OR salt LIKE '%' || :query || '%'
        ORDER BY brandName ASC
    """)
    fun searchMedicines(query: String): Flow<List<com.medimap.janaushadhi.data.local.entities.MedicineEntity>>

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun getCount(): Int

    @Query("SELECT DISTINCT category FROM medicines ORDER BY category ASC")
    fun getAllCategories(): Flow<List<String>>

    @Query("SELECT * FROM medicines WHERE category = :category ORDER BY brandName ASC")
    fun getMedicinesByCategory(category: String): Flow<List<com.medimap.janaushadhi.data.local.entities.MedicineEntity>>
}
