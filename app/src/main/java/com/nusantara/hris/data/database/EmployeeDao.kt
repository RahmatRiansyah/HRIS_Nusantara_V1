package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.Employee

@Dao
interface EmployeeDao {

    @Insert
    suspend fun insert(employee: Employee)

    @Update
    suspend fun update(employee: Employee)

    @Delete
    suspend fun delete(employee: Employee)

    @Query("SELECT * FROM employees")
    suspend fun getAllEmployees(): List<Employee>

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeById(id: Int): Employee?

    @Query("SELECT * FROM employees WHERE department = :dept")
    suspend fun getEmployeesByDepartment(dept: String): List<Employee>
}