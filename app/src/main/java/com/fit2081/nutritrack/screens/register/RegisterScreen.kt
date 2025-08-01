package com.fit2081.nutritrack.screens.register

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.fit2081.nutritrack.R
import com.fit2081.nutritrack.data.patient.PatientViewModel
import com.fit2081.nutritrack.navigation.MainActivityScreen
import com.fit2081.nutritrack.screens.login.DropdownTextFieldWithCSV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RegisterScreenContent(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    registerViewModel: RegisterViewModel
) {
    val context = LocalContext.current

    val selectedId by registerViewModel.selectedId.collectAsStateWithLifecycle()
    val phoneNumber by registerViewModel.phoneNumber.collectAsStateWithLifecycle()
    val name by registerViewModel.name.collectAsStateWithLifecycle()
    val password by registerViewModel.password.collectAsStateWithLifecycle()
    val confirmPassword by registerViewModel.confirmPassword.collectAsStateWithLifecycle()
    val idError by registerViewModel.idError.collectAsStateWithLifecycle()
    val phoneNumberError by registerViewModel.phoneNumberError.collectAsStateWithLifecycle()
    val nameError by registerViewModel.nameError.collectAsStateWithLifecycle()
    val passwordError by registerViewModel.passwordError.collectAsStateWithLifecycle()
    val confirmPasswordError by registerViewModel.confirmPasswordError.collectAsStateWithLifecycle()
    val passwordsMatchError by registerViewModel.passwordsMatchError.collectAsStateWithLifecycle()
    val credentialsMatchError by registerViewModel.credentialsMatchError.collectAsStateWithLifecycle()
    val isUserAlreadyRegistered by registerViewModel.isUserAlreadyRegistered.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colorResource(R.color.white))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Register",
            modifier = Modifier.padding(16.dp),
            color = Color.Black,
            fontSize = 24.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        DropdownTextFieldWithCSV(
            isError = idError,
            isRegister = true,
            patientViewModel = patientViewModel,
            selectedUserID = selectedId,
            onUserSelected = { userId, isRegistered ->
                registerViewModel.updateSelectedId(userId)
                registerViewModel.setIsUserAlreadyRegistered(isRegistered)
            }
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { registerViewModel.updatePhoneNumber(it) },
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp),
            isError = phoneNumberError || credentialsMatchError,
            supportingText = {
                when {
                    phoneNumberError -> Text("Please enter your phone number", color = Color.Red)
                    credentialsMatchError -> Text("Patient ID and phone number don't match", color = Color.Red)
                }
            },
            singleLine = true
        )

        OutlinedTextField(
            value = name,
            onValueChange = { registerViewModel.updateName(it) },
            label = { Text("Full Name") },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp),
            isError = nameError,
            supportingText = {
                if (nameError) {
                    Text("Please enter your name", color = Color.Red)
                }
            },
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = { registerViewModel.updatePassword(it) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp),
            isError = passwordError || passwordsMatchError,
            supportingText = {
                when {
                    passwordError -> Text("Please enter a password", color = Color.Red)
                    passwordsMatchError -> Text("Passwords don't match", color = Color.Red)
                }
            },
            singleLine = true
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { registerViewModel.updateConfirmPassword(it) },
            label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp),
            isError = confirmPasswordError || passwordsMatchError,
            supportingText = {
                when {
                    confirmPasswordError -> Text("Please confirm your password", color = Color.Red)
                    passwordsMatchError -> Text("Passwords don't match", color = Color.Red)
                }
            },
            singleLine = true
        )

        Text(
            text = "This app is only for pre-registered users. Please enter your ID, phone " +
                    "number and password to claim your account.",
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth(0.9f),
            color = Color.Black,
            fontSize = 10.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            textAlign = TextAlign.Left
        )

        Button(
            onClick = {
                if (!registerViewModel.validateFields()) {
                    return@Button
                }

                if (isUserAlreadyRegistered) {
                    Toast.makeText(
                        context,
                        "This user already has an account. Please login instead.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@Button
                }

                if (!registerViewModel.validatePasswordsMatch()) {
                    return@Button
                }

                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val isValid = isValidUser(selectedId, phoneNumber, patientViewModel)

                        if (!isValid) {
                            withContext(Dispatchers.Main) {
                                registerViewModel.setCredentialsMatchError(true)
                            }
                            return@launch
                        }
                        patientViewModel.updatePassword(selectedId, password, name)

                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                context,
                                "Registration successful for user $selectedId",
                                Toast.LENGTH_SHORT
                            ).show()
                            registerViewModel.clearFormData()

                            navController.navigate(MainActivityScreen.LoginScreen.route) {
                                popUpTo(MainActivityScreen.RegisterScreen.route) {
                                    inclusive = true
                                }
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                context,
                                "Registration failed. Please try again.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp)
                .height(50.dp)
        ) {
            Text(text = "Register", fontSize = 18.sp)
        }

        Button(
            onClick = {
                registerViewModel.clearFormData()
                navController.navigate(MainActivityScreen.LoginScreen.route)
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 16.dp)
                .height(50.dp)
        ) {
            Text(text = "Login", fontSize = 18.sp)
        }

        Button(
            onClick = {
                registerViewModel.clearFormData()
                navController.navigate(MainActivityScreen.WelcomeScreen.route)
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text(text = "Back", fontSize = 18.sp)
        }
    }
}

suspend fun isValidUser(
    patientId: String,
    phoneNumber: String,
    patientViewModel: PatientViewModel
): Boolean {
    return try {
        val patient = patientViewModel.getPatientById(patientId)
        patient.phoneNumber == phoneNumber
    } catch (e: Exception) {
        false
    }
}