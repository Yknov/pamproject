package yk.example.pamproject.ui.reviews.list

import yk.example.pamproject.domain.reviews.model.Review

data class ReviewListUiState(
    val menuId: String = "",
    val menuName: String = "",
    val reviews: List<Review> = emptyList(),
    val myReview: Review? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
)
