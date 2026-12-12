package yk.example.pamproject.ui.favorites.detail

import yk.example.pamproject.domain.catalog.model.Menu

data class FavoriteDetailUiState(
    val menu: Menu? = null,
    val quantity: Int = 1,
    val notes: String = "",
    val isLoading: Boolean = false,
    val isOrdering: Boolean = false,
    val isRemoving: Boolean = false,
    val reorderMessage: String? = null,
    val errorMessage: String? = null,
)
