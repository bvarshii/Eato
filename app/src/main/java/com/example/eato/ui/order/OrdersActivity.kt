package com.example.eato.ui.order

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eato.databinding.ActivityOrdersBinding
import com.example.eato.repo.DataRepository
import com.example.eato.R
import android.content.Intent
import com.example.eato.ui.main.MainActivity
import com.example.eato.ui.profile.ProfileActivity

class OrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrdersBinding
    private lateinit var ordersAdapter: OrdersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ordersAdapter = OrdersAdapter()
        
        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrders.adapter = ordersAdapter
        
        // Observe orders
        DataRepository.orders.observe(this, Observer { orders ->
            ordersAdapter.updateOrders(orders)
        })

        // Bottom Navigation
        binding.bottomNav.selectedItemId = R.id.nav_orders
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_orders -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                else -> false
            }
        }
    }
}
