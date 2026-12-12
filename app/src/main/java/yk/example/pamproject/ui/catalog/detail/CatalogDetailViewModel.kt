package yk.example.pamproject.ui.catalog.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository
import yk.example.pamproject.domain.orders.repository.OrderRepository
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.ui.util.userMessage

class CatalogDetailViewModel(
    private val catalogRepository: CatalogRepository,
    private val reviewRepository: ReviewRepository,
    private val favoriteRepository: FavoriteRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogDetailUiState())
    val uiState: StateFlow<CatalogDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<CatalogDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadedMenuName: String? = null

    fun load(menuName: String) {
        if (menuName.isBlank()) return
        loadedMenuName = menuName
        fetch(menuName)
    }

    fun refresh() {
        loadedMenuName?.let { fetch(it) }
    }

    private fun fetch(menuName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val menuResult = catalogRepository.getMenuByName(menuName)
            val menu = menuResult.getOrNull()
            val reviewsResult = reviewRepository.getReviews(menu?.id.orEmpty())
            val favoriteResult = if (menu != null && menu.id.isNotBlank()) {
                favoriteRepository.isFavorite(menu.id)
            } else {
                Result.success(false)
            }
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    menu = menu,
                    reviews = reviewsResult.getOrDefault(emptyList()),
                    isFavorite = favoriteResult.getOrDefault(false),
                    errorMessage = userMessage(
                        listOf(menuResult.exceptionOrNull(), reviewsResult.exceptionOrNull(), favoriteResult.exceptionOrNull()),
                        "Gagal memuat data.",
                    ),
                )
            }
        }
    }

    fun toggleFavorite() {
        val menu = _uiState.value.menu ?: return
        val menuId = menu.id
        if (menuId.isBlank() || _uiState.value.isFavoriteBusy) return
        val targetValue = !_uiState.value.isFavorite
        viewModelScope.launch {
            _uiState.update { it.copy(isFavoriteBusy = true, errorMessage = null) }
            val result = if (targetValue) {
                favoriteRepository.addFavorite(menuId)
            } else {
                favoriteRepository.removeFavorite(menuId)
            }
            result.onSuccess {
                _uiState.update { it.copy(isFavoriteBusy = false, isFavorite = targetValue) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isFavoriteBusy = false,
                        errorMessage = userMessage(error, "Gagal memperbarui favorit."),
                    )
                }
            }
        }
    }

    fun onOrderQuantityChange(value: Int) {
        _uiState.update { it.copy(orderQuantity = value.coerceIn(1, 99), orderMessage = null) }
    }

    fun onOrderNotesChange(value: String) {
        _uiState.update { it.copy(orderNotes = value, orderMessage = null) }
    }

    fun placeOrder() {
        val menu = _uiState.value.menu ?: return
        val state = _uiState.value
        if (state.isPlacingOrder) return
        viewModelScope.launch {
            _uiState.update { it.copy(isPlacingOrder = true, orderMessage = null, errorMessage = null) }
            orderRepository.placeOrder(
                menuId = menu.id,
                quantity = state.orderQuantity,
                notes = state.orderNotes,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isPlacingOrder = false,
                        orderQuantity = 1,
                        orderNotes = "",
                        orderMessage = "Pesanan berhasil dibuat.",
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isPlacingOrder = false,
                        errorMessage = userMessage(error, "Gagal membuat pesanan."),
                    )
                }
            }
        }
    }

    fun consumeOrderMessage() {
        _uiState.update { it.copy(orderMessage = null) }
    }

    fun deleteMenu() {
        val menu = _uiState.value.menu ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            catalogRepository.deleteMenu(menu.id)
                .onSuccess {
                    _uiState.update { it.copy(isDeleting = false) }
                    _effect.send(CatalogDetailEffect.Deleted)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessage = userMessage(error, "Gagal menghapus menu."),
                        )
                    }
                }
        }
    }
}

sealed interface CatalogDetailEffect {
    data object Deleted : CatalogDetailEffect
}
