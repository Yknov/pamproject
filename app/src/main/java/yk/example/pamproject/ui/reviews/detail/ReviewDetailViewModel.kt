package yk.example.pamproject.ui.reviews.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.ui.util.userMessage

class ReviewDetailViewModel(
    private val reviewRepository: ReviewRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewDetailUiState())
    val uiState: StateFlow<ReviewDetailUiState> = _uiState.asStateFlow()

    private var loadedReviewId: String? = null

    fun load(reviewId: String, menuId: String = "") {
        if (reviewId.isBlank() || loadedReviewId == reviewId) return
        loadedReviewId = reviewId
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    reviewId = reviewId,
                    menuId = menuId,
                )
            }
            val reviewResult = reviewRepository.getReviewById(reviewId)
            val myReviewResult = if (menuId.isBlank()) {
                Result.success(null)
            } else {
                reviewRepository.getMyReview(menuId)
            }
            val review = reviewResult.getOrNull()
            val myReview = myReviewResult.getOrNull()
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    review = review,
                    isMine = review != null && review.id == myReview?.id,
                    errorMessage = userMessage(
                        listOf(reviewResult.exceptionOrNull(), myReviewResult.exceptionOrNull()),
                        "Gagal memuat ulasan.",
                    ),
                )
            }
        }
    }
}
