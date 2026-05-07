package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val employeeCode: String,   // NIP/ID Karyawan
    val name: String,
    val department: String,
    val position: String,
    val dateOfHire: String,     // format: "2024-01-15"
    val status: String,         // PERMANENT / CONTRACT
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val photoUrl: String = ""
)