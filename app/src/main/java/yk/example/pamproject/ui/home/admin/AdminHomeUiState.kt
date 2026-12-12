package yk.example.pamproject.ui.home.admin

import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.orders.model.OrderSummary
import yk.example.pamproject.domain.reviews.model.Review

data class AdminHomeUiState(
    val displayName: String = "",
    val menus: List<Menu> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val orders: List<OrderSummary> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val updatingOrderId: String? = null,
) {
    val menuCount: Int get() = menus.size
    val reviewCount: Int get() = reviews.size
    val orderCount: Int get() = orders.size
}
