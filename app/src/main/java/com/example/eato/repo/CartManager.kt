package com.example.eato.repo

import com.example.eato.models.OrderItem
import com.example.eato.models.MenuItem

object CartManager {
    private val items = mutableListOf<OrderItem>()
    fun add(item: MenuItem, qty: Int = 1) {
        val existing = items.find { it.item.id == item.id }
        if (existing != null) existing.qty += qty else items.add(OrderItem(item, qty))
    }
    fun remove(itemId: String) { items.removeAll { it.item.id == itemId } }
    fun clear() = items.clear()
    fun items(): List<OrderItem> = items.toList()
    fun subtotal() = items.sumOf { it.subtotal() }
    fun totalWithTax(taxPercent: Double = 5.0) = subtotal() * (1 + taxPercent/100.0)
}
