package yk.example.pamproject.ui.favorites.list

import yk.example.pamproject.domain.favorites.model.FavoriteMenu

data class FavoriteListUiState(
    val favorites: List<FavoriteMenu> = emptyList(),
    val selectedCategory: String = "Semua",
    val isLoading: Boolean = false,
    val removingMenuId: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
) {
    val categories: List<String> = listOf("Semua", "Makanan", "Minuman")

    val filteredFavorites: List<FavoriteMenu>
        get() = favorites.filter { item ->
            selectedCategory == "Semua" ||
                item.category.equals(selectedCategory, ignoreCase = true)
        }
}
