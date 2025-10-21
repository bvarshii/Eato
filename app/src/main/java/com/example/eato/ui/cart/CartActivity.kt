package com.example.eato.ui.cart

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eato.databinding.ActivityCartBinding
import com.example.eato.repo.CartManager
import com.example.eato.ui.payment.PaymentActivity

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val cartItems = CartManager.items()
        cartAdapter = CartAdapter(cartItems) { itemId ->
            CartManager.remove(itemId)
            updateCart()
        }
        
        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        binding.recyclerCart.adapter = cartAdapter
        
        updateCart()
        
        binding.btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startActivity(Intent(this, PaymentActivity::class.java))
        }
    }
    
    private fun updateCart() {
        val items = CartManager.items()
        cartAdapter.updateItems(items)
        
        val subtotal = CartManager.subtotal()
        val tax = subtotal * 0.05
        val total = CartManager.totalWithTax()
        
        binding.tvSubtotal.text = "Subtotal: ₹${String.format("%.2f", subtotal)}"
        binding.tvTax.text = "Tax (5%): ₹${String.format("%.2f", tax)}"
        binding.tvTotal.text = "Total: ₹${String.format("%.2f", total)}"
    }
}
