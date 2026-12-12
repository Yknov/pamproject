package yk.example.pamproject.ui.home.user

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
import yk.example.pamproject.FakeReviewRepository
import yk.example.pamproject.MainDispatcherRule

class UserHomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: UserHomeViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `empty data is not reported as an error`() = runTest {
        viewModel = UserHomeViewModel(
            catalogRepository = FakeCatalogRepository(getMenusResult = Result.success(emptyList())),
            reviewRepository = FakeReviewRepository(getReviewsResult = Result.success(emptyList())),
        )

        viewModel.load()

        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.menus.isEmpty())
        assertTrue(viewModel.uiState.value.reviews.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `load failure uses safe fallback message`() = runTest {
        viewModel = UserHomeViewModel(
            catalogRepository = FakeCatalogRepository(
                getMenusResult = Result.failure(RuntimeException("HTTP 500: postgrest error")),
            ),
            reviewRepository = FakeReviewRepository(),
        )

        viewModel.load()

        assertEquals("Gagal memuat data.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
