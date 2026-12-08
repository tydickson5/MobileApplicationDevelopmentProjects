package edu.virginia.cs4720.caravyn.Auth.viewModels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.virginia.cs4720.caravyn.Auth.data.AuthApi
import edu.virginia.cs4720.caravyn.Auth.data.AuthRepository
import edu.virginia.cs4720.caravyn.Auth.friendlyAuthError
import edu.virginia.cs4720.caravyn.Auth.validateEmailAndPassword
import edu.virginia.cs4720.caravyn.Data.Local.entities.AppDb
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Profile.data.ProfileRepository
import edu.virginia.cs4720.caravyn.connections.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data object LoggedIn : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val session = SessionManager(app)
    private val db = AppDb.getInstance(app)

    private val authApi = AuthApi.create(session)
    private val profileRepository = ProfileRepository(authApi, db.profileDao())
    private val authRepository = AuthRepository(authApi, profileRepository)

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state


    private var waitingForGoogle = false

    init {
        viewModelScope.launch {
            supabase.auth.sessionStatus.collect { status ->
                //check for return from google login
                if (waitingForGoogle && status is SessionStatus.Authenticated) {
                    waitingForGoogle = false
                    profileRepository.onboard()
                    _state.value = AuthUiState.LoggedIn
                }
            }
        }
    }

    fun signInWithGoogle() {
        waitingForGoogle = true
        _state.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                supabase.auth.signInWith(Google)
            } catch (e: Exception) {
                waitingForGoogle = false
                _state.value = AuthUiState.Error("Couldn't start Google sign-in.")
            }
        }
    }

    fun onAuthenticated() {
        viewModelScope.launch { profileRepository.onboard() }
    }
    fun login(email: String, password: String) {
        validateEmailAndPassword(email, password, checkLength = false)?.let {
            _state.value = AuthUiState.Error(it); return
        }
        launchAuth { authRepository.loginWithEmail(email, password) }
    }

    fun signUp(email: String, password: String) {
        validateEmailAndPassword(email, password, checkLength = true)?.let {
            _state.value = AuthUiState.Error(it); return
        }
        launchAuth { authRepository.signupWithEmail(email, password) }
    }

    fun clearError() {
        if (_state.value is AuthUiState.Error) _state.value = AuthUiState.Idle
    }

    private fun launchAuth(block: suspend () -> Result<Unit>) {
        _state.value = AuthUiState.Loading
        viewModelScope.launch {
            block()
                .onSuccess { _state.value = AuthUiState.LoggedIn }
                .onFailure {
                    Log.e("Auth", "Auth failed", it)
                    _state.value = AuthUiState.Error(friendlyAuthError(it))
                }
        }
    }
}