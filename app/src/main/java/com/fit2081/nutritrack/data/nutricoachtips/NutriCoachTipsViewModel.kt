package com.fit2081.nutritrack.data.nutricoachtips

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NutriCoachTipsViewModel(context: Context) : ViewModel() {

    private val nutriCoachTipsRepository: NutriCoachTipsRepository =
        NutriCoachTipsRepository(context)

    private val _patientTips = MutableStateFlow<List<NutriCoachTips>>(emptyList())
    val patientTips: StateFlow<List<NutriCoachTips>> = _patientTips.asStateFlow()

    private val _allTips = MutableStateFlow<List<NutriCoachTips>>(emptyList())

    init {
        viewModelScope.launch {
            nutriCoachTipsRepository.allTips.collectLatest { tips ->
                _allTips.value = tips
            }
        }
    }

    fun insertTip(nutriCoachTips: NutriCoachTips) {
        viewModelScope.launch {
            nutriCoachTipsRepository.insert(nutriCoachTips)
            loadTipsForPatient(nutriCoachTips.patientId)
        }
    }
    fun loadTipsForPatient(patientId: String) {
        viewModelScope.launch {
            nutriCoachTipsRepository.getTipsForPatient(patientId).collect { tips ->
                _patientTips.value = tips
            }
        }
    }

    fun deleteTip(tip: NutriCoachTips) {
        viewModelScope.launch {
            nutriCoachTipsRepository.deleteTip(tip)
        }
    }

    class NutriCoachTipsViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NutriCoachTipsViewModel(context) as T
    }
}