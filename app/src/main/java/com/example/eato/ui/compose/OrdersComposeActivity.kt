package com.example.eato.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import com.example.eato.repo.DataRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrdersComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            EatoTheme {
                OrdersScreen(
                    onBackClick = { finish() },
                    currentOrders = getCurrentOrders(),
                    previousOrders = getPreviousOrders()
                )
            }
        }
    }

    private fun getCurrentOrders(): List<OrderDisplayItem> {
        val orders = DataRepository.orders.value ?: emptyList()
        return orders.filter {
            it.status != com.example.eato.models.OrderStatus.COMPLETED &&
            it.status != com.example.eato.models.OrderStatus.CANCELLED
        }.map { order ->
            OrderDisplayItem(
                orderId = order.orderId,
                orderName = "Order from ${order.vendorId}",
                date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()),
                totalAmount = order.total,
                status = "Placed",
                items = order.items.map { item ->
                    OrderItemDisplay(
                        name = item.item.name,
                        quantity = item.qty,
                        totalPrice = item.subtotal()
                    )
                },
                otp = generateOTP()
            )
        }
    }

    private fun getPreviousOrders(): List<OrderDisplayItem> {
        val orders = DataRepository.orders.value ?: emptyList()
        return orders.filter {
            it.status == com.example.eato.models.OrderStatus.COMPLETED ||
            it.status == com.example.eato.models.OrderStatus.CANCELLED
        }.map { order ->
            OrderDisplayItem(
                orderId = order.orderId,
                orderName = "Order from ${order.vendorId}",
                date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()),
                totalAmount = order.total,
                status = if (order.status == com.example.eato.models.OrderStatus.COMPLETED) "Delivered" else "Cancelled",
                items = order.items.map { item ->
                    OrderItemDisplay(
                        name = item.item.name,
                        quantity = item.qty,
                        totalPrice = item.subtotal()
                    )
                }
            )
        }
    }

    private fun generateOTP(): String {
        return (1000..9999).random().toString()
    }
}


