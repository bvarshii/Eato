package com.example.eato.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eato.R
import com.example.eato.databinding.ActivityMainBinding
import com.example.eato.repo.AppContextHolder
import com.example.eato.repo.CartManager
import com.example.eato.repo.DataRepository
import com.example.eato.ui.cart.CartActivity
import com.example.eato.ui.order.OrdersActivity
import com.example.eato.ui.profile.ProfileActivity
import com.example.eato.ui.vendor.StallsAdapter

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private var username = "Guest"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppContextHolder.appContext = applicationContext

        val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
        username = prefs.getString("user_name", "Guest") ?: "Guest"
        binding.tvHeaderTitle.text = "Welcome, $username"

        // Drawer
        drawerToggle = ActionBarDrawerToggle(this, binding.drawerLayout, R.string.open, R.string.close)
        binding.drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_orders -> startActivity(Intent(this, OrdersActivity::class.java))
                R.id.nav_help -> {} // fake help
            }
            binding.drawerLayout.close()
            true
        }

        // Buttons always visible: cart, profile, logout
        binding.btnCart.setOnClickListener { startActivity(Intent(this, CartActivity::class.java)) }
        binding.btnProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
        binding.btnLogout.setOnClickListener {
            val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
            prefs.edit().clear().apply()
            finish()
        }

        // show stalls list in RecyclerView
        val stalls = DataRepository.getStalls()
        binding.recyclerStalls.layoutManager = LinearLayoutManager(this)
        binding.recyclerStalls.adapter = StallsAdapter(stalls) { stall ->
            val intent = Intent(this, com.example.eato.ui.vendor.StallMenuActivity::class.java)
            intent.putExtra("stallId", stall.id)
            intent.putExtra("stallName", stall.name)
            startActivity(intent)
        }

        // Observe orders to update header badge
        DataRepository.orders.observe(this) { orders ->
            val active = orders.count { it.status != com.example.eato.models.OrderStatus.COMPLETED && it.status != com.example.eato.models.OrderStatus.CANCELLED }
            binding.tvOrdersCount.isVisible = active > 0
            binding.tvOrdersCount.text = active.toString()
        }

        // Bottom Navigation
        binding.bottomNav.selectedItemId = R.id.nav_home
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true // already here
                R.id.nav_orders -> {
                    startActivity(Intent(this, OrdersActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, com.example.eato.ui.profile.ProfileActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                else -> false
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (drawerToggle.onOptionsItemSelected(item)) return true
        return super.onOptionsItemSelected(item)
    }
}
