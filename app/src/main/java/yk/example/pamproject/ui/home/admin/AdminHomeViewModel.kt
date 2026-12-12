package yk.example.pamproject.ui.home.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.orders.repository.OrderRepository
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.ui.util.userMessage

class AdminHomeViewModel(
    private val catalogRepository: CatalogRepository,
    private val reviewRepository: ReviewRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminHomeUiState())
    val uiState: StateFlow<AdminHomeUiState> = _uiState.asStateFlow()

    fun setDisplayName(name: String) {
        _uiState.update { it.copy(displayName = name) }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val menusResult = catalogRepository.getMenus()
            val reviewsResult = reviewRepository.getReviews()
            val ordersResult = orderRepository.getOrders()
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    menus = menusResult.getOrDefault(emptyList()),
                    reviews = reviewsResult.getOrDefault(emptyList()),
                    orders = ordersResult.getOrDefault(emptyList()),
                    errorMessage = userMessage(
                        listOf(menusResult.exceptionOrNull(), reviewsResult.exceptionOrNull(), ordersResult.exceptionOrNull()),
                        "Gagal memuat data.",
                    ),
                )
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(updatingOrderId = orderId, errorMessage = null) }
            val result = orderRepository.updateOrderStatus(orderId, status)
            if (result.isFailure) {
                _uiState.update {
                    it.copy(
                        updatingOrderId = null,
                        errorMessage = userMessage(listOf(result.exceptionOrNull()), "Gagal memperbarui status pesanan."),
                    )
                }
                return@launch
            }

            val ordersResult = orderRepository.getOrders()
            _uiState.update { state ->
                state.copy(
                    updatingOrderId = null,
                    orders = ordersResult.getOrDefault(state.orders),
                    errorMessage = userMessage(listOf(ordersResult.exceptionOrNull()), "Gagal memuat pesanan terbaru."),
                )
            }
        }
    }
}
