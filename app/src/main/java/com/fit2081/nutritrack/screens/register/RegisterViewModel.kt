package com.fit2081.nutritrack.screens.register

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RegisterViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _selectedId = MutableStateFlow(savedStateHandle.get<String>("selectedId") ?: "")
    val selectedId: StateFlow<String> = _selectedId.asStateFlow()

    private val _phoneNumber = MutableStateFlow(savedStateHandle.get<String>("phoneNumber") ?: "")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _name = MutableStateFlow(savedStateHandle.get<String>("name") ?: "")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _password = MutableStateFlow(savedStateHandle.get<String>("password") ?: "")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow(savedStateHandle.get<String>("confirmPassword") ?: "")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _idError = MutableStateFlow(false)
    val idError: StateFlow<Boolean> = _idError.asStateFlow()

    private val _phoneNumberError = MutableStateFlow(false)
    val phoneNumberError: StateFlow<Boolean> = _phoneNumberError.asStateFlow()

    private val _nameError = MutableStateFlow(false)
    val nameError: StateFlow<Boolean> = _nameError.asStateFlow()

    private val _passwordError = MutableStateFlow(false)
    val passwordError: StateFlow<Boolean> = _passwordError.asStateFlow()

    private val _confirmPasswordError = MutableStateFlow(false)
    val confirmPasswordError: StateFlow<Boolean> = _confirmPasswordError.asStateFlow()

    private val _passwordsMatchError = MutableStateFlow(false)
    val passwordsMatchError: StateFlow<Boolean> = _passwordsMatchError.asStateFlow()

    private val _credentialsMatchError = MutableStateFlow(false)
    val credentialsMatchError: StateFlow<Boolean> = _credentialsMatchError.asStateFlow()

    private val _isUserAlreadyRegistered = MutableStateFlow(false)
    val isUserAlreadyRegistered: StateFlow<Boolean> = _isUserAlreadyRegistered.asStateFlow()

    fun updateSelectedId(id: String) {
        _selectedId.value = id
        savedStateHandle["selectedId"] = id
        _idError.value = false
    }

    fun updatePhoneNumber(phone: String) {
        if (phone.all { char -> char.isDigit() || char.isWhitespace() || phone.isEmpty() }) {
            _phoneNumber.value = phone
            savedStateHandle["phoneNumber"] = phone
            _phoneNumberError.value = false
            _credentialsMatchError.value = false
        }
    }

    fun updateName(newName: String) {
        _name.value = newName
        savedStateHandle["name"] = newName
        _nameError.value = false
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
        savedStateHandle["password"] = newPassword
        _passwordError.value = false
        _passwordsMatchError.value = false
    }

    fun updateConfirmPassword(confirmPass: String) {
        _confirmPassword.value = confirmPass
        savedStateHandle["confirmPassword"] = confirmPass
        _confirmPasswordError.value = false
        _passwordsMatchError.value = false
    }

    fun setCredentialsMatchError(hasError: Boolean) {
        _credentialsMatchError.value = hasError
    }

    fun setIsUserAlreadyRegistered(isRegistered: Boolean) {
        _isUserAlreadyRegistered.value = isRegistered
    }

    fun validateFields(): Boolean {
        val isIdEmpty = _selectedId.value.isEmpty()
        val isNameEmpty = _name.value.isEmpty()
        val isPhoneEmpty = _phoneNumber.value.isEmpty()
        val isPasswordEmpty = _password.value.isEmpty()
        val isConfirmPasswordEmpty = _confirmPassword.value.isEmpty()

        _idError.value = isIdEmpty
        _nameError.value = isNameEmpty
        _phoneNumberError.value = isPhoneEmpty
        _passwordError.value = isPasswordEmpty
        _confirmPasswordError.value = isConfirmPasswordEmpty
        _credentialsMatchError.value = false
        _passwordsMatchError.value = false

        return !isIdEmpty && !isNameEmpty && !isPhoneEmpty && !isPasswordEmpty && !isConfirmPasswordEmpty
    }

    fun validatePasswordsMatch(): Boolean {
        val passwordsMatch = _password.value == _confirmPassword.value
        _passwordsMatchError.value = !passwordsMatch
        return passwordsMatch
    }

    private fun clearAllErrors() {
        _idError.value = false
        _phoneNumberError.value = false
        _nameError.value = false
        _passwordError.value = false
        _confirmPasswordError.value = false
        _passwordsMatchError.value = false
        _credentialsMatchError.value = false
        _isUserAlreadyRegistered.value = false
    }

    // Clear form data and saved state
    fun clearFormData() {
        _selectedId.value = ""
        _phoneNumber.value = ""
        _name.value = ""
        _password.value = ""
        _confirmPassword.value = ""

        savedStateHandle["selectedId"] = ""
        savedStateHandle["phoneNumber"] = ""
        savedStateHandle["name"] = ""
        savedStateHandle["password"] = ""
        savedStateHandle["confirmPassword"] = ""

        clearAllErrors()
    }
}