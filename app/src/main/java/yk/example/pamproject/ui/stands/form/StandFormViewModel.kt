package yk.example.pamproject.ui.stands.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.stands.model.Stand
import yk.example.pamproject.domain.stands.repository.StandRepository
import yk.example.pamproject.ui.util.userMessage

class StandFormViewModel(
    private val standRepository: StandRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StandFormUiState())
    val uiState: StateFlow<StandFormUiState> = _uiState.asStateFlow()

    private val _effect = Channel<StandFormEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var initializedKey: String? = null

    fun initialize(standId: String) {
        val key = standId.ifBlank { "new" }
        if (initializedKey == key) return
        initializedKey = key

        if (standId.isBlank()) {
            _uiState.value = StandFormUiState()
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isEditing = true, errorMessage = null) }
            standRepository.getStands()
                .onSuccess { stands ->
                    val stand = stands.firstOrNull { it.id == standId }
                    if (stand == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isEditing = true,
                                errorMessage = "Data stand yang akan diedit tidak ditemukan.",
                            )
                        }
                        return@onSuccess
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isEditing = true,
                            standId = stand.id,
                            name = stand.name,
                            description = stand.description,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isEditing = true,
                            errorMessage = userMessage(error, "Gagal memuat stand."),
                        )
                    }
                }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val name = state.name.trim()
            val conflict = standRepository.getByName(name).getOrNull()
            if (conflict != null && conflict.id != state.standId) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Nama stand \"$name\" sudah digunakan.",
                    )
                }
                return@launch
            }
            standRepository.saveStand(
                Stand(
                    id = state.standId,
                    name = name,
                    description = state.description.trim(),
                ),
            ).onSuccess {
                _uiState.update { it.copy(isSaving = false) }
                _effect.send(StandFormEffect.Saved)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = userMessage(error, "Gagal menyimpan stand."),
                    )
                }
            }
        }
    }
}

sealed interface StandFormEffect {
    data object Saved : StandFormEffect
}