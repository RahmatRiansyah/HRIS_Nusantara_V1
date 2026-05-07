package com.nusantara.hris.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evaluations")
data class Evaluation(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val employeeId: Int,
    val period: String,             // format: "2024-Q1"
    val productivity: Double,       // bobot 40%
    val attendance: Double,         // bobot 20%
    val teamwork: Double,           // bobot 20%
    val discipline: Double,         // bobot 20%
    val totalScore: Double,         // hasil akhir KPI
    val notes: String = ""
)