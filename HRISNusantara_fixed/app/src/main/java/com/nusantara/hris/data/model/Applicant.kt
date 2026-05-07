package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "applicants")
data class Applicant(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val recruitmentId: Int,
    val name: String,
    val email: String,
    val phone: String,
    val address: String = "",
    val education: String = "",
    val experience: String = "",
    val cvLink: String = "",
    val notes: String = "",
    val cvPath: String = "",
    val status: String = "SCREENING"
)
