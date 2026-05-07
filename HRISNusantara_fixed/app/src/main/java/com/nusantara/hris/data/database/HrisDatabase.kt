package com.nusantara.hris.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nusantara.hris.data.model.*

@Database(
    entities = [
        User::class,
        Employee::class,
        Attendance::class,
        LeaveRequest::class,
        Payroll::class,
        Recruitment::class,
        Applicant::class,
        Evaluation::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HrisDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun leaveRequestDao(): LeaveRequestDao
    abstract fun payrollDao(): PayrollDao
    abstract fun recruitmentDao(): RecruitmentDao
    abstract fun applicantDao(): ApplicantDao
    abstract fun evaluationDao(): EvaluationDao

    companion object {
        @Volatile
        private var INSTANCE: HrisDatabase? = null

        fun getDatabase(context: Context): HrisDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HrisDatabase::class.java,
                    "hris_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
