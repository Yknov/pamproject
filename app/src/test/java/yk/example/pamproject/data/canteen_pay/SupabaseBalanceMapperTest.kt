package yk.example.pamproject.data.canteen_pay

import org.junit.Assert.assertEquals
import org.junit.Test
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType

class SupabaseBalanceMapperTest {

    @Test
    fun `topup is mapped to positive amount`() {
        val transaction = dto(amount = 25_000L, type = "topup").toDomain()

        assertEquals(25_000L, transaction.amount)
        assertEquals(BalanceTransactionType.TOP_UP, transaction.type)
    }

    @Test
    fun `spend is mapped to negative amount`() {
        val transaction = dto(amount = 18_000L, type = "spend").toDomain()

        assertEquals(-18_000L, transaction.amount)
        assertEquals(BalanceTransactionType.PAYMENT, transaction.type)
    }

    @Test
    fun `refund is mapped to positive amount`() {
        val transaction = dto(amount = 10_000L, type = "refund").toDomain()

        assertEquals(10_000L, transaction.amount)
        assertEquals(BalanceTransactionType.TOP_UP, transaction.type)
    }

    @Test
    fun `unknown positive type falls back to topup`() {
        val transaction = dto(amount = 5_000L, type = "lainnya").toDomain()

        assertEquals(5_000L, transaction.amount)
        assertEquals(BalanceTransactionType.TOP_UP, transaction.type)
    }

    private fun dto(amount: Long, type: String) = BalanceTransactionDto(
        id = "TRX-1",
        amount = amount,
        type = type,
        createdAt = "2026-12-03T10:00:00+07:00",
        orderId = null,
    )
}
