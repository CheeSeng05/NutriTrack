package com.fit2081.nutritrack.data.nutricoachtips

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nutri_coach")
data class NutriCoachTips (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val patientId: String,
    val tips: String,
)