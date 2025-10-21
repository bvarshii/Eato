package com.example.eato.repo

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.eato.models.Order
import com.example.eato.models.OrderStatus
import kotlinx.coroutines.*

object VendorUpdateSimulator {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun enqueue(order: Order) {
        // simulate vendor preparing and then ready
        scope.launch {
            delay(3000) // 3 sec -> preparing
            DataRepository.updateOrderStatus(order.orderId, OrderStatus.PREPARING)
            notifyUser(order, "Your order is being prepared")
            delay(5000) // 5 sec -> ready
            DataRepository.updateOrderStatus(order.orderId, OrderStatus.READY)
            notifyUser(order, "Your order is ready for pickup. OTP: ${order.otp}")
        }
    }

    private fun notifyUser(order: Order, message: String) {
        // This will be called from coroutine; we need application context
        val ctx = AppContextHolder.appContext ?: return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val notification = NotificationCompat.Builder(ctx, "eato_orders")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Eato - Order ${order.orderId.take(6)}")
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        nm.notify(order.orderId.hashCode(), notification)
    }
}
