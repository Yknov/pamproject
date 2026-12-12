package yk.example.pamproject.ui.catalog.form

data class CatalogFormUiState(
    val isEditing: Boolean = false,
    val menuId: String? = null,
    val name: String = "",
    val price: String = "",
    val description: String = "",
    val category: String = "Makanan",
    val categoryOptions: List<String> = listOf("Makanan", "Minuman"),
    val stand: String = "",
    val standId: String = "",
    val standOptions: List<String> = emptyList(),
    val imageUri: String? = null,
    val localPreviewUri: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingImage: Boolean = false,
    val errorMessage: String? = null,
    val imageError: String? = null,
) {
    val previewImageUri: String?
        get() = localPreviewUri ?: imageUri

    val canSave: Boolean
        get() = name.isNotBlank() && price.isNotBlank() && !isSaving && !isLoading && !isUploadingImage
}
