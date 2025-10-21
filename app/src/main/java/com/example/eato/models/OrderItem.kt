package com.example.eato.models

data class OrderItem(
    val item: MenuItem,
    var qty: Int = 1
) {
    fun subtotal() = item.price * qty
}
