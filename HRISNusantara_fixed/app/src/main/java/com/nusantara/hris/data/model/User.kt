package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val password: String,
    val role: String, // ADMIN, HR_MANAGER, DEPT_MANAGER, EMPLOYEE
    val employeeId: Int? = null // relasi ke Employee
)