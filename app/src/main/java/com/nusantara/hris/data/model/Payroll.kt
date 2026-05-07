package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payroll")
data class Payroll(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val employeeId: Int,
    val month: String,          // format: "2024-01"
    val basicSalary: Double,
    val allowance: Double = 0.0,
    val deduction: Double = 0.0,
    val totalSalary: Double,    // basicSalary + allowance - deduction
    val status: String = "UNPAID" // UNPAID, PAID
)