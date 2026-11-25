package yk.example.pamproject.ui.stands.form

data class StandFormUiState(
    val standId: String = "",
    val name: String = "",
    val description: String = "",
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSave: Boolean
        get() = name.isNotBlank() && !isSaving && !isLoading
}
