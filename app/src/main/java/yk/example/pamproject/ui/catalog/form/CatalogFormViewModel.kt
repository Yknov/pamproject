package yk.example.pamproject.ui.catalog.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.data.remote.supabase.RepositoryProvider
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.stands.model.Stand
import yk.example.pamproject.domain.stands.repository.StandRepository

class CatalogFormViewModel(
    private val catalogRepository: CatalogRepository,
    private val standRepository: StandRepository,
) : ViewModel() {

    constructor() : this(
        RepositoryProvider.catalogRepository,
        RepositoryProvider.standRepository,
    )

    private val _uiState = MutableStateFlow(CatalogFormUiState())
    val uiState: StateFlow<CatalogFormUiState> = _uiState.asStateFlow()

    private val _effect = Channel<CatalogFormEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var initializedKey: String? = null
    private var availableStands: List<Stand> = emptyList()

    fun initialize(isEditing: Boolean, menuName: String) {
        val key = "$isEditing|$menuName"
        if (initializedKey == key) return
        initializedKey = key
        viewModelScope.launch {
            if (!isEditing) {
                _uiState.value = CatalogFormUiState(isEditing = false)
            } else {
                loadMenu(menuName)
            }
            loadStandOptions()
        }
    }

    private suspend fun loadMenu(menuName: String) {
        _uiState.update { it.copy(isLoading = true, isEditing = true, errorMessage = null, imageError = null) }
        catalogRepository.getMenuByName(menuName)
            .onSuccess { menu ->
                val standId = menu?.stand?.takeIf { it.isNotBlank() }
                    ?.let { standRepository.getByName(it).getOrNull()?.id.orEmpty() }
                    ?: ""
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEditing = true,
                        menuId = menu?.id,
                        name = menu?.name.orEmpty(),
                        price = menu?.price.orEmpty(),
                        description = menu?.description.orEmpty(),
                        category = menu?.category ?: "Makanan",
                        stand = menu?.stand.orEmpty(),
                        standId = standId,
                        imageUri = menu?.imageUri,
                        imageError = null,
                    )
                }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat menu.",
                    )
                }
            }
    }

    private suspend fun loadStandOptions() {
        standRepository.getStands()
            .onSuccess { stands ->
                availableStands = stands
                _uiState.update { state ->
                    val selectedName = state.stand.takeIf { it.isNotBlank() }
                        ?: stands.firstOrNull()?.name.orEmpty()
                    val selectedId = state.standId.takeIf { it.isNotBlank() }
                        ?: stands.firstOrNull { it.name.equals(selectedName, ignoreCase = true) }?.id.orEmpty()
                    state.copy(
                        standOptions = stands.map { it.name },
                        stand = selectedName,
                        standId = selectedId,
                    )
                }
            }
            .onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        errorMessage = state.errorMessage
                            ?: error.message
                            ?: "Gagal memuat daftar stand.",
                    )
                }
            }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onPriceChange(value: String) {
        _uiState.update { it.copy(price = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onStandChange(value: String) {
        val id = availableStands.firstOrNull { it.name == value }?.id.orEmpty()
        _uiState.update { it.copy(stand = value, standId = id) }
    }

    fun onImageSelected(uri: String) {
        _uiState.update { it.copy(imageUri = uri, imageError = null) }
    }

    fun onImageCleared() {
        _uiState.update { it.copy(imageUri = null, imageError = null) }
    }

    fun onImageError(message: String) {
        _uiState.update { it.copy(imageError = message) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val standResult = standRepository.getOrCreate(state.stand)
            if (standResult.isFailure) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = standResult.exceptionOrNull()?.message
                            ?: "Gagal menyiapkan stand.",
                    )
                }
                return@launch
            }
            val stand = standResult.getOrThrow()
            catalogRepository.saveMenu(
                Menu(
                    id = state.menuId ?: "",
                    name = state.name.trim(),
                    stand = stand.name,
                    standId = stand.id,
                    price = state.price.trim(),
                    category = state.category,
                    description = state.description.trim(),
                    imageUri = state.imageUri,
                ),
            ).onSuccess {
                _uiState.update { it.copy(isSaving = false) }
                _effect.send(CatalogFormEffect.Saved)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Gagal menyimpan menu.",
                    )
                }
            }
        }
    }
}

sealed interface CatalogFormEffect {
    data object Saved : CatalogFormEffect
}
