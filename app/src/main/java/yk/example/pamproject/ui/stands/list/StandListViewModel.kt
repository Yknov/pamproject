package yk.example.pamproject.ui.stands.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.data.remote.supabase.RepositoryProvider
import yk.example.pamproject.domain.stands.repository.StandRepository

class StandListViewModel(
    private val standRepository: StandRepository,
) : ViewModel() {

    constructor() : this(RepositoryProvider.standRepository)

    private val _uiState = MutableStateFlow(StandListUiState())
    val uiState: StateFlow<StandListUiState> = _uiState.asStateFlow()

    fun load() {
        fetchStands()
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        fetchStands()
    }

    private fun fetchStands() {
        val query = _uiState.value.query.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            standRepository.getStands()
                .onSuccess { stands ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            stands = stands.filter { stand ->
                                query.isBlank() ||
                                    stand.name.contains(query, ignoreCase = true) ||
                                    stand.description.contains(query, ignoreCase = true)
                            },
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat daftar stand.",
                        )
                    }
                }
        }
    }
}
