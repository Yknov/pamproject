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
import yk.example.pamproject.domain.catalog.model.Menu

class FavoritesListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: FavoritesListViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load exposes favorites and category filter narrows items`() = runTest {
        val repository = FakeFavoriteRepository(
            favorites = listOf(
                Menu(id = "1", name = "Nasi ayam", stand = "Warung Bu Rini", price = "Rp18.000", category = "Makanan"),
                Menu(id = "3", name = "Es teh kampus", stand = "Kedai Segar", price = "Rp5.000", category = "Minuman"),
            ),
        )
        viewModel = FavoritesListViewModel(repository)

        viewModel.load()

        assertEquals(2, viewModel.uiState.value.menus.size)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.selectCategory("Minuman")
        assertEquals(1, viewModel.uiState.value.filteredMenus.size)
        assertEquals("Es teh kampus", viewModel.uiState.value.filteredMenus.first().name)
    }

    @Test
    fun `removeFavorite deletes item and updates statusMessage`() = runTest {
        val repository = FakeFavoriteRepository(
            favorites = listOf(
                Menu(id = "1", name = "Nasi ayam", stand = "Warung Bu Rini", price = "Rp18.000", category = "Makanan"),
            ),
        )
        viewModel = FavoritesListViewModel(repository)
        viewModel.load()

        viewModel.removeFavorite("1", "Nasi ayam")

        assertEquals("1", repository.removedMenuId)
        assertEquals(0, viewModel.uiState.value.menus.size)
        assertEquals("Nasi ayam dihapus dari daftar favorit.", viewModel.uiState.value.statusMessage)
    }

    @Test
    fun `load failure exposes fallback error message`() = runTest {
        val repository = FakeFavoriteRepository(
            getFavoriteMenusResult = Result.failure(RuntimeException("PostgREST error")),
        )
        viewModel = FavoritesListViewModel(repository)

        viewModel.load()

        assertEquals("Gagal memuat menu favorit.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
