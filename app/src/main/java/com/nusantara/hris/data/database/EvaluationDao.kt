package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.Evaluation

@Dao
interface EvaluationDao {

    @Insert
    suspend fun insert(evaluation: Evaluation)

    @Update
    suspend fun update(evaluation: Evaluation)

    @Query("SELECT * FROM evaluations WHERE employeeId = :empId")
    suspend fun getEvaluationByEmployee(empId: Int): List<Evaluation>

    @Query("SELECT * FROM evaluations WHERE period = :period")
    suspend fun getEvaluationByPeriod(period: String): List<Evaluation>
}