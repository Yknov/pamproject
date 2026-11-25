package yk.example.pamproject.ui.catalog.detail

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
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.reviews.repository.ReviewRepository

class CatalogDetailViewModel(
    private val catalogRepository: CatalogRepository,
    private val reviewRepository: ReviewRepository,
) : ViewModel() {

    constructor() : this(RepositoryProvider.catalogRepository, RepositoryProvider.reviewRepository)

    private val _uiState = MutableStateFlow(CatalogDetailUiState())
    val uiState: StateFlow<CatalogDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<CatalogDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadedMenuName: String? = null

    fun load(menuName: String) {
        if (menuName.isBlank() || loadedMenuName == menuName) return
        loadedMenuName = menuName
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val menuResult = catalogRepository.getMenuByName(menuName)
            val reviewsResult = reviewRepository.getReviews(menuName)
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    menu = menuResult.getOrNull(),
                    reviews = reviewsResult.getOrDefault(emptyList()),
                    errorMessage = menuResult.exceptionOrNull()?.message
                        ?: reviewsResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun deleteMenu() {
        val menu = _uiState.value.menu ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            catalogRepository.deleteMenu(menu.id)
                .onSuccess {
                    _uiState.update { it.copy(isDeleting = false) }
                    _effect.send(CatalogDetailEffect.Deleted)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessage = error.message ?: "Gagal menghapus menu.",
                        )
                    }
                }
        }
    }
}

sealed interface CatalogDetailEffect {
    data object Deleted : CatalogDetailEffect
}
