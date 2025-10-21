package com.example.eato.ui.payment

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.eato.ui.compose.EatoTheme
import com.example.eato.ui.compose.PaymentScreen
import com.example.eato.ui.compose.PaymentSuccessModal
import com.example.eato.ui.compose.OrdersScreen
import com.example.eato.ui.compose.OrderDisplayItem
import com.example.eato.ui.compose.OrderItemDisplay
import com.example.eato.ui.compose.ComposeCartManager
import com.example.eato.repo.DataRepository
import com.example.eato.models.Order
import com.example.eato.models.OrderStatus
import java.text.SimpleDateFormat
import java.util.*

class PaymentActivity : ComponentActivity() {
    private var showSuccessModal by mutableStateOf(false)
    private var orderId by mutableStateOf("")
    private var showOrders by mutableStateOf(false)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val totalAmount = intent.getDoubleExtra("totalAmount", 0.0)
        val stallId = intent.getStringExtra("stallId") ?: ""
        
        setContent {
            EatoTheme {
                if (showOrders) {
                    OrdersScreen(
                        onBackClick = { finish() },
                        currentOrders = getCurrentOrders(),
                        previousOrders = getPreviousOrders()
                    )
                } else if (showSuccessModal) {
                    PaymentSuccessModal(
                        orderId = orderId,
                        onDismiss = { showSuccessModal = false },
                        onNavigateToOrders = { showOrders = true }
                    )
                } else {
                    PaymentScreen(
                        totalAmount = totalAmount,
                        stallId = stallId,
                        onBackClick = { finish() },
                        onPaymentSuccess = { id ->
                            orderId = id
                            showSuccessModal = true
                            processPayment(totalAmount, stallId)
                        },
                        context = this@PaymentActivity
                    )
                }
            }
        }
    }
    
    private fun processPayment(totalAmount: Double, stallId: String) {
        // Set the current stall context
        ComposeCartManager.setCurrentStall(stallId)
        val cartItems = ComposeCartManager.currentCartItems
        
        if (cartItems.isNotEmpty()) {
            // Get user info from SharedPreferences
            val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
            val userEmail = prefs.getString("user_email", "") ?: ""
            val userId = "user_${System.currentTimeMillis()}"
            
            // Convert ComposeCartManager items to OrderItem format
            val orderItems = cartItems.values.map { cartItem ->
                com.example.eato.models.OrderItem(cartItem.menuItem, cartItem.quantity)
            }.toMutableList()
            
            // Create order
            val order = Order(
                userId = userId,
                vendorId = stallId,
                items = orderItems,
                total = totalAmount,
                status = OrderStatus.PLACED
            )
            
            // Place order
            DataRepository.placeOrder(order)
            
            // Clear current stall's cart
            ComposeCartManager.clearCurrentCart()
        }
    }
    
    private fun getCurrentOrders(): List<OrderDisplayItem> {
        // Get current orders from DataRepository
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
        // Get previous orders from DataRepository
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