package yk.example.pamproject.ui.catalog.detail

import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.reviews.model.Review

data class CatalogDetailUiState(
    val menu: Menu? = null,
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val isFavorite: Boolean = false,
    val isFavoriteBusy: Boolean = false,
    val errorMessage: String? = null,
    val orderQuantity: Int = 1,
    val orderNotes: String = "",
    val isPlacingOrder: Boolean = false,
    val orderMessage: String? = null,
) {
    val averageRating: Double
        get() = if (reviews.isEmpty()) 0.0 else reviews.map { it.stars }.average()
}
