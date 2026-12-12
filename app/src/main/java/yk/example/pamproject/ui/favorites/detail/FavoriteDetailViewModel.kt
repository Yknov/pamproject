package yk.example.pamproject.ui.favorites.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository
import yk.example.pamproject.ui.util.userMessage

/**
 * ViewModel for the favorite menu detail screen, handling detail loading, Quick Re-order,
 * and removal from favorites.
 */
class FavoriteDetailViewModel(
    private val repository: FavoriteRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteDetailUiState())
    val uiState: StateFlow<FavoriteDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<FavoriteDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun load(menuId: String) {
        if (menuId.isBlank()) {
            _uiState.update { it.copy(favorite = null, isLoading = false, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    reorderMessage = null,
                )
            }
            repository.getFavoriteByMenuId(menuId)
                .onSuccess { item ->
                    _uiState.update {
                        it.copy(
                            favorite = item,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = userMessage(error, "Gagal memuat rincian menu favorit."),
                        )
                    }
                }
        }
    }

    fun quickReorder() {
        val favorite = _uiState.value.favorite ?: return
        _uiState.update {
            it.copy(
                reorderMessage = "Pesanan cepat untuk ${favorite.menuName} dari ${favorite.standName} (${favorite.price}) disiapkan. Estimasi siap dalam 10 menit.",
            )
        }
    }

    fun removeFavorite() {
        val favorite = _uiState.value.favorite ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isRemoving = true, errorMessage = null) }
            repository.removeFavorite(favorite.menuId)
                .onSuccess {
                    _uiState.update { it.copy(isRemoving = false) }
                    _effect.send(FavoriteDetailEffect.Removed)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isRemoving = false,
                            errorMessage = userMessage(error, "Gagal menghapus menu dari favorit."),
                        )
                    }
                }
        }
    }
}

sealed interface FavoriteDetailEffect {
    data object Removed : FavoriteDetailEffect
}
