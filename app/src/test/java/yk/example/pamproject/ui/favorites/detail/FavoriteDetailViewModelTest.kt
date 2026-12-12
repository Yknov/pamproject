package yk.example.pamproject.ui.favorites.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeFavoriteRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.favorites.model.FavoriteMenu

class FavoriteDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: FavoriteDetailViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load fetches favorite detail and quickReorder sets confirmation message`() = runTest {
        val repository = FakeFavoriteRepository(
            favorites = listOf(
                FavoriteMenu("fav-1", "1", "Nasi ayam", "Warung Bu Rini", "Rp18.000", "Makanan"),
            ),
        )
        viewModel = FavoriteDetailViewModel(repository)

        viewModel.load("1")

        assertNotNull(viewModel.uiState.value.favorite)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.quickReorder()

        val message = viewModel.uiState.value.reorderMessage.orEmpty()
        assertTrue(message.contains("Nasi ayam"))
        assertTrue(message.contains("Warung Bu Rini"))
    }

    @Test
    fun `removeFavorite removes menu and emits Removed effect`() = runTest {
        val repository = FakeFavoriteRepository(
            favorites = listOf(
                FavoriteMenu("fav-1", "1", "Nasi ayam", "Warung Bu Rini", "Rp18.000", "Makanan"),
            ),
        )
        viewModel = FavoriteDetailViewModel(repository)
        viewModel.load("1")

        viewModel.removeFavorite()

        assertEquals("1", repository.removedMenuId)
        assertEquals(FavoriteDetailEffect.Removed, viewModel.effect.first())
    }
}
