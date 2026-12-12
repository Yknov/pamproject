package yk.example.pamproject.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.auth.model.UserSession
import yk.example.pamproject.domain.auth.repository.AuthRepository
import yk.example.pamproject.ui.util.userMessage

class SessionViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentSession()
                .onSuccess { session ->
                    if (session != null) {
                        _uiState.update { it.copy(session = session) }
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = userMessage(error, "Gagal memulihkan sesi login."))
                    }
                }
            _uiState.update { it.copy(isSessionChecked = true) }
        }
    }

    fun onLoginSuccess(session: UserSession) {
        _uiState.update { it.copy(session = session, errorMessage = null) }
    }

    fun onLogout() {
        _uiState.value = SessionUiState(isSessionChecked = true)
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
