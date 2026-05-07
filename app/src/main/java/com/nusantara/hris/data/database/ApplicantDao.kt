package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.Applicant

@Dao
interface ApplicantDao {

    @Insert
    suspend fun insert(applicant: Applicant)

    @Update
    suspend fun update(applicant: Applicant)

    @Query("SELECT * FROM applicants WHERE recruitmentId = :recruitId")
    suspend fun getApplicantsByRecruitment(recruitId: Int): List<Applicant>
}