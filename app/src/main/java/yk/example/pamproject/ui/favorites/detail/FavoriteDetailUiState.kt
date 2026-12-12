package yk.example.pamproject.ui.favorites.detail

import yk.example.pamproject.domain.favorites.model.FavoriteMenu

data class FavoriteDetailUiState(
    val favorite: FavoriteMenu? = null,
    val isLoading: Boolean = false,
    val isRemoving: Boolean = false,
    val reorderMessage: String? = null,
    val errorMessage: String? = null,
)
