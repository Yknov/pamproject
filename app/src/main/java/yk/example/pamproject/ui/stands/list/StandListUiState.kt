package yk.example.pamproject.ui.stands.list

import yk.example.pamproject.domain.stands.model.Stand

data class StandListUiState(
    val query: String = "",
    val stands: List<Stand> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
