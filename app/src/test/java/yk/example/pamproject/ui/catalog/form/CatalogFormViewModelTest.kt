package yk.example.pamproject.ui.catalog.form

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeCatalogRepository
import yk.example.pamproject.FakeStandRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.stands.model.Stand

class CatalogFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: CatalogFormViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `initialize new menu loads stand options and selects first stand`() = runTest {
        val standRepository = FakeStandRepository(
            stands = listOf(Stand(id = "1", name = "Warung Bu Rini")),
        )
        viewModel = CatalogFormViewModel(FakeCatalogRepository(), standRepository)

        viewModel.initialize(isEditing = false, menuName = "")

        assertEquals(listOf("Warung Bu Rini"), viewModel.uiState.value.standOptions)
        assertEquals("Warung Bu Rini", viewModel.uiState.value.stand)
        assertEquals("1", viewModel.uiState.value.standId)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `save menu emits saved effect with trimmed data`() = runTest {
        val catalogRepository = FakeCatalogRepository()
        val standRepository = FakeStandRepository(
            stands = listOf(Stand(id = "1", name = "Warung Bu Rini")),
            findByName = Stand(id = "1", name = "Warung Bu Rini"),
        )
        viewModel = CatalogFormViewModel(catalogRepository, standRepository)
        viewModel.initialize(isEditing = false, menuName = "")
        viewModel.onNameChange("  Nasi ayam  ")
        viewModel.onPriceChange(" 12000 ")

        viewModel.onSaveClick()

        assertEquals(CatalogFormEffect.Saved, viewModel.effect.first())
        assertEquals("Nasi ayam", catalogRepository.savedMenu?.name)
        assertEquals("12000", catalogRepository.savedMenu?.price)
        assertEquals("Warung Bu Rini", catalogRepository.savedMenu?.stand)
    }

    @Test
    fun `selected category is saved with menu`() = runTest {
        val catalogRepository = FakeCatalogRepository()
        val standRepository = FakeStandRepository(findByName = Stand(id = "1", name = "Stand"))
        viewModel = CatalogFormViewModel(catalogRepository, standRepository)
        viewModel.onNameChange("Es teh")
        viewModel.onPriceChange("5000")
        viewModel.onCategoryChange("Minuman")

        viewModel.onSaveClick()

        assertEquals("Minuman", catalogRepository.savedMenu?.category)
    }

    @Test
    fun `save menu failure uses fallback instead of technical message`() = runTest {
        val catalogRepository = FakeCatalogRepository(
            saveMenuResult = Result.failure(RuntimeException("PostgREST 500 internal error")),
        )
        val standRepository = FakeStandRepository(findByName = Stand(id = "1", name = "Stand"))
        viewModel = CatalogFormViewModel(catalogRepository, standRepository)
        viewModel.onNameChange("Nasi ayam")
        viewModel.onPriceChange("12000")

        viewModel.onSaveClick()

        assertEquals("Gagal menyimpan menu.", viewModel.uiState.value.errorMessage)
    }
}
