package com.nusantara.hris.data.database

import androidx.room.*
import com.nusantara.hris.data.model.Recruitment

@Dao
interface RecruitmentDao {

    @Insert
    suspend fun insert(recruitment: Recruitment)

    @Update
    suspend fun update(recruitment: Recruitment)

    @Query("SELECT * FROM recruitment")
    suspend fun getAllRecruitments(): List<Recruitment>

    @Query("SELECT * FROM recruitment WHERE status = 'OPEN'")
    suspend fun getOpenRecruitments(): List<Recruitment>
}