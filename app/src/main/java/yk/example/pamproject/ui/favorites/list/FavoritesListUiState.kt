package yk.example.pamproject.ui.favorites.list

import yk.example.pamproject.domain.catalog.model.Menu

data class FavoritesListUiState(
    val menus: List<Menu> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
