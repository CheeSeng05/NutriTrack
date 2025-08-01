package com.fit2081.nutritrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.data.patient.PatientViewModel
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.content.edit

// The API key in local.properties will be deleted when I create the zip file,
// apiKey=AIzaSyB0m8WGsajQW4M6nAUlChYUKZz3o40V3Fg
// the key above can be pasted into local.properties to properly run the app

class MainActivity : ComponentActivity() {
    companion object {
        private const val PREFS_NAME = "nutritrack_prefs"
        private const val KEY_FIRST_LOAD = "is_first_load"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AuthManager.initialize(this)
        val patientViewModel: PatientViewModel = ViewModelProvider(
            this, PatientViewModel.PatientsViewModelFactory(this@MainActivity)
        )[PatientViewModel::class.java]
        setContent {
            val isLoading by remember { mutableStateOf(true) }
            var hasNavigated by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                if (!hasNavigated) {
                    try {
                        checkAndImportCSV(patientViewModel)
                        AuthManager.restoreLoginState(patientViewModel)
                        val currentPatient = AuthManager.patientFlow.value
                        if (currentPatient != null) {
                            val patientData = patientViewModel.getPatientById(currentPatient.patientId)

                            val intent = if (patientData.completedQuestionnaire) {
                                Intent(this@MainActivity, HomeActivity::class.java)
                            } else {
                                Intent(this@MainActivity, QuestionnaireActivity::class.java)
                            }
                            hasNavigated = true
                            startActivity(intent)
                            finish()
                        } else {
                            hasNavigated = true
                            navigateToWelcome()
                        }
                    } catch (e: Exception) {
                        AuthManager.logout()
                        hasNavigated = true
                        navigateToWelcome()
                    }
                }
            }
            NutriTrackTheme {
                if (isLoading || !hasNavigated) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }

    private suspend fun checkAndImportCSV(patientViewModel: PatientViewModel) {
        withContext(Dispatchers.IO) {
            val sharedPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            val isFirstLoad = sharedPrefs.getBoolean(KEY_FIRST_LOAD, true)

            if (isFirstLoad) {
                try {
                    val csvStream = assets.open("SampleTestData.csv")
                    val imported = patientViewModel.importPatientsFromCSV(csvStream)

                    if (imported) {
                        sharedPrefs.edit {
                            putBoolean(KEY_FIRST_LOAD, false)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun navigateToWelcome() {
        val intent = Intent(this@MainActivity, WelcomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}