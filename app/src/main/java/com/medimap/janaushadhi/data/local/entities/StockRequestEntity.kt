package com.medimap.janaushadhi.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_requests")
data class StockRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val medicineName: String,
    val storeName: String,
    val userContact: String = "",
    val requestDate: Long = System.currentTimeMillis()
)
