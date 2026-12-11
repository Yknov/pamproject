package yk.example.pamproject.ui.canteen_pay.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeBalanceRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType

class MutationDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: MutationDetailViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load exposes transaction`() = runTest {
        val transaction = sampleTransaction()
        val repository = FakeBalanceRepository(
            getTransactionResult = Result.success(transaction),
        )
        viewModel = MutationDetailViewModel(repository)

        viewModel.load("TRX-1")

        assertEquals("TRX-1", repository.lastTransactionId)
        assertEquals(transaction, viewModel.uiState.value.transaction)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `missing transaction shows message`() = runTest {
        val repository = FakeBalanceRepository(
            getTransactionResult = Result.success(null),
        )
        viewModel = MutationDetailViewModel(repository)

        viewModel.load("TRX-404")

        assertEquals("Transaksi tidak ditemukan.", viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.transaction)
    }

    @Test
    fun `failure uses fallback message`() = runTest {
        val repository = FakeBalanceRepository(
            getTransactionResult = Result.failure(RuntimeException("PostgREST 500")),
        )
        viewModel = MutationDetailViewModel(repository)

        viewModel.load("TRX-1")

        assertEquals("Gagal memuat rincian mutasi.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `blank id does not call repository`() = runTest {
        val repository = FakeBalanceRepository()
        viewModel = MutationDetailViewModel(repository)

        viewModel.load(" ")

        assertEquals("Transaksi tidak ditemukan.", viewModel.uiState.value.errorMessage)
        assertNull(repository.lastTransactionId)
    }

    private fun sampleTransaction() = BalanceTransaction(
        id = "TRX-1",
        amount = 25_000L,
        type = BalanceTransactionType.TOP_UP,
        createdAt = "2026-12-03T10:00:00+07:00",
        orderId = null,
    )
}
