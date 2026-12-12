package yk.example.pamproject.ui.favorites.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository
import yk.example.pamproject.ui.util.userMessage

class FavoritesListViewModel(
    private val favoriteRepository: FavoriteRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesListUiState())
    val uiState: StateFlow<FavoritesListUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            favoriteRepository.getFavoriteMenus()
                .onSuccess { menus ->
                    _uiState.update {
                        it.copy(isLoading = false, menus = menus, errorMessage = null)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = userMessage(error, "Gagal memuat menu favorit."),
                        )
                    }
                }
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun removeFavorite(menuId: String, menuName: String) {
        if (menuId.isBlank()) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    removingMenuId = menuId,
                    statusMessage = null,
                    errorMessage = null,
                )
            }
            favoriteRepository.removeFavorite(menuId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            menus = state.menus.filterNot { it.id == menuId },
                            removingMenuId = null,
                            statusMessage = "$menuName dihapus dari daftar favorit.",
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            removingMenuId = null,
                            errorMessage = userMessage(error, "Gagal menghapus menu favorit."),
                        )
                    }
                }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
