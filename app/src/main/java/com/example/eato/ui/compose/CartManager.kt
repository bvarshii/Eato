package com.example.eato.ui.compose

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.eato.models.MenuItem

data class CartItem(
    val menuItem: MenuItem,
    val quantity: Int
) {
    val totalPrice: Double
        get() = menuItem.price * quantity
}

object ComposeCartManager {
    // Cart per stall - each stall has its own cart
    private val _stallCarts = mutableStateOf<Map<String, Map<String, CartItem>>>(emptyMap())
    val stallCarts by _stallCarts
    
    // Current stall context
    private var _currentStallId = mutableStateOf<String?>(null)
    val currentStallId by _currentStallId
    
    // Current cart items for the active stall
    val currentCartItems: Map<String, CartItem>
        get() = _currentStallId.value?.let { stallId ->
            _stallCarts.value[stallId] ?: emptyMap()
        } ?: emptyMap()
    
    // Total items in current cart
    val currentItemCount: Int
        get() = currentCartItems.values.sumOf { it.quantity }
    
    // Total price for current cart
    val currentTotalPrice: Double
        get() = currentCartItems.values.sumOf { it.totalPrice }
    
    // Set the current stall context
    fun setCurrentStall(stallId: String) {
        _currentStallId.value = stallId
        // Initialize cart for this stall if it doesn't exist
        if (!_stallCarts.value.containsKey(stallId)) {
            _stallCarts.value = _stallCarts.value + (stallId to emptyMap())
        }
    }
    
    // Add item to current stall's cart
    fun addItem(menuItem: MenuItem) {
        val stallId = _currentStallId.value ?: return
        val currentCart = _stallCarts.value[stallId] ?: emptyMap()
        val existingItem = currentCart[menuItem.id]
        
        val updatedItem = if (existingItem != null) {
            existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            CartItem(menuItem, 1)
        }
        
        val updatedCart = currentCart + (menuItem.id to updatedItem)
        _stallCarts.value = _stallCarts.value + (stallId to updatedCart)
    }
    
    // Remove one quantity of item from current stall's cart
    fun removeItem(menuItem: MenuItem) {
        val stallId = _currentStallId.value ?: return
        val currentCart = _stallCarts.value[stallId] ?: return
        val existingItem = currentCart[menuItem.id] ?: return
        
        if (existingItem.quantity > 1) {
            val updatedItem = existingItem.copy(quantity = existingItem.quantity - 1)
            val updatedCart = currentCart + (menuItem.id to updatedItem)
            _stallCarts.value = _stallCarts.value + (stallId to updatedCart)
        } else {
            // Remove item completely if quantity is 1
            val updatedCart = currentCart - menuItem.id
            _stallCarts.value = _stallCarts.value + (stallId to updatedCart)
        }
    }
    
    // Delete item completely from current stall's cart
    fun deleteItem(menuItem: MenuItem) {
        val stallId = _currentStallId.value ?: return
        val currentCart = _stallCarts.value[stallId] ?: return
        val updatedCart = currentCart - menuItem.id
        _stallCarts.value = _stallCarts.value + (stallId to updatedCart)
    }
    
    // Get quantity of specific item in current cart
    fun getItemQuantity(menuItem: MenuItem): Int {
        return currentCartItems[menuItem.id]?.quantity ?: 0
    }
    
    // Clear current stall's cart
    fun clearCurrentCart() {
        val stallId = _currentStallId.value ?: return
        _stallCarts.value = _stallCarts.value + (stallId to emptyMap())
    }
    
    // Clear all carts
    fun clearAllCarts() {
        _stallCarts.value = emptyMap()
        _currentStallId.value = null
    }
}
