package yk.example.pamproject.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.data.remote.supabase.RepositoryProvider
import yk.example.pamproject.domain.auth.model.UserSession
import yk.example.pamproject.domain.auth.repository.AuthRepository

class SessionViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    constructor() : this(RepositoryProvider.authRepository)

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
            _uiState.update { it.copy(isSessionChecked = true) }
        }
    }

    fun onLoginSuccess(session: UserSession) {
        _uiState.update { it.copy(session = session) }
    }

    fun onLogout() {
        _uiState.value = SessionUiState(isSessionChecked = true)
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun selectItem(name: String) {
        _uiState.update { it.copy(selectedItem = name) }
    }

    fun clearSelectedItem() {
        _uiState.update { it.copy(selectedItem = "") }
    }

    fun setCatalogEditing(editing: Boolean) {
        _uiState.update { it.copy(isEditingCatalog = editing) }
    }
}
