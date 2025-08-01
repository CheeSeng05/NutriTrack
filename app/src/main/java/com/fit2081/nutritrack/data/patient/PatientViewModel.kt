package com.fit2081.nutritrack.data.patient

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.InputStream

class PatientViewModel(context: Context) : ViewModel(){

    private val repository = PatientRepository(context = context)

    private val _allPatients = MutableStateFlow<List<Patient>>(emptyList())
    val allPatient: StateFlow<List<Patient>> = _allPatients.asStateFlow()

    suspend fun insert(patient: Patient) = repository.insertPatient(patient)

    suspend fun getPatientById(patientId: String): Patient {
        return repository.getPatientById(patientId)
    }

    fun updateCompletedQuestionnaire(patientId: String, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCompletedQuestionnaire(patientId, completed)
        }
    }

    private val _allPatientIds = MutableStateFlow<List<String>>(emptyList())
    val allPatientIds: StateFlow<List<String>> = _allPatientIds.asStateFlow()

    fun updatePassword(patientId: String, newPassword: String, name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePassword(patientId, newPassword, name)
        }
    }

    suspend fun importPatientsFromCSV(inputStream: InputStream): Boolean {
        return repository.importPatientsFromCSV(inputStream)
    }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllPatients().collectLatest { patients ->
                _allPatients.value = patients
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllPatientId().collectLatest { ids ->
                _allPatientIds.value = ids
            }
        }
    }


    class PatientsViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PatientViewModel(context) as T
    }
}