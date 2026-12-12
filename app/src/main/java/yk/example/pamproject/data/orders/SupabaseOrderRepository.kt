package yk.example.pamproject.data.orders

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.common.UserFacingException
import yk.example.pamproject.domain.orders.model.OrderSummary
import yk.example.pamproject.domain.orders.repository.OrderRepository

class SupabaseOrderRepository(
    private val client: SupabaseClient,
) : OrderRepository {

    override suspend fun placeOrder(
        menuId: String,
        quantity: Int,
        notes: String,
    ): Result<Unit> = runCatching {
        if (menuId.isBlank()) throw UserFacingException("Menu tidak valid.")
        if (quantity < 1) throw UserFacingException("Jumlah pesanan minimal 1.")

        val userId = client.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: throw UserFacingException("Sesi login tidak ditemukan. Silakan login ulang.")

        val menu = client.from(MENUS_TABLE)
            .select {
                filter { eq("id", menuId) }
                limit(1)
            }
            .decodeList<MenuRowDto>()
            .firstOrNull()
            ?: throw UserFacingException("Menu tidak ditemukan.")

        val unitPrice = menu.price
        val safeQty = quantity.coerceAtMost(MAX_QTY)
        val subtotal = unitPrice * safeQty

        val order = client.from(ORDERS_TABLE)
            .insert(
                OrderInsertDto(
                    userId = userId,
                    standId = menu.standId,
                    totalAmount = subtotal,
                    notes = notes.trim(),
                ),
            ) { select() }
            .decodeList<OrderIdDto>()
            .firstOrNull()
            ?: throw UserFacingException("Gagal membuat pesanan.")

        client.from(ORDER_ITEMS_TABLE).insert(
            OrderItemInsertDto(
                orderId = order.id,
                menuId = menuId,
                quantity = safeQty,
                unitPrice = unitPrice,
                subtotal = subtotal,
            ),
        )
        Unit
    }

    override suspend fun getOrders(): Result<List<OrderSummary>> = runCatching {
        val orders = client.from(ORDERS_TABLE)
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<OrderRowDto>()
        if (orders.isEmpty()) return@runCatching emptyList()

        val orderIds = orders.map { it.id }
        val standIds = orders.map { it.standId }.distinct()

        val items = client.from(ORDER_ITEMS_TABLE)
            .select {
                filter { isIn("order_id", orderIds) }
            }
            .decodeList<OrderItemRowDto>()

        val menuIds = items.map { it.menuId }.distinct()
        val menusById = if (menuIds.isEmpty()) emptyMap() else {
            client.from(MENUS_TABLE)
                .select {
                    filter { isIn("id", menuIds) }
                }
                .decodeList<MenuNameDto>()
                .associateBy({ it.id }, { it.name })
        }
        val standsById = if (standIds.isEmpty()) emptyMap() else {
            client.from(STANDS_TABLE)
                .select {
                    filter { isIn("id", standIds) }
                }
                .decodeList<StandNameDto>()
                .associateBy({ it.id }, { it.name })
        }

        val itemsByOrder = items.groupBy { it.orderId }
        orders.map { order ->
            val orderItems = itemsByOrder[order.id].orEmpty()
            val summary = orderItems.joinToString(", ") { item ->
                val name = menusById[item.menuId] ?: "Menu"
                "$name x${item.quantity}"
            }.ifBlank { "Tanpa item" }
            OrderSummary(
                id = order.id,
                standName = standsById[order.standId] ?: "Stand",
                itemSummary = summary,
                totalAmount = order.totalAmount,
                status = order.status,
                paymentMethod = order.paymentMethod,
                createdAt = formatCreatedAt(order.createdAt),
                notes = order.notes,
            )
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> = runCatching {
        if (orderId.isBlank()) throw UserFacingException("Pesanan tidak valid.")
        val normalized = status.trim().lowercase()
        if (normalized !in ALLOWED_ADMIN_STATUSES) {
            throw UserFacingException("Status pesanan tidak valid.")
        }
        client.from(ORDERS_TABLE).update(
            OrderStatusUpdateDto(status = normalized),
        ) {
            filter { eq("id", orderId) }
        }
        Unit
    }

    private fun formatCreatedAt(value: String): String {
        // Supabase timestamptz biasanya ISO-8601, tampilkan ringkas.
        return value.replace('T', ' ').substringBefore('.').substringBefore('Z').trim()
    }

    private companion object {
        const val MENUS_TABLE = "menus"
        const val ORDERS_TABLE = "orders"
        const val ORDER_ITEMS_TABLE = "order_items"
        const val STANDS_TABLE = "stands"
        const val MAX_QTY = 99
        val ALLOWED_ADMIN_STATUSES = setOf("completed", "cancelled")
    }
}

@Serializable
private data class MenuRowDto(
    val id: String,
    @SerialName("stand_id")
    val standId: String,
    val price: Int,
)

@Serializable
private data class OrderInsertDto(
    @SerialName("user_id")
    val userId: String,
    @SerialName("stand_id")
    val standId: String,
    @SerialName("total_amount")
    val totalAmount: Int,
    val status: String = "pending",
    @SerialName("payment_method")
    val paymentMethod: String = "cash",
    @SerialName("payment_status")
    val paymentStatus: String = "unpaid",
    val notes: String = "",
)

@Serializable
private data class OrderIdDto(
    val id: String,
)

@Serializable
private data class OrderStatusUpdateDto(
    val status: String,
)

@Serializable
private data class OrderItemInsertDto(
    @SerialName("order_id")
    val orderId: String,
    @SerialName("menu_id")
    val menuId: String,
    val quantity: Int,
    @SerialName("unit_price")
    val unitPrice: Int,
    val subtotal: Int,
)

@Serializable
private data class OrderRowDto(
    val id: String,
    @SerialName("stand_id")
    val standId: String,
    @SerialName("total_amount")
    val totalAmount: Int = 0,
    val status: String = "pending",
    @SerialName("payment_method")
    val paymentMethod: String = "cash",
    val notes: String = "",
    @SerialName("created_at")
    val createdAt: String = "",
)

@Serializable
private data class OrderItemRowDto(
    @SerialName("order_id")
    val orderId: String,
    @SerialName("menu_id")
    val menuId: String,
    val quantity: Int = 0,
)

@Serializable
private data class MenuNameDto(
    val id: String,
    val name: String,
)

@Serializable
private data class StandNameDto(
    val id: String,
    val name: String,
)
