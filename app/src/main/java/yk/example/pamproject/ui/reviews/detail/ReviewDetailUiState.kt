package yk.example.pamproject.ui.reviews.detail

import yk.example.pamproject.domain.reviews.model.Review

data class ReviewDetailUiState(
    val reviewId: String = "",
    val menuId: String = "",
    val review: Review? = null,
    val isMine: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
