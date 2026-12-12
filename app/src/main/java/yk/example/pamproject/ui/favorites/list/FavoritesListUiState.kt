package yk.example.pamproject.ui.favorites.list

import yk.example.pamproject.domain.catalog.model.Menu

data class FavoritesListUiState(
    val menus: List<Menu> = emptyList(),
    val selectedCategory: String = "Semua",
    val isLoading: Boolean = false,
    val removingMenuId: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
) {
    val categories: List<String> = listOf("Semua", "Makanan", "Minuman")

    val filteredMenus: List<Menu>
        get() = menus.filter { menu ->
            selectedCategory == "Semua" ||
                menu.category.equals(selectedCategory, ignoreCase = true)
        }
}
