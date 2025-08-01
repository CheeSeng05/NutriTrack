package com.fit2081.nutritrack.screens.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _selectedId = MutableStateFlow(savedStateHandle.get<String>("selectedId") ?: "")
    val selectedId: StateFlow<String> = _selectedId.asStateFlow()

    private val _password = MutableStateFlow(savedStateHandle.get<String>("password") ?: "")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _idError = MutableStateFlow(false)
    val idError: StateFlow<Boolean> = _idError.asStateFlow()

    private val _passwordError = MutableStateFlow(false)
    val passwordError: StateFlow<Boolean> = _passwordError.asStateFlow()

    private val _invalidPassword = MutableStateFlow(false)
    val invalidPassword: StateFlow<Boolean> = _invalidPassword.asStateFlow()

    private val _userHasNoAccount = MutableStateFlow(false)
    val userHasNoAccount: StateFlow<Boolean> = _userHasNoAccount.asStateFlow()

    fun updateSelectedId(id: String) {
        _selectedId.value = id
        savedStateHandle["selectedId"] = id
        _idError.value = false
        clearErrors()
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
        savedStateHandle["password"] = newPassword
        _passwordError.value = newPassword.isBlank()
        _invalidPassword.value = false
    }

    fun setIdError(hasError: Boolean) {
        _idError.value = hasError
    }

    fun setInvalidPassword(isInvalid: Boolean) {
        _invalidPassword.value = isInvalid
    }

    fun setUserHasNoAccount(hasNoAccount: Boolean) {
        _userHasNoAccount.value = hasNoAccount
    }

    fun validateFields(): Boolean {
        val isIdEmpty = _selectedId.value.isEmpty()
        val isPasswordEmpty = _password.value.isEmpty()

        _idError.value = isIdEmpty
        _passwordError.value = isPasswordEmpty

        return !isIdEmpty && !isPasswordEmpty
    }

    private fun clearErrors() {
        _invalidPassword.value = false
        _userHasNoAccount.value = false
    }

    private fun clearAllErrors() {
        _idError.value = false
        _passwordError.value = false
        _invalidPassword.value = false
        _userHasNoAccount.value = false
    }

    fun clearFormData() {
        _selectedId.value = ""
        _password.value = ""
        savedStateHandle["selectedId"] = ""
        savedStateHandle["password"] = ""
        clearAllErrors()
    }
}