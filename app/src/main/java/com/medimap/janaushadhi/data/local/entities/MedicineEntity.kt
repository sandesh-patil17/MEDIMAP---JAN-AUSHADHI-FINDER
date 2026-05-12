package com.medimap.janaushadhi.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val brandName: String,
    val genericName: String,
    val salt: String,
    val category: String,
    val brandedPrice: Double,
    val genericPrice: Double,
    val dosageStrength: String = "",
    val manufacturer: String = ""
)
