package yk.example.pamproject.ui.catalog.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeCatalogRepository
import yk.example.pamproject.FakeFavoriteRepository
import yk.example.pamproject.FakeReviewRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.catalog.model.Menu

class CatalogDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: CatalogDetailViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `toggleFavorite adds and removes menu in repository`() = runTest {
        val menu = Menu(
            id = "1",
            name = "Nasi ayam sambal matah",
            stand = "Warung Bu Rini",
            price = "Rp18.000",
            category = "Makanan",
        )
        val favoriteRepository = FakeFavoriteRepository()
        viewModel = CatalogDetailViewModel(
            catalogRepository = FakeCatalogRepository(menuByName = menu),
            reviewRepository = FakeReviewRepository(),
            favoriteRepository = favoriteRepository,
        )

        viewModel.load(menu.name)
        assertFalse(viewModel.uiState.value.isFavorite)

        viewModel.toggleFavorite()
        assertTrue(viewModel.uiState.value.isFavorite)
        assertEquals("1", favoriteRepository.addedMenu?.id)

        viewModel.toggleFavorite()
        assertFalse(viewModel.uiState.value.isFavorite)
        assertEquals("1", favoriteRepository.removedMenuId)
    }
}
