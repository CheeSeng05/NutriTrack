package com.fit2081.nutritrack.screens.login

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.data.patient.PatientViewModel
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fit2081.nutritrack.HomeActivity
import com.fit2081.nutritrack.QuestionnaireActivity
import com.fit2081.nutritrack.navigation.MainActivityScreen
import com.fit2081.nutritrack.R
import kotlinx.coroutines.launch

@Composable
fun LoginScreenContent(
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    loginViewModel: LoginViewModel
) {
    val context = LocalContext.current

    val selectedId by loginViewModel.selectedId.collectAsStateWithLifecycle()
    val password by loginViewModel.password.collectAsStateWithLifecycle()
    val idError by loginViewModel.idError.collectAsStateWithLifecycle()
    val passwordError by loginViewModel.passwordError.collectAsStateWithLifecycle()
    val invalidPassword by loginViewModel.invalidPassword.collectAsStateWithLifecycle()
    val userHasNoAccount by loginViewModel.userHasNoAccount.collectAsStateWithLifecycle()

    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colorResource(R.color.white))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Log in",
            modifier = Modifier.padding(16.dp),
            color = Color.Black,
            fontSize = 24.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        DropdownTextFieldWithCSV(
            isError = idError,
            isRegister = false,
            patientViewModel = patientViewModel,
            selectedUserID = selectedId,
            onUserSelected = { userId, hasAccount ->
                loginViewModel.updateSelectedId(userId)
                loginViewModel.setUserHasNoAccount(!hasAccount)
            }
        )

        OutlinedTextField(
            value = password,
            onValueChange = { loginViewModel.updatePassword(it) },
            label = { Text("Enter your password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.Black,
                errorTextColor = Color.Red,
                errorLabelColor = Color.Red
            ),
            isError = passwordError || invalidPassword,
            supportingText = {
                when {
                    passwordError -> Text("Please fill in the password field", color = Color.Red)
                    invalidPassword -> Text("Invalid password", color = Color.Red)
                }
            },
            singleLine = true
        )

        Text(
            text = "This app is only for pre-registered users. Please enter your ID and password or" +
                    " Register to claim your account on your first visit.",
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
                if (!loginViewModel.validateFields()) {
                    return@Button
                }

                if (userHasNoAccount) {
                    loginViewModel.setIdError(true)
                    return@Button
                }

                isLoading = true
                coroutineScope.launch {
                    try {
                        val patient = patientViewModel.getPatientById(selectedId)
                        if (patient.password != password) {
                            loginViewModel.setInvalidPassword(true)
                            isLoading = false
                            return@launch
                        }

                        val hasCompletedQuestionnaire = patient.completedQuestionnaire

                        val intent = if (hasCompletedQuestionnaire) {
                            Intent(context, HomeActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        } else {
                            Intent(context, QuestionnaireActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        }

                        AuthManager.login(selectedId, patientViewModel)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        loginViewModel.setInvalidPassword(true)
                        isLoading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 16.dp)
                .height(50.dp)
        ) {
            Text(text = "Continue", fontSize = 18.sp)
        }

        Button(
            onClick = {
                loginViewModel.clearFormData()
                navController.navigate(MainActivityScreen.RegisterScreen.route) },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 16.dp)
                .height(50.dp)
        ) {
            Text(text = "Register", fontSize = 18.sp)
        }

        Button(
            onClick = {
                loginViewModel.clearFormData()
                navController.popBackStack()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownTextFieldWithCSV(
    isError: Boolean = false,
    isRegister: Boolean = false,
    patientViewModel: PatientViewModel,
    selectedUserID: String = "",
    onUserSelected: (String, Boolean) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val userIDs by patientViewModel.allPatientIds.collectAsState(initial = emptyList())
    var accountStatus by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(selectedUserID) {
        if (selectedUserID.isNotEmpty()) {
            try {
                val patient = patientViewModel.getPatientById(selectedUserID)
                accountStatus = patient.password != null && patient.password!!.isNotEmpty()
                onUserSelected(selectedUserID, accountStatus == true)
            } catch (e: Exception) {
                accountStatus = false
                onUserSelected(selectedUserID, false)
            }
        } else {
            accountStatus = null
            onUserSelected("", false)
        }
    }

    Box(modifier = Modifier.fillMaxWidth(0.9f)) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedUserID,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select User ID") },
                isError = isError ||
                        (isRegister && accountStatus == true) ||
                        (!isRegister && accountStatus == false),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedLabelColor = when {
                        isRegister && accountStatus == true -> Color.Red
                        !isRegister && accountStatus == false -> Color.Red
                        isError -> Color.Red
                        else -> Color.Black
                    },
                    unfocusedLabelColor = when {
                        isRegister && accountStatus == true -> Color.Red
                        !isRegister && accountStatus == false -> Color.Red
                        isError -> Color.Red
                        else -> Color.Black
                    },
                    errorContainerColor = Color.White,
                    errorLabelColor = Color.Red
                ),
                supportingText = {
                    when {
                        isError -> Text("Please select a user ID", color = Color.Red)
                        isRegister && accountStatus == true ->
                            Text("User already has an account", color = Color.Red)
                        !isRegister && accountStatus == false ->
                            Text("User has no account - please register", color = Color.Red)
                    }
                },
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                userIDs.forEach { userID ->
                    DropdownMenuItem(
                        text = { Text(userID) },
                        onClick = {
                            onUserSelected(userID, false)
                            expanded = false
                            accountStatus = null
                        }
                    )
                }
            }
        }
    }
}