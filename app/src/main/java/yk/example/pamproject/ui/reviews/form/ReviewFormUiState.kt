package yk.example.pamproject.ui.reviews.form

data class ReviewFormUiState(
    val dish: String = "",
    val menuId: String = "",
    val reviewId: String? = null,
    val isMenuFixed: Boolean = false,
    val menuOptions: List<String> = emptyList(),
    val menuLoadError: String? = null,
    val rating: Int = 5,
    val comment: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSubmit: Boolean
        get() = menuId.isNotBlank() && !isSubmitting
}
