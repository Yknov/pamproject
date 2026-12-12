package yk.example.pamproject.data.orders

import yk.example.pamproject.domain.orders.model.OrderSummary
import yk.example.pamproject.domain.orders.repository.OrderRepository

class DummyOrderRepository : OrderRepository {
    override suspend fun placeOrder(menuId: String, quantity: Int, notes: String): Result<Unit> =
        runCatching { Unit }

    override suspend fun getOrders(): Result<List<OrderSummary>> = runCatching { emptyList() }

    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> =
        runCatching { Unit }
}
