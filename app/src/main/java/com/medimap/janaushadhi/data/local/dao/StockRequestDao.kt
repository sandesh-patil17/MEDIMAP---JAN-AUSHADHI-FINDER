package com.medimap.janaushadhi.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.medimap.janaushadhi.data.local.entities.StockRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockRequestDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: StockRequestEntity)

    @Query("SELECT * FROM stock_requests ORDER BY requestDate DESC")
    fun getAllRequests(): Flow<List<StockRequestEntity>>
}
