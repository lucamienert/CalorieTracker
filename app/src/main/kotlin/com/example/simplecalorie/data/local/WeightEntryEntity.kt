package com.example.simplecalorie.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val entryId: Long = 0,
    val weightKg: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String
)
