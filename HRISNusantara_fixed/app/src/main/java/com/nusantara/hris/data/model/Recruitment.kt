package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recruitment")
data class Recruitment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val position: String,
    val department: String,
    val quota: Int,
    val description: String = "",
    val status: String = "OPEN" // OPEN, CLOSED
)