package yk.example.pamproject.ui.reviews.form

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
import yk.example.pamproject.domain.reviews.model.Review
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.ui.util.userMessage

class ReviewFormViewModel(
    private val reviewRepository: ReviewRepository,
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewFormUiState())
    val uiState: StateFlow<ReviewFormUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ReviewFormEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var initialized = false
    private var menuIdsByName: Map<String, String> = emptyMap()

    fun initialize(menuId: String, reviewId: String) {
        if (initialized) return
        initialized = true
        val editingId = reviewId.takeIf { it.isNotBlank() }
        _uiState.update {
            it.copy(
                menuId = menuId,
                reviewId = editingId,
                isMenuFixed = menuId.isNotBlank(),
            )
        }
        viewModelScope.launch {
            catalogRepository.getMenus()
                .onSuccess { menus ->
                    menuIdsByName = menus.associate { menu -> menu.name to menu.id }
                    _uiState.update { state ->
                        state.copy(
                            menuOptions = menus.map { menu -> menu.name },
                            menuLoadError = null,
                            dish = state.dish.takeIf { it.isNotBlank() }
                                ?: menus.firstOrNull { it.id == menuId }?.name.orEmpty(),
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(menuLoadError = userMessage(error, "Gagal memuat daftar menu."))
                    }
                }

            if (editingId != null && menuId.isNotBlank()) {
                reviewRepository.getMyReview(menuId)
                    .onSuccess { review ->
                        if (review != null && review.id == editingId) {
                            _uiState.update {
                                it.copy(
                                    dish = review.dish,
                                    menuId = review.menuId.takeIf { it.isNotBlank() } ?: it.menuId,
                                    rating = review.stars,
                                    comment = review.comment,
                                    errorMessage = null,
                                )
                            }
                        } else {
                            _uiState.update { it.copy(errorMessage = "Ulasan tidak ditemukan.") }
                        }
                    }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(errorMessage = userMessage(error, "Gagal memuat ulasan."))
                        }
                    }
            }
        }
    }

    fun onDishChange(value: String) {
        if (_uiState.value.isMenuFixed) return
        _uiState.update {
            it.copy(
                dish = value,
                menuId = menuIdsByName[value].orEmpty(),
            )
        }
    }

    fun onRatingChange(value: Int) {
        _uiState.update { it.copy(rating = value) }
    }

    fun onCommentChange(value: String) {
        _uiState.update { it.copy(comment = value) }
    }

    fun onSubmitClick() {
        val state = _uiState.value
        if (!state.canSubmit) return
        val editing = state.reviewId != null
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val review = Review(
                id = state.reviewId.orEmpty(),
                menuId = state.menuId,
                dish = state.dish,
                author = "Pengguna CanteenKu",
                stars = state.rating,
                comment = state.comment.trim(),
            )
            val result = if (editing) {
                reviewRepository.updateReview(review)
            } else {
                reviewRepository.submitReview(review)
            }
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                _effect.send(ReviewFormEffect.Submitted)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = userMessage(
                            error,
                            if (editing) "Gagal menyimpan ulasan." else "Gagal mengirim ulasan.",
                        ),
                    )
                }
            }
        }
    }
}

sealed interface ReviewFormEffect {
    data object Submitted : ReviewFormEffect
}
