package yk.example.pamproject.ui.favorites.list

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeFavoriteRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.favorites.model.FavoriteMenu

class FavoriteListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: FavoriteListViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load exposes favorites and category filter narrows items`() = runTest {
        val repository = FakeFavoriteRepository(
            favorites = listOf(
                FavoriteMenu("fav-1", "1", "Nasi ayam", "Warung Bu Rini", "Rp18.000", "Makanan"),
                FavoriteMenu("fav-3", "3", "Es teh kampus", "Kedai Segar", "Rp5.000", "Minuman"),
            ),
        )
        viewModel = FavoriteListViewModel(repository)

        viewModel.load()

        assertEquals(2, viewModel.uiState.value.favorites.size)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.selectCategory("Minuman")
        assertEquals(1, viewModel.uiState.value.filteredFavorites.size)
        assertEquals("Es teh kampus", viewModel.uiState.value.filteredFavorites.first().menuName)
    }

    @Test
    fun `removeFavorite deletes item and updates statusMessage`() = runTest {
        val repository = FakeFavoriteRepository(
            favorites = listOf(
                FavoriteMenu("fav-1", "1", "Nasi ayam", "Warung Bu Rini", "Rp18.000", "Makanan"),
            ),
        )
        viewModel = FavoriteListViewModel(repository)
        viewModel.load()

        viewModel.removeFavorite("1", "Nasi ayam")

        assertEquals("1", repository.removedMenuId)
        assertEquals(0, viewModel.uiState.value.favorites.size)
        assertEquals("Nasi ayam dihapus dari daftar favorit.", viewModel.uiState.value.statusMessage)
    }

    @Test
    fun `load failure exposes fallback error message`() = runTest {
        val repository = FakeFavoriteRepository(
            getFavoritesResult = Result.failure(RuntimeException("PostgREST error")),
        )
        viewModel = FavoriteListViewModel(repository)

        viewModel.load()

        assertEquals("Gagal memuat daftar menu favorit.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
