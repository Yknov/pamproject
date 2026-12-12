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
import yk.example.pamproject.domain.orders.repository.OrderRepository
import yk.example.pamproject.ui.util.userMessage

class FavoriteDetailViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteDetailUiState())
    val uiState: StateFlow<FavoriteDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<FavoriteDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun load(menuId: String) {
        if (menuId.isBlank()) {
            _uiState.update { it.copy(menu = null, isLoading = false, errorMessage = null) }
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
            favoriteRepository.getFavoriteMenuById(menuId)
                .onSuccess { item ->
                    _uiState.update {
                        it.copy(
                            menu = item,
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

    fun onQuantityChange(value: Int) {
        _uiState.update {
            it.copy(
                quantity = value.coerceIn(1, 99),
                reorderMessage = null,
            )
        }
    }

    fun onNotesChange(value: String) {
        _uiState.update {
            it.copy(
                notes = value,
                reorderMessage = null,
            )
        }
    }

    fun quickReorder() {
        val state = _uiState.value
        val menu = state.menu ?: return
        if (state.isOrdering || menu.id.isBlank()) return
        val orderedQty = state.quantity
        viewModelScope.launch {
            _uiState.update { it.copy(isOrdering = true, reorderMessage = null, errorMessage = null) }
            orderRepository.placeOrder(
                menuId = menu.id,
                quantity = orderedQty,
                notes = state.notes,
            )
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isOrdering = false,
                            quantity = 1,
                            notes = "",
                            reorderMessage = "Pesanan cepat ${orderedQty}× ${menu.name} berhasil dibuat.",
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isOrdering = false,
                            errorMessage = userMessage(error, "Gagal membuat pesanan cepat."),
                        )
                    }
                }
        }
    }

    fun removeFavorite() {
        val menu = _uiState.value.menu ?: return
        if (_uiState.value.isRemoving || menu.id.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRemoving = true, errorMessage = null) }
            favoriteRepository.removeFavorite(menu.id)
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
