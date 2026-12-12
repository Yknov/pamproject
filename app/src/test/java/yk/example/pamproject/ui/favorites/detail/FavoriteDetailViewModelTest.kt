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
import yk.example.pamproject.FakeOrderRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.catalog.model.Menu

class FavoriteDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: FavoriteDetailViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load fetches menu and quickReorder places order via OrderRepository`() = runTest {
        val favoriteRepository = FakeFavoriteRepository(
            favorites = listOf(
                Menu(id = "1", name = "Nasi ayam", stand = "Warung Bu Rini", price = "Rp18.000", category = "Makanan"),
            ),
        )
        val orderRepository = FakeOrderRepository()
        viewModel = FavoriteDetailViewModel(favoriteRepository, orderRepository)

        viewModel.load("1")

        assertNotNull(viewModel.uiState.value.menu)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.onQuantityChange(2)
        viewModel.onNotesChange("Tanpa sambal")
        viewModel.quickReorder()

        assertEquals("1", orderRepository.lastPlacedMenuId)
        assertEquals(2, orderRepository.lastPlacedQuantity)
        assertEquals("Tanpa sambal", orderRepository.lastPlacedNotes)
        assertEquals(1, viewModel.uiState.value.quantity)
        assertEquals("", viewModel.uiState.value.notes)
        val message = viewModel.uiState.value.reorderMessage.orEmpty()
        assertTrue(message.contains("2× Nasi ayam"))
    }

    @Test
    fun `quickReorder failure shows safe fallback message`() = runTest {
        val favoriteRepository = FakeFavoriteRepository(
            favorites = listOf(
                Menu(id = "1", name = "Nasi ayam", stand = "Warung Bu Rini", price = "Rp18.000", category = "Makanan"),
            ),
        )
        val orderRepository = FakeOrderRepository(
            placeOrderResult = Result.failure(RuntimeException("RLS policy violation")),
        )
        viewModel = FavoriteDetailViewModel(favoriteRepository, orderRepository)
        viewModel.load("1")

        viewModel.quickReorder()

        assertEquals("Gagal membuat pesanan cepat.", viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.reorderMessage)
    }

    @Test
    fun `removeFavorite removes menu and emits Removed effect`() = runTest {
        val favoriteRepository = FakeFavoriteRepository(
            favorites = listOf(
                Menu(id = "1", name = "Nasi ayam", stand = "Warung Bu Rini", price = "Rp18.000", category = "Makanan"),
            ),
        )
        viewModel = FavoriteDetailViewModel(favoriteRepository, FakeOrderRepository())
        viewModel.load("1")

        viewModel.removeFavorite()

        assertEquals("1", favoriteRepository.removedMenuId)
        assertEquals(FavoriteDetailEffect.Removed, viewModel.effect.first())
    }
}
