package com.example.dailyquoteapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class Quote(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val text: String,
    val author: String?,
    val fetchedDate: Long, // Timestamp when quote was fetched
    val isToday: Boolean = false // Mark current day's quote
)
