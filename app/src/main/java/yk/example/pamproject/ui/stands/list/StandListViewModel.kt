package yk.example.pamproject.ui.stands.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.stands.model.Stand
import yk.example.pamproject.domain.stands.repository.StandRepository
import yk.example.pamproject.ui.util.userMessage

class StandListViewModel(
    private val standRepository: StandRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StandListUiState())
    val uiState: StateFlow<StandListUiState> = _uiState.asStateFlow()

    private var allStands: List<Stand> = emptyList()
    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            standRepository.getStands()
                .onSuccess { stands ->
                    allStands = stands
                    val currentQuery = _uiState.value.query
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            stands = filterStands(allStands, currentQuery),
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = userMessage(error, "Gagal memuat daftar stand."),
                        )
                    }
                }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.update {
            it.copy(
                query = value,
                stands = filterStands(allStands, value),
            )
        }
    }

    private fun filterStands(source: List<Stand>, rawQuery: String): List<Stand> {
        val query = rawQuery.trim()
        if (query.isBlank()) return source
        return source.filter { stand ->
            stand.name.contains(query, ignoreCase = true) ||
                    stand.description.contains(query, ignoreCase = true)
        }
    }
}