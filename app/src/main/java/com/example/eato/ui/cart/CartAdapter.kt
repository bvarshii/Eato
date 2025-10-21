package com.example.eato.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.eato.R
import com.example.eato.models.OrderItem

class CartAdapter(
    private var cartItems: List<OrderItem>,
    private val onRemoveItem: (String) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.tvItemName)
        val qtyTextView: TextView = view.findViewById(R.id.tvQty)
        val priceTextView: TextView = view.findViewById(R.id.tvPrice)
        val removeButton: Button = view.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartItems[position]
        holder.nameTextView.text = cartItem.item.name
        holder.qtyTextView.text = "Qty: ${cartItem.qty}"
        holder.priceTextView.text = "₹${String.format("%.2f", cartItem.subtotal())}"
        
        holder.removeButton.setOnClickListener {
            onRemoveItem(cartItem.item.id)
        }
    }

    override fun getItemCount() = cartItems.size
    
    fun updateItems(newItems: List<OrderItem>) {
        cartItems = newItems
        notifyDataSetChanged()
    }
}
