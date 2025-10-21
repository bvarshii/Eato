package com.example.eato.ui.vendor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.eato.R
import com.example.eato.models.MenuItem

class MenuAdapter(
    private val menuItems: List<MenuItem>,
    private val onAddToCart: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.tvItemName)
        val descTextView: TextView = view.findViewById(R.id.tvItemDesc)
        val priceTextView: TextView = view.findViewById(R.id.tvPrice)
        val addButton: Button = view.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val menuItem = menuItems[position]
        holder.nameTextView.text = menuItem.name
        holder.descTextView.text = menuItem.description ?: ""
        holder.priceTextView.text = "₹${menuItem.price}"
        
        holder.addButton.setOnClickListener {
            onAddToCart(menuItem)
        }
    }

    override fun getItemCount() = menuItems.size
}
