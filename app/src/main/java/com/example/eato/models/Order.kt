package com.example.eato.models

import java.util.*

enum class OrderStatus { PLACED, PREPARING, READY, COMPLETED, CANCELLED }

data class Order(
    val orderId: String = UUID.randomUUID().toString(),
    val userId: String,
    val vendorId: String,
    val items: MutableList<OrderItem>,
    var total: Double,
    var status: OrderStatus = OrderStatus.PLACED,
    val createdAt: Long = System.currentTimeMillis(),
    val otp: String = (1000..9999).random().toString()
)
