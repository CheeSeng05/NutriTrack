package com.fit2081.nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelProvider
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.data.foodintake.FoodIntakeViewModel
import com.fit2081.nutritrack.data.patient.PatientViewModel
import com.fit2081.nutritrack.navigation.QuestionnaireNavigation
import com.fit2081.nutritrack.screens.questionnaire.QuestionnaireViewModel
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme

class QuestionnaireActivity : ComponentActivity() {
    private val viewModel: QuestionnaireViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val foodIntakeViewModel: FoodIntakeViewModel = ViewModelProvider(
                this, FoodIntakeViewModel.FoodIntakeViewModelFactory(this@QuestionnaireActivity)
            )[FoodIntakeViewModel::class.java]
            val patientViewModel: PatientViewModel = ViewModelProvider(
                this, PatientViewModel.PatientsViewModelFactory(this@QuestionnaireActivity)
            )[PatientViewModel::class.java]
            val patientId = AuthManager.getPatientId().toString()

            LaunchedEffect(Unit) {
                foodIntakeViewModel.getFoodIntakeById(patientId)?.let { foodIntake ->
                    viewModel.loadInitialData(
                        eatsFruits = foodIntake.eatsFruits,
                        eatsVegetables = foodIntake.eatsVegetables,
                        eatsGrains = foodIntake.eatsGrains,
                        eatsRedMeat = foodIntake.eatsRedMeat,
                        eatsSeafood = foodIntake.eatsSeafood,
                        eatsPoultry = foodIntake.eatsPoultry,
                        eatsFish = foodIntake.eatsFish,
                        eatsEggs = foodIntake.eatsEggs,
                        eatsNutsSeeds = foodIntake.eatsNutsSeeds,
                        personaType = foodIntake.personaType,
                        mealTime = foodIntake.mealTime,
                        sleepTime = foodIntake.sleepTime,
                        wakeTime = foodIntake.wakeTime
                    )
                }
            }

            NutriTrackTheme {
                QuestionnaireNavigation(
                    selectedID = patientId,
                    viewModel = viewModel,
                    foodIntakeViewModel = foodIntakeViewModel,
                    patientViewModel = patientViewModel
                )
            }
        }
    }
}