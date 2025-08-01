package com.fit2081.nutritrack.data.foodintake

import android.content.Context
import com.fit2081.nutritrack.data.AppDatabase

class FoodIntakeRepository(context: Context) {

    private val foodIntakeDao =
        AppDatabase.getDatabase(context).foodIntakeDao()

    suspend fun upsertFoodIntake(questionnaire: FoodIntake) {
        foodIntakeDao.upsertFoodIntake(questionnaire)
    }

    suspend fun getFoodIntakeById(patientId: String): FoodIntake? =
        foodIntakeDao.getFoodIntakeById(patientId)

}