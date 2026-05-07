package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.Payroll

@Dao
interface PayrollDao {

    @Insert
    suspend fun insert(payroll: Payroll)

    @Update
    suspend fun update(payroll: Payroll)

    @Delete
    suspend fun delete(payroll: Payroll)

    @Query("SELECT * FROM payroll WHERE employeeId = :empId")
    suspend fun getPayrollByEmployee(empId: Int): List<Payroll>

    @Query("SELECT * FROM payroll WHERE month LIKE '%' || :month || '%'")
    suspend fun getPayrollByMonth(month: String): List<Payroll>

    @Query("SELECT * FROM payroll")
    suspend fun getAllPayroll(): List<Payroll>
}
