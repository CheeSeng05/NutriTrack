package com.fit2081.nutritrack.data.nutricoachtips

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NutriCoachTipsDao {

    @Query("SELECT * FROM nutri_coach WHERE patientId = :patientId ORDER BY id DESC")
    fun getTipsForPatient(patientId: String): Flow<List<NutriCoachTips>>

    @Insert
    suspend fun insert(nutriCoachTips: NutriCoachTips)

    @Query("SELECT * FROM nutri_coach")
    fun getAllNutriCoachTips(): Flow<List<NutriCoachTips>>

    @Query("Select * FROM nutri_coach WHERE patientId = :patientId")
    fun getNutriCoachTipsByPatientId(patientId: String): Flow<List<NutriCoachTips>>

    @Delete
    suspend fun deleteTip(tip: NutriCoachTips)
}