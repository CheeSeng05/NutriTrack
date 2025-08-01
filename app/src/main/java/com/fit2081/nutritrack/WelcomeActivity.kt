package com.fit2081.nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import com.fit2081.nutritrack.data.patient.PatientViewModel
import com.fit2081.nutritrack.navigation.MainNavigation
import com.fit2081.nutritrack.screens.login.LoginViewModel
import com.fit2081.nutritrack.screens.register.RegisterViewModel
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme

class WelcomeActivity : ComponentActivity() {
    private val loginViewModel: LoginViewModel by viewModels()
    private val registerViewModel: RegisterViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val patientViewModel: PatientViewModel = ViewModelProvider(
                this, PatientViewModel.PatientsViewModelFactory(this@WelcomeActivity)
            )[PatientViewModel::class.java]

            NutriTrackTheme {
                MainNavigation(patientViewModel = patientViewModel,
                registerViewModel = registerViewModel,
                loginViewModel = loginViewModel)
            }
        }
    }
}