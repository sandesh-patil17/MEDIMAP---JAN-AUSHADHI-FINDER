package com.medimap.janaushadhi.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val medicineName: String,
    val refillDate: Long,       // Unix timestamp
    val quantity: Int = 0,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
