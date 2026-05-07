package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val employeeId: Int,
    val date: String,           // format: "2024-01-15"
    val clockIn: String = "",   // format: "08:00"
    val clockOut: String = "",  // format: "17:00"
    val status: String = "PRESENT" // PRESENT, ABSENT, LATE, LEAVE
)