package com.fit2081.nutritrack.data.nutricoachtips

import android.content.Context
import com.fit2081.nutritrack.data.AppDatabase
import kotlinx.coroutines.flow.Flow

class NutriCoachTipsRepository(context:Context) {
    private val nutriCoachTipsDao =
        AppDatabase.getDatabase(context).nutriCoachTipsDao()

    val allTips: Flow<List<NutriCoachTips>> = nutriCoachTipsDao.getAllNutriCoachTips()

    fun getTipsForPatient(patientId: String): Flow<List<NutriCoachTips>> {
        return nutriCoachTipsDao.getTipsForPatient(patientId)
    }

    suspend fun insert(tips: NutriCoachTips) {
        nutriCoachTipsDao.insert(tips)
    }

    suspend fun deleteTip(tip: NutriCoachTips) {
        nutriCoachTipsDao.deleteTip(tip)
    }

}