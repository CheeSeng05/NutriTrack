package com.fit2081.nutritrack.data.patient

import android.content.Context
import android.util.Log
import com.fit2081.nutritrack.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

class PatientRepository(context: Context) {
    private val patientDao = AppDatabase.getDatabase(context).patientDao()

    suspend fun insertPatient(patient: Patient) {
        withContext(Dispatchers.IO) {
            patientDao.insertPatient(patient)
        }
    }

    suspend fun getPatientById(patientId: String): Patient {
        return patientDao.getPatientById(patientId)
    }

    private suspend fun getPatientCount(): Int {
        return patientDao.getPatientCount()
    }

    suspend fun updatePassword(patientId: String, password: String, name: String) {
        withContext(Dispatchers.IO) {
            patientDao.updatePassword(patientId, password, name)
        }
    }

    suspend fun updateCompletedQuestionnaire(patientId: String, completed: Boolean) {
        withContext(Dispatchers.IO) {
            patientDao.updateCompletedQuestionnaire(patientId, completed)
        }
    }

    suspend fun importPatientsFromCSV(inputStream: InputStream):Boolean {
        if (getPatientCount() > 0) {
            Log.d("CSV_IMPORT", "Patients already imported - skipping import")
            return false
        }
        withContext(Dispatchers.IO) {
            val patients = mutableListOf<Patient>()
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                val header = reader.readLine().split(",")
                reader.lineSequence()
                    .map { it.split(",") }
                    .filter { it.size == header.size }
                    .forEach { values ->
                        patients.add(createPatientFromCsv(header, values))
                    }
            }
            patientDao.insertAllPatients(patients)
        }
        return true
    }

    private fun createPatientFromCsv(header: List<String>, values: List<String>): Patient {
        return Patient(
            patientId = getValue(header, values, "User_ID"),
            phoneNumber = getValue(header, values, "PhoneNumber"),
            sex = getValue(header, values, "Sex"),
            heifaTotalScoreMale = getValue(header, values, "HEIFAtotalscoreMale").toDoubleOrNull() ?: 0.0,
            heifaTotalScoreFemale = getValue(header, values, "HEIFAtotalscoreFemale").toDoubleOrNull() ?: 0.0,
            discretionaryHeifaScoreMale = getValue(header, values, "DiscretionaryHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            discretionaryHeifaScoreFemale = getValue(header, values, "DiscretionaryHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            discretionaryServeSize = getValue(header, values, "Discretionaryservesize").toDoubleOrNull() ?: 0.0,
            vegetablesHeifaScoreMale = getValue(header, values, "VegetablesHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            vegetablesHeifaScoreFemale = getValue(header, values, "VegetablesHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            vegetablesWithLegumesAllocatedServeSize = getValue(header, values, "Vegetableswithlegumesallocatedservesize").toDoubleOrNull() ?: 0.0,
            legumesAllocatedVegetables = getValue(header, values, "LegumesallocatedVegetables").toDoubleOrNull() ?: 0.0,
            vegetablesVariationsScore = getValue(header, values, "Vegetablesvariationsscore").toDoubleOrNull() ?: 0.0,
            vegetablesCruciferous = getValue(header, values, "VegetablesCruciferous").toDoubleOrNull() ?: 0.0,
            vegetablesTuberAndBulb = getValue(header, values, "VegetablesTuberandbulb").toDoubleOrNull() ?: 0.0,
            vegetablesOther = getValue(header, values, "VegetablesOther").toDoubleOrNull() ?: 0.0,
            legumes = getValue(header, values, "Legumes").toDoubleOrNull() ?: 0.0,
            vegetablesGreen = getValue(header, values, "VegetablesGreen").toDoubleOrNull() ?: 0.0,
            vegetablesRedAndOrange = getValue(header, values, "VegetablesRedandorange").toDoubleOrNull() ?: 0.0,
            fruitHeifaScoreMale = getValue(header, values, "FruitHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            fruitHeifaScoreFemale = getValue(header, values, "FruitHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            fruitServeSize = getValue(header, values, "Fruitservesize").toDoubleOrNull() ?: 0.0,
            fruitVariationsScore = getValue(header, values, "Fruitvariationsscore").toDoubleOrNull() ?: 0.0,
            fruitPome = getValue(header, values, "FruitPome").toDoubleOrNull() ?: 0.0,
            fruitTropicalAndSubtropical = getValue(header, values, "FruitTropicalandsubtropical").toDoubleOrNull() ?: 0.0,
            fruitBerry = getValue(header, values, "FruitBerry").toDoubleOrNull() ?: 0.0,
            fruitStone = getValue(header, values, "FruitStone").toDoubleOrNull() ?: 0.0,
            fruitCitrus = getValue(header, values, "FruitCitrus").toDoubleOrNull() ?: 0.0,
            fruitOther = getValue(header, values, "FruitOther").toDoubleOrNull() ?: 0.0,
            grainsAndCerealsHeifaScoreMale = getValue(header, values, "GrainsandcerealsHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            grainsAndCerealsHeifaScoreFemale = getValue(header, values, "GrainsandcerealsHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            grainsAndCerealsServeSize = getValue(header, values, "Grainsandcerealsservesize").toDoubleOrNull() ?: 0.0,
            grainsAndCerealsNonWholeGrains = getValue(header, values, "GrainsandcerealsNonwholegrains").toDoubleOrNull() ?: 0.0,
            wholeGrainsHeifaScoreMale = getValue(header, values, "WholegrainsHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            wholeGrainsHeifaScoreFemale = getValue(header, values, "WholegrainsHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            wholeGrainsServeSize = getValue(header, values, "Wholegrainsservesize").toDoubleOrNull() ?: 0.0,
            meatAndAlternativesHeifaScoreMale = getValue(header, values, "MeatandalternativesHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            meatAndAlternativesHeifaScoreFemale = getValue(header, values, "MeatandalternativesHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            meatAndAlternativesWithLegumesAllocatedServeSize = getValue(header, values, "Meatandalternativeswithlegumesallocatedservesize").toDoubleOrNull() ?: 0.0,
            legumesAllocatedMeatAndAlternatives = getValue(header, values, "LegumesallocatedMeatandalternatives").toDoubleOrNull() ?: 0.0,
            dairyAndAlternativesHeifaScoreMale = getValue(header, values, "DairyandalternativesHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            dairyAndAlternativesHeifaScoreFemale = getValue(header, values, "DairyandalternativesHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            dairyAndAlternativesServeSize = getValue(header, values, "Dairyandalternativesservesize").toDoubleOrNull() ?: 0.0,
            sodiumHeifaScoreMale = getValue(header, values, "SodiumHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            sodiumHeifaScoreFemale = getValue(header, values, "SodiumHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            sodiumMgMilligrams = getValue(header, values, "Sodiummgmilligrams").toDoubleOrNull() ?: 0.0,
            alcoholHeifaScoreMale = getValue(header, values, "AlcoholHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            alcoholHeifaScoreFemale = getValue(header, values, "AlcoholHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            alcoholStandardDrinks = getValue(header, values, "Alcoholstandarddrinks").toDoubleOrNull() ?: 0.0,
            waterHeifaScoreMale = getValue(header, values, "WaterHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            waterHeifaScoreFemale = getValue(header, values, "WaterHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            water = getValue(header, values, "Water").toDoubleOrNull() ?: 0.0,
            waterTotalMl = getValue(header, values, "WaterTotalmL").toDoubleOrNull() ?: 0.0,
            beverageTotalMl = getValue(header, values, "BeverageTotalmL").toDoubleOrNull() ?: 0.0,
            sugarHeifaScoreMale = getValue(header, values, "SugarHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            sugarHeifaScoreFemale = getValue(header, values, "SugarHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            sugar = getValue(header, values, "Sugar").toDoubleOrNull() ?: 0.0,
            saturatedFatHeifaScoreMale = getValue(header, values, "SaturatedFatHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            saturatedFatHeifaScoreFemale = getValue(header, values, "SaturatedFatHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            saturatedFat = getValue(header, values, "SaturatedFat").toDoubleOrNull() ?: 0.0,
            unsaturatedFatHeifaScoreMale = getValue(header, values, "UnsaturatedFatHEIFAscoreMale").toDoubleOrNull() ?: 0.0,
            unsaturatedFatHeifaScoreFemale = getValue(header, values, "UnsaturatedFatHEIFAscoreFemale").toDoubleOrNull() ?: 0.0,
            unsaturatedFatServeSize = getValue(header, values, "UnsaturatedFatservesize").toDoubleOrNull() ?: 0.0
        )
    }

    private fun getValue(header: List<String>, values: List<String>, headerName: String): String {
        val index = header.indexOf(headerName)
        return if (index != -1 && index < values.size) values[index].trim() else ""
    }

    fun getAllPatients(): Flow<List<Patient>> = patientDao.getAllPatients()

    fun getAllPatientId(): Flow<List<String>> = patientDao.getAllPatientId()
}