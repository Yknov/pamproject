package yk.example.pamproject.ui.stands.list

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeStandRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.stands.model.Stand

class StandListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: StandListViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load filters stands by name and description`() = runTest {
        val repository = FakeStandRepository(
            stands = listOf(
                Stand(id = "1", name = "Warung Bu Rini", description = "Makanan berat"),
                Stand(id = "2", name = "Kedai Segar", description = "Minuman dingin"),
            ),
        )
        viewModel = StandListViewModel(repository)

        viewModel.onQueryChange("minuman")

        assertEquals(listOf("Kedai Segar"), viewModel.uiState.value.stands.map { it.name })
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `load failure hides technical detail`() = runTest {
        val repository = FakeStandRepository(
            getStandsResult = Result.failure(RuntimeException("network timeout at 10.0.2.2:5432")),
        )
        viewModel = StandListViewModel(repository)

        viewModel.load()

        assertEquals("Gagal memuat daftar stand.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
