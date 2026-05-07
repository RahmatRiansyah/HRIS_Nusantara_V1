package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.Attendance

@Dao
interface AttendanceDao {

    @Insert
    suspend fun insert(attendance: Attendance)

    @Update
    suspend fun update(attendance: Attendance)

    @Query("SELECT * FROM attendance WHERE employeeId = :empId")
    suspend fun getAttendanceByEmployee(empId: Int): List<Attendance>

    @Query("SELECT * FROM attendance WHERE date = :date")
    suspend fun getAttendanceByDate(date: String): List<Attendance>

    @Query("SELECT * FROM attendance WHERE employeeId = :empId AND date = :date LIMIT 1")
    suspend fun getTodayAttendance(empId: Int, date: String): Attendance?
}