package com.example.tracker.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tracker.data.model.User
import com.example.tracker.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    private val _userDetails = MutableStateFlow<User?>(null)
    val userDetails = _userDetails.asStateFlow()

    private val _updateStatus = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val updateStatus = _updateStatus.asStateFlow()

    private fun isValidEmail(email: String, role: String): Boolean {
        return if (role == "student") {
            val studentRegex = "^[0-9]{7}@student\\.ruet\\.ac\\.bd$".toRegex()
            studentRegex.matches(email)
        } else {
            val driverRegex = "^[a-zA-Z0-9.]+\\.ruet@gmail\\.com$".toRegex()
            driverRegex.matches(email)
        }
    }

    fun signUp(user: User, password: String) {
        if (!isValidEmail(user.email, user.role)) {
            val errorMsg = if (user.role == "student")
                "Student email must be: 7digitRoll@student.ruet.ac.bd"
            else
                "Driver email must be: name.ruet@gmail.com"
            _authState.value = AuthState.Error(errorMsg)
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signUp(user, password)
            if (result.isSuccess) {
                fetchUserDetails()
                _authState.value = AuthState.Authenticated
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun login(email: String, password: String, expectedRole: String) {
        if (!isValidEmail(email, expectedRole)) {
            val errorMsg = if (expectedRole == "student")
                "Invalid format. Student email: 7digitRoll@student.ruet.ac.bd"
            else
                "Invalid format. Driver email: name.ruet@gmail.com"
            _authState.value = AuthState.Error(errorMsg)
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.login(email, password)
            if (result.isSuccess) {
                val detailsResult = repository.getUserDetails()
                val user = detailsResult.getOrNull()
                if (user != null && user.role == expectedRole) {
                    _userDetails.value = user
                    _authState.value = AuthState.Authenticated
                } else {
                    repository.logout()
                    val roleName = if (user?.role == "driver") "Driver" else "Student"
                    _authState.value = AuthState.Error("This account is registered as a $roleName. Please use the correct login option.")
                }
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun signInWithGoogle(idToken: String, role: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signInWithGoogle(idToken, role)
            if (result.isSuccess) {
                val detailsResult = repository.getUserDetails()
                val user = detailsResult.getOrNull()
                if (user != null && user.role == role) {
                    _userDetails.value = user
                    _authState.value = AuthState.Authenticated
                } else {
                    repository.logout()
                    val roleName = if (user?.role == "driver") "Driver" else "Student"
                    _authState.value = AuthState.Error("This Google account is registered as a $roleName. Please use the correct login option.")
                }
            } else {
                _authState.value = AuthState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun fetchUserDetails() {
        viewModelScope.launch {
            val result = repository.getUserDetails()
            if (result.isSuccess) {
                _userDetails.value = result.getOrNull()
            }
        }
    }

    fun updateUserDetails(user: User) {
        viewModelScope.launch {
            _updateStatus.value = UpdateStatus.Loading
            val result = repository.updateUserDetails(user)
            if (result.isSuccess) {
                _userDetails.value = user
                _updateStatus.value = UpdateStatus.Success("Profile updated successfully")
            } else {
                _updateStatus.value = UpdateStatus.Error(result.exceptionOrNull()?.message ?: "Update failed")
            }
        }
    }

    fun updatePassword(newPassword: String) {
        viewModelScope.launch {
            _updateStatus.value = UpdateStatus.Loading
            val result = repository.updatePassword(newPassword)
            if (result.isSuccess) {
                _updateStatus.value = UpdateStatus.Success("Password changed successfully")
            } else {
                _updateStatus.value = UpdateStatus.Error(result.exceptionOrNull()?.message ?: "Password change failed")
            }
        }
    }

    fun logout() {
        repository.logout()
        _authState.value = AuthState.Idle
        _userDetails.value = null
    }

    fun resetState() {
        _authState.value = AuthState.Idle
        _updateStatus.value = UpdateStatus.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Authenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class UpdateStatus {
    object Idle : UpdateStatus()
    object Loading : UpdateStatus()
    data class Success(val message: String) : UpdateStatus()
    data class Error(val message: String) : UpdateStatus()
}
