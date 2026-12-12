package yk.example.pamproject.ui.stands.form

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeStandRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.stands.model.Stand

class StandFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: StandFormViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `initialize existing stand fills form`() = runTest {
        val repository = FakeStandRepository(
            stands = listOf(Stand(id = "2", name = "Mie Pak Darto", description = "Spesial mie")),
        )
        viewModel = StandFormViewModel(repository)

        viewModel.initialize("2")

        assertEquals(true, viewModel.uiState.value.isEditing)
        assertEquals("Mie Pak Darto", viewModel.uiState.value.name)
        assertEquals("Spesial mie", viewModel.uiState.value.description)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `duplicate name prevents save and shows validation error`() = runTest {
        val repository = FakeStandRepository(
            findByName = Stand(id = "9", name = "Kedai Segar"),
        )
        viewModel = StandFormViewModel(repository)
        viewModel.onNameChange("Kedai Segar")

        viewModel.onSaveClick()

        assertEquals("Nama stand \"Kedai Segar\" sudah digunakan.", viewModel.uiState.value.errorMessage)
        assertNull(repository.savedStand)
    }

    @Test
    fun `save new stand emits saved effect with trimmed values`() = runTest {
        val repository = FakeStandRepository()
        viewModel = StandFormViewModel(repository)
        viewModel.onNameChange("  Kedai Baru  ")
        viewModel.onDescriptionChange("  Minuman segar  ")

        viewModel.onSaveClick()

        assertEquals(StandFormEffect.Saved, viewModel.effect.first())
        assertEquals("Kedai Baru", repository.savedStand?.name)
        assertEquals("Minuman segar", repository.savedStand?.description)
    }
}
