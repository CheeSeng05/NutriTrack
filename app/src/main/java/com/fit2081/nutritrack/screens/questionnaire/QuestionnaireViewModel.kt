package com.fit2081.nutritrack.screens.questionnaire

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class QuestionnaireViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuestionnaireState())
    val uiState: StateFlow<QuestionnaireState> = _uiState.asStateFlow()

    fun updateFoodCategory(category: String, checked: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                foodStates = currentState.foodStates.toMutableMap().apply {
                    this[category] = checked
                }
            )
        }
    }

    fun updateSelectedPersona(persona: String) {
        _uiState.update { currentState ->
            currentState.copy(selectedPersona = persona)
        }
    }

    fun updateTime(preferenceKey: String, time: String) {
        _uiState.update { currentState ->
            currentState.copy(
                timeStates = currentState.timeStates.toMutableMap().apply {
                    this[preferenceKey] = time
                }
            )
        }
    }

    fun loadInitialData(
        eatsFruits: Boolean,
        eatsVegetables: Boolean,
        eatsGrains: Boolean,
        eatsRedMeat: Boolean,
        eatsSeafood: Boolean,
        eatsPoultry: Boolean,
        eatsFish: Boolean,
        eatsEggs: Boolean,
        eatsNutsSeeds: Boolean,
        personaType: String,
        mealTime: String,
        sleepTime: String,
        wakeTime: String
    ) {
        _uiState.update {
            QuestionnaireState(
                foodStates = mapOf(
                    "Fruits" to eatsFruits,
                    "Vegetables" to eatsVegetables,
                    "Grains" to eatsGrains,
                    "Red_Meat" to eatsRedMeat,
                    "Seafood" to eatsSeafood,
                    "Poultry" to eatsPoultry,
                    "Fish" to eatsFish,
                    "Eggs" to eatsEggs,
                    "Nuts/Seeds" to eatsNutsSeeds
                ),
                selectedPersona = personaType,
                timeStates = mapOf(
                    "time_eat" to mealTime,
                    "time_sleep" to sleepTime,
                    "time_wake" to wakeTime
                )
            )
        }
    }
}

data class QuestionnaireState(
    val foodStates: Map<String, Boolean> = mapOf(
        "Fruits" to false,
        "Vegetables" to false,
        "Grains" to false,
        "Red_Meat" to false,
        "Seafood" to false,
        "Poultry" to false,
        "Fish" to false,
        "Eggs" to false,
        "Nuts/Seeds" to false
    ),
    val selectedPersona: String = "",
    val timeStates: Map<String, String> = mapOf(
        "time_eat" to "",
        "time_sleep" to "",
        "time_wake" to ""
    )
)