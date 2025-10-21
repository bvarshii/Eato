package com.example.eato.ui.model

import java.util.Date

data class Receipt(
    val id: String,
    val orderId: String,
    val items: List<ReceiptItem>,
    val totalAmount: Double,
    val taxAmount: Double,
    val finalAmount: Double,
    val createdAt: Date,
    val vendorName: String,
    val customerName: String
)

data class ReceiptItem(
    val name: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)
