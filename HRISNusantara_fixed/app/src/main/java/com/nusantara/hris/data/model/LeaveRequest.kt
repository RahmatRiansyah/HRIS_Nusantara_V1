package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leave_requests")
data class LeaveRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val employeeId: Int,
    val startDate: String,
    val endDate: String,
    val reason: String,
    val type: String,           // SICK, ANNUAL, EMERGENCY
    val status: String = "PENDING" // PENDING, APPROVED, REJECTED
)