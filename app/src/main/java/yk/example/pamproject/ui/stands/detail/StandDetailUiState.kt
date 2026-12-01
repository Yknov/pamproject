package yk.example.pamproject.ui.stands.detail

import yk.example.pamproject.domain.stands.model.Stand

data class StandDetailUiState(
    val stand: Stand? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
)
