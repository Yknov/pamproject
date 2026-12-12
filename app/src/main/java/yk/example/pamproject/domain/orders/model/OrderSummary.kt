package yk.example.pamproject.domain.orders.model

data class OrderSummary(
    val id: String,
    val standName: String,
    val itemSummary: String,
    val totalAmount: Int,
    val status: String,
    val paymentMethod: String,
    val createdAt: String,
    val notes: String = "",
)
