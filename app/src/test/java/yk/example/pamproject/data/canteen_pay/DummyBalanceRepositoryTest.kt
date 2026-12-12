package yk.example.pamproject.data.canteen_pay

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType

class DummyBalanceRepositoryTest {

    @Test
    fun `top up adds balance and transaction`() = runTest {
        val repository = DummyBalanceRepository()
        val before = repository.getBalance().getOrThrow()

        repository.topUp(25_000L).getOrThrow()

        val after = repository.getBalance().getOrThrow()
        assertEquals(before.amount + 25_000L, after.amount)
        assertEquals(before.transactions.size + 1, after.transactions.size)
        assertEquals(25_000L, after.transactions.first().amount)
        assertEquals(BalanceTransactionType.TOP_UP, after.transactions.first().type)
    }

    @Test
    fun `non positive top up is rejected`() = runTest {
        val repository = DummyBalanceRepository()

        assertTrue(repository.topUp(0L).isFailure)
        assertTrue(repository.topUp(-5_000L).isFailure)
    }
}
