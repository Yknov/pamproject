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
import yk.example.pamproject.domain.stands.repository.StandRepository
import yk.example.pamproject.ui.util.userMessage

class StandDetailViewModel(
    private val standRepository: StandRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StandDetailUiState())
    val uiState: StateFlow<StandDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<StandDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun load(standId: String) {
        if (standId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "ID stand tidak valid.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            standRepository.getStands()
                .onSuccess { stands ->
                    val found = stands.firstOrNull { stand -> stand.id == standId }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            stand = found,
                            errorMessage = if (found == null) "Data stand tidak ditemukan." else null,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = userMessage(error, "Gagal memuat stand."),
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
                            errorMessage = userMessage(error, "Gagal menghapus stand."),
                        )
                    }
                }
        }
    }
}

sealed interface StandDetailEffect {
    data object Deleted : StandDetailEffect
}