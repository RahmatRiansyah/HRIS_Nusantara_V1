package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.LeaveRequest

@Dao
interface LeaveRequestDao {

    @Insert
    suspend fun insert(leaveRequest: LeaveRequest)

    @Update
    suspend fun update(leaveRequest: LeaveRequest)

    @Query("SELECT * FROM leave_requests WHERE employeeId = :empId")
    suspend fun getLeaveByEmployee(empId: Int): List<LeaveRequest>

    @Query("SELECT * FROM leave_requests WHERE status = 'PENDING'")
    suspend fun getPendingLeaves(): List<LeaveRequest>
}