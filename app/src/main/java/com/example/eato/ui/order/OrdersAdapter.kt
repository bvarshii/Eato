package com.example.eato.ui.order

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.eato.R
import com.example.eato.models.Order
import java.text.SimpleDateFormat
import java.util.*

class OrdersAdapter : RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>() {
    private var orders: List<Order> = emptyList()

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val orderIdTextView: TextView = view.findViewById(R.id.tvOrderId)
        val statusTextView: TextView = view.findViewById(R.id.tvStatus)
        val totalTextView: TextView = view.findViewById(R.id.tvTotal)
        val otpTextView: TextView = view.findViewById(R.id.tvOtp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.orderIdTextView.text = "Order: ${order.orderId.take(8)}"
        holder.statusTextView.text = "Status: ${order.status}"
        holder.totalTextView.text = "Total: ₹${String.format("%.2f", order.total)}"
        
        if (order.status == com.example.eato.models.OrderStatus.READY) {
            holder.otpTextView.text = "OTP: ${order.otp}"
            holder.otpTextView.visibility = View.VISIBLE
        } else {
            holder.otpTextView.visibility = View.GONE
        }
    }

    override fun getItemCount() = orders.size
    
    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
