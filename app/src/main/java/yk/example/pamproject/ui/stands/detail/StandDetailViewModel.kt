package yk.example.pamproject.ui.stands.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.data.remote.supabase.RepositoryProvider
import yk.example.pamproject.domain.stands.repository.StandRepository

class StandDetailViewModel(
    private val standRepository: StandRepository,
) : ViewModel() {

    constructor() : this(RepositoryProvider.standRepository)

    private val _uiState = MutableStateFlow(StandDetailUiState())
    val uiState: StateFlow<StandDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<StandDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadedId: String? = null

    fun load(standId: String) {
        if (standId.isBlank() || loadedId == standId) return
        loadedId = standId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            standRepository.getStands()
                .onSuccess { stands ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            stand = stands.firstOrNull { stand -> stand.id == standId },
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat stand.",
                        )
                    }
                }
        }
    }

    fun deleteStand() {
        val stand = _uiState.value.stand ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            standRepository.deleteStand(stand.id)
                .onSuccess {
                    _uiState.update { it.copy(isDeleting = false) }
                    _effect.send(StandDetailEffect.Deleted)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessage = error.message ?: "Gagal menghapus stand.",
                        )
                    }
                }
        }
    }
}

sealed interface StandDetailEffect {
    data object Deleted : StandDetailEffect
}
