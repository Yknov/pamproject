package yk.example.pamproject.ui.reviews.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.ui.util.userMessage

class ReviewListViewModel(
    private val reviewRepository: ReviewRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewListUiState())
    val uiState: StateFlow<ReviewListUiState> = _uiState.asStateFlow()

    private var loadedMenuId: String? = null

    fun load(menuId: String, menuName: String = "") {
        loadedMenuId = menuId
        fetch(menuId, menuName)
    }

    fun refresh() {
        val menuId = loadedMenuId ?: _uiState.value.menuId
        fetch(menuId, _uiState.value.menuName)
    }

    private fun fetch(menuId: String, menuName: String = "") {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    menuId = menuId,
                    menuName = menuName,
                )
            }
            val reviewsResult = reviewRepository.getReviews(menuId)
            val myReviewResult = if (menuId.isBlank()) {
                Result.success(null)
            } else {
                reviewRepository.getMyReview(menuId)
            }
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    reviews = reviewsResult.getOrDefault(emptyList()),
                    myReview = myReviewResult.getOrNull(),
                    errorMessage = userMessage(
                        listOf(reviewsResult.exceptionOrNull(), myReviewResult.exceptionOrNull()),
                        "Gagal memuat ulasan.",
                    ),
                )
            }
        }
    }

    fun deleteReview() {
        val reviewId = _uiState.value.myReview?.id ?: return
        val menuId = _uiState.value.menuId
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            reviewRepository.deleteReview(reviewId)
                .onSuccess {
                    val reviewsResult = reviewRepository.getReviews(menuId)
                    _uiState.update { state ->
                        state.copy(
                            isDeleting = false,
                            myReview = null,
                            reviews = reviewsResult.getOrDefault(emptyList()),
                            errorMessage = userMessage(
                                listOf(reviewsResult.exceptionOrNull()),
                                "Gagal memuat ulasan.",
                            ),
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessage = userMessage(error, "Gagal menghapus ulasan."),
                        )
                    }
                }
        }
    }
}
