package yk.example.pamproject.ui.canteen_pay.top_up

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
import yk.example.pamproject.FakeBalanceRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.common.UserFacingException

class TopUpViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: TopUpViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `empty amount is rejected`() = runTest {
        val repository = FakeBalanceRepository()
        viewModel = TopUpViewModel(repository)

        viewModel.onSubmitClick()

        assertEquals("Masukkan nominal top up.", viewModel.uiState.value.errorMessage)
        assertEquals(0, repository.topUpCount)
    }

    @Test
    fun `amount below minimum is rejected`() = runTest {
        val repository = FakeBalanceRepository()
        viewModel = TopUpViewModel(repository)
        viewModel.onAmountChange("5000")

        viewModel.onSubmitClick()

        assertEquals("Minimal top up Rp10.000.", viewModel.uiState.value.errorMessage)
        assertEquals(0, repository.topUpCount)
    }

    @Test
    fun `amount above maximum is rejected`() = runTest {
        val repository = FakeBalanceRepository()
        viewModel = TopUpViewModel(repository)
        viewModel.onAmountChange("2000000")

        viewModel.onSubmitClick()

        assertEquals("Maksimal top up Rp1.000.000.", viewModel.uiState.value.errorMessage)
        assertEquals(0, repository.topUpCount)
    }

    @Test
    fun `valid amount calls repository and marks success`() = runTest {
        val repository = FakeBalanceRepository()
        viewModel = TopUpViewModel(repository)
        viewModel.onAmountChange("50000")

        viewModel.onSubmitClick()

        assertEquals(1, repository.topUpCount)
        assertEquals(50_000L, repository.topUpAmount)
        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.isSubmitting)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `user facing error is shown`() = runTest {
        val repository = FakeBalanceRepository(
            topUpResult = Result.failure(
                UserFacingException("Top up belum aktif di server."),
            ),
        )
        viewModel = TopUpViewModel(repository)
        viewModel.onAmountChange("25000")

        viewModel.onSubmitClick()

        assertEquals("Top up belum aktif di server.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun `technical error falls back to friendly message`() = runTest {
        val repository = FakeBalanceRepository(
            topUpResult = Result.failure(RuntimeException("PostgREST 500")),
        )
        viewModel = TopUpViewModel(repository)
        viewModel.onAmountChange("25000")

        viewModel.onSubmitClick()

        assertEquals("Gagal memproses top up.", viewModel.uiState.value.errorMessage)
    }
}
