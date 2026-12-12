package yk.example.pamproject.ui.canteen_pay.balance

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
import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType

class BalanceViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: BalanceViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `load exposes balance and transactions`() = runTest {
        val balance = Balance(
            amount = 45_000L,
            transactions = listOf(
                BalanceTransaction(
                    id = "TRX-1",
                    amount = 50_000L,
                    type = BalanceTransactionType.TOP_UP,
                    createdAt = "2026-11-05T08:30:00+07:00",
                ),
            ),
        )
        val repository = FakeBalanceRepository(Result.success(balance))
        viewModel = BalanceViewModel(repository)

        viewModel.load()

        assertEquals(1, repository.loadCount)
        assertEquals(45_000L, viewModel.uiState.value.amount)
        assertEquals(1, viewModel.uiState.value.transactions.size)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `load failure shows fallback message`() = runTest {
        val repository = FakeBalanceRepository(
            Result.failure(RuntimeException("PostgREST 500 internal error")),
        )
        viewModel = BalanceViewModel(repository)

        viewModel.load()

        assertEquals("Gagal memuat saldo CanteenPay.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
