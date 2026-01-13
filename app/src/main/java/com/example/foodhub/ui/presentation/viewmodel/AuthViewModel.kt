package com.example.foodhub.ui.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.foodhub.domain.models.UserDomain
import com.example.foodhub.domain.usecases.auth.GetCurrentUserUseCase
import com.example.foodhub.domain.usecases.auth.LoginUseCase
import com.example.foodhub.domain.usecases.auth.LogoutUseCase
import com.example.foodhub.domain.usecases.auth.SignupUseCase
import com.example.foodhub.domain.usecases.auth.UpdateUserUseCase
import com.example.foodhub.domain.util.Result
import com.example.foodhub.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signupUseCase: SignupUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase
) : BaseViewModel() {

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val message: String = "Auth successful") : AuthState()
        data class Error(val message: String) : AuthState()
    }

    sealed class UpdateState {
        object Idle : UpdateState()
        object Loading : UpdateState()
        data class Success(val message: String = "Address updated") : UpdateState()
        data class Error(val message: String) : UpdateState()
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserDomain?>(null)
    val currentUser: StateFlow<UserDomain?> = _currentUser.asStateFlow()

    private val _isUserInitialized = MutableStateFlow(false)
    val isUserInitialized: StateFlow<Boolean> = _isUserInitialized.asStateFlow()

    init {
        refreshUserData()
    }

    fun refreshUserData() {
        viewModelScope.launch {
            _currentUser.value = getCurrentUserUseCase()
            _isUserInitialized.value = true
        }
    }

    fun updateUserAddress(uid: String, newAddress: String) {
        _updateState.value = UpdateState.Loading
        viewModelScope.launch {
            when (val result = updateUserUseCase(uid, newAddress)) {
                is Result.Success -> {
                    // Update local user data
                    _currentUser.update { current ->
                        current?.copy(address = newAddress)
                    }
                    _updateState.value = UpdateState.Success()
                }
                is Result.Error -> {
                    _updateState.value = UpdateState.Error(result.message)
                }
                else -> {}
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = UpdateState.Idle
    }

    fun loginWithEmail(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = loginUseCase(email, password)
            _authState.value = when (result) {
                is Result.Success -> {
                    _currentUser.value = result.data
                    AuthState.Success()
                }
                is Result.Error -> AuthState.Error(result.message)
                else -> AuthState.Idle
            }
        }
    }

    fun signUpWithEmail(name: String, email: String, password: String, address: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = signupUseCase(name, email, password, address)
            _authState.value = when (result) {
                is Result.Success -> {
                    _currentUser.value = result.data
                    AuthState.Success()
                }
                is Result.Error -> AuthState.Error(result.message)
                else -> AuthState.Idle
            }
        }
    }

    fun signOut() {
        logoutUseCase()
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }
}

