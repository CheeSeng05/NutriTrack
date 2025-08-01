package com.fit2081.nutritrack.data.foodintake

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class FoodIntakeViewModel(context: Context):ViewModel() {

    private val foodIntakeRepository: FoodIntakeRepository =
        FoodIntakeRepository(context)

    suspend fun getFoodIntakeById(patientId: String): FoodIntake? {
        return foodIntakeRepository.getFoodIntakeById(patientId)
    }

    fun upsertFoodIntake(foodIntake: FoodIntake) {
        viewModelScope.launch {
            foodIntakeRepository.upsertFoodIntake(foodIntake)
        }
    }

    class FoodIntakeViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FoodIntakeViewModel(context) as T
    }
}