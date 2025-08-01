package com.fit2081.nutritrack.data

import android.content.Context
import android.content.SharedPreferences
import com.fit2081.nutritrack.data.patient.PatientViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AuthManager {
    data class PatientInfo(
        val patientId: String,
        val phoneNumber: String,
        val sex: String,
        val name: String,
        val heifaTotalScore: Double,
        val discretionaryHeifaScore: Double,
        val vegetablesHeifaScore: Double,
        val vegetablesWithLegumesAllocatedServeSize: Double,
        val legumesAllocatedVegetables: Double,
        val vegetablesVariationsScore: Double,
        val vegetablesCruciferous: Double,
        val vegetablesTuberAndBulb: Double,
        val vegetablesOther: Double,
        val legumes: Double,
        val vegetablesGreen: Double,
        val vegetablesRedAndOrange: Double,
        val fruitHeifaScore: Double,
        val fruitServeSize: Double,
        val fruitVariationsScore: Double,
        val fruitPome: Double,
        val fruitTropicalAndSubtropical: Double,
        val fruitBerry: Double,
        val fruitStone: Double,
        val fruitCitrus: Double,
        val fruitOther: Double,
        val grainsAndCerealsHeifaScore: Double,
        val grainsAndCerealsServeSize: Double,
        val grainsAndCerealsNonWholeGrains: Double,
        val wholeGrainsHeifaScore: Double,
        val wholeGrainsServeSize: Double,
        val meatAndAlternativesHeifaScore: Double,
        val meatAndAlternativesWithLegumesAllocatedServeSize: Double,
        val legumesAllocatedMeatAndAlternatives: Double,
        val dairyAndAlternativesHeifaScore: Double,
        val dairyAndAlternativesServeSize: Double,
        val sodiumHeifaScore: Double,
        val sodiumMgMilligrams: Double,
        val alcoholHeifaScore: Double,
        val alcoholStandardDrinks: Double,
        val waterHeifaScore: Double,
        val water: Double,
        val waterTotalMl: Double,
        val beverageTotalMl: Double,
        val sugarHeifaScore: Double,
        val sugar: Double,
        val saturatedFatHeifaScore: Double,
        val saturatedFat: Double,
        val unsaturatedFatHeifaScore: Double,
        val unsaturatedFatServeSize: Double
    )

    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_PATIENT_ID = "patient_id"
    private var sharedPreferences: SharedPreferences? = null

    private val _patientFlow = MutableStateFlow<PatientInfo?>(null)
    val patientFlow: StateFlow<PatientInfo?> = _patientFlow.asStateFlow()

    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    suspend fun restoreLoginState(patientViewModel: PatientViewModel) {
        val savedPatientId = sharedPreferences?.getString(KEY_PATIENT_ID, null)

        if (!savedPatientId.isNullOrEmpty()) {
            login(savedPatientId, patientViewModel)
        }
    }

    suspend fun login(patientId: String, patientViewModel: PatientViewModel) {
        val patient = patientViewModel.getPatientById(patientId)
        _patientFlow.value = patient.let {
            PatientInfo(
                patientId = it.patientId,
                phoneNumber = it.phoneNumber,
                sex = it.sex,
                name = it.name.toString(),
                heifaTotalScore = if (it.sex == "Male") it.heifaTotalScoreMale else it.heifaTotalScoreFemale,
                discretionaryHeifaScore = if (it.sex == "Male") it.discretionaryHeifaScoreMale else it.discretionaryHeifaScoreFemale,
                vegetablesHeifaScore = if (it.sex == "Male") it.vegetablesHeifaScoreMale else it.vegetablesHeifaScoreFemale,
                vegetablesWithLegumesAllocatedServeSize = it.vegetablesWithLegumesAllocatedServeSize,
                legumesAllocatedVegetables = it.legumesAllocatedVegetables,
                vegetablesVariationsScore = it.vegetablesVariationsScore,
                vegetablesCruciferous = it.vegetablesCruciferous,
                vegetablesTuberAndBulb = it.vegetablesTuberAndBulb,
                vegetablesOther = it.vegetablesOther,
                legumes = it.legumes,
                vegetablesGreen = it.vegetablesGreen,
                vegetablesRedAndOrange = it.vegetablesRedAndOrange,
                fruitHeifaScore = if (it.sex == "Male") it.fruitHeifaScoreMale else it.fruitHeifaScoreFemale,
                fruitServeSize = it.fruitServeSize,
                fruitVariationsScore = it.fruitVariationsScore,
                fruitPome = it.fruitPome,
                fruitTropicalAndSubtropical = it.fruitTropicalAndSubtropical,
                fruitBerry = it.fruitBerry,
                fruitStone = it.fruitStone,
                fruitCitrus = it.fruitCitrus,
                fruitOther = it.fruitOther,
                grainsAndCerealsHeifaScore = if (it.sex == "Male") it.grainsAndCerealsHeifaScoreMale else it.grainsAndCerealsHeifaScoreFemale,
                grainsAndCerealsServeSize = it.grainsAndCerealsServeSize,
                grainsAndCerealsNonWholeGrains = it.grainsAndCerealsNonWholeGrains,
                wholeGrainsHeifaScore = if (it.sex == "Male") it.wholeGrainsHeifaScoreMale else it.wholeGrainsHeifaScoreFemale,
                wholeGrainsServeSize = it.wholeGrainsServeSize,
                meatAndAlternativesHeifaScore = if (it.sex == "Male") it.meatAndAlternativesHeifaScoreMale else it.meatAndAlternativesHeifaScoreFemale,
                meatAndAlternativesWithLegumesAllocatedServeSize = it.meatAndAlternativesWithLegumesAllocatedServeSize,
                legumesAllocatedMeatAndAlternatives = it.legumesAllocatedMeatAndAlternatives,
                dairyAndAlternativesHeifaScore = if (it.sex == "Male") it.dairyAndAlternativesHeifaScoreMale else it.dairyAndAlternativesHeifaScoreFemale,
                dairyAndAlternativesServeSize = it.dairyAndAlternativesServeSize,
                sodiumHeifaScore = if (it.sex == "Male") it.sodiumHeifaScoreMale else it.sodiumHeifaScoreFemale,
                sodiumMgMilligrams = it.sodiumMgMilligrams,
                alcoholHeifaScore = if (it.sex == "Male") it.alcoholHeifaScoreMale else it.alcoholHeifaScoreFemale,
                alcoholStandardDrinks = it.alcoholStandardDrinks,
                waterHeifaScore = if (it.sex == "Male") it.waterHeifaScoreMale else it.waterHeifaScoreFemale,
                water = it.water,
                waterTotalMl = it.waterTotalMl,
                beverageTotalMl = it.beverageTotalMl,
                sugarHeifaScore = if (it.sex == "Male") it.sugarHeifaScoreMale else it.sugarHeifaScoreFemale,
                sugar = it.sugar,
                saturatedFatHeifaScore = if (it.sex == "Male") it.saturatedFatHeifaScoreMale else it.saturatedFatHeifaScoreFemale,
                saturatedFat = it.saturatedFat,
                unsaturatedFatHeifaScore = if (it.sex == "Male") it.unsaturatedFatHeifaScoreMale else it.unsaturatedFatHeifaScoreFemale,
                unsaturatedFatServeSize = it.unsaturatedFatServeSize
            )
        }
        sharedPreferences?.edit()?.apply {
            putString(KEY_PATIENT_ID, patientId)
            apply()
        }
    }

    private fun clearLoginState() {
        sharedPreferences?.edit()?.apply {
            remove(KEY_PATIENT_ID)
            apply()
        }
    }

    fun logout() {
        _patientFlow.value = null
        clearLoginState()
    }

    fun getPatientId(): String? {
        return _patientFlow.value?.patientId
    }

    val patient: PatientInfo?
        get() = _patientFlow.value
}
