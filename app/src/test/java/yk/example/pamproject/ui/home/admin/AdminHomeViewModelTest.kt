package yk.example.pamproject.ui.home.admin

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeCatalogRepository
import yk.example.pamproject.FakeOrderRepository
import yk.example.pamproject.FakeReviewRepository
import yk.example.pamproject.MainDispatcherRule

class AdminHomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: AdminHomeViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `empty data is not reported as an error`() = runTest {
        viewModel = AdminHomeViewModel(
            catalogRepository = FakeCatalogRepository(getMenusResult = Result.success(emptyList())),
            reviewRepository = FakeReviewRepository(getReviewsResult = Result.success(emptyList())),
            orderRepository = FakeOrderRepository(),
        )

        viewModel.load()

        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.menus.isEmpty())
        assertTrue(viewModel.uiState.value.reviews.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `load failure uses safe fallback message`() = runTest {
        viewModel = AdminHomeViewModel(
            catalogRepository = FakeCatalogRepository(),
            reviewRepository = FakeReviewRepository(
                getReviewsResult = Result.failure(RuntimeException("network timeout")),
            ),
            orderRepository = FakeOrderRepository(),
        )

        viewModel.load()

        assertEquals("Gagal memuat data.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
