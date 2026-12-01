package yk.example.pamproject.data.canteen_pay

import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType

/**
 * Data dummy saldo CanteenPay.
 *
 * Dipakai sebagai fallback saat kredensial Supabase belum diisi, supaya UI
 * tetap bisa dijalankan dan di-preview tanpa koneksi database.
 * Nilai saldo saat ini adalah hasil dari seluruh mutasi di bawahnya.
 */
object DummyBalanceData {

    val balance = Balance(
        amount = 45_000L,
        transactions = listOf(
            BalanceTransaction(
                id = "TRX-001",
                amount = 50_000L,
                type = BalanceTransactionType.TOP_UP,
                createdAt = "2026-11-05T08:30:00+07:00",
            ),
            BalanceTransaction(
                id = "TRX-002",
                amount = -18_000L,
                type = BalanceTransactionType.PAYMENT,
                createdAt = "2026-11-04T12:15:00+07:00",
                orderId = "A12",
            ),
            BalanceTransaction(
                id = "TRX-003",
                amount = 25_000L,
                type = BalanceTransactionType.TOP_UP,
                createdAt = "2026-11-03T19:05:00+07:00",
            ),
            BalanceTransaction(
                id = "TRX-004",
                amount = -12_000L,
                type = BalanceTransactionType.PAYMENT,
                createdAt = "2026-11-03T12:40:00+07:00",
                orderId = "A08",
            ),
        ),
    )
}
