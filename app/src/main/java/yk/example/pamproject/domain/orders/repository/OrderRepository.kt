package yk.example.pamproject.domain.orders.repository

import yk.example.pamproject.domain.orders.model.OrderSummary

interface OrderRepository {
    suspend fun placeOrder(
        menuId: String,
        quantity: Int,
        notes: String = "",
    ): Result<Unit>

    suspend fun getOrders(): Result<List<OrderSummary>>

    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit>
}
