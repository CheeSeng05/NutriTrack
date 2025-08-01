package com.fit2081.nutritrack.data.patient

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Insert
    suspend fun insertPatient(patient: Patient)

    @Query("SELECT * FROM patient")
    fun getAllPatients(): Flow<List<Patient>>

    @Query("SELECT * FROM patient WHERE patientId = :patientId")
    suspend fun getPatientById(patientId: String): Patient

    @Query("SELECT COUNT(*) FROM Patient")
    suspend fun getPatientCount(): Int

    @Insert
    suspend fun insertAllPatients(patients: List<Patient>)

    @Query("UPDATE patient SET password = :password , name = :name WHERE patientId = :patientId")
    suspend fun updatePassword(patientId: String, password: String, name: String)

    @Query("SELECT patientId FROM patient")
    fun getAllPatientId(): Flow<List<String>>

    @Query("UPDATE patient SET completedQuestionnaire = :completed WHERE patientId = :patientId")
    suspend fun updateCompletedQuestionnaire(patientId: String, completed: Boolean)
}