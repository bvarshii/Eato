package com.example.eato.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.eato.databinding.ActivityProfileBinding
import com.example.eato.R
import android.content.Intent
import com.example.eato.ui.main.MainActivity
import com.example.eato.ui.order.OrdersActivity

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private val LOCATION_PERMISSION_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get user info from SharedPreferences
        val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
        val username = prefs.getString("user_name", "Guest") ?: "Guest"
        val userEmail = prefs.getString("user_email", "") ?: ""
        
        binding.tvUsername.text = "Username: $username"
        binding.tvEmail.text = "Email: $userEmail"
        
        // Check location permission status
        updateLocationToggle()
        
        binding.switchLocation.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                requestLocationPermission()
            } else {
                // Disable location
                val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
                prefs.edit().putBoolean("location_enabled", false).apply()
                Toast.makeText(this, "Location disabled", Toast.LENGTH_SHORT).show()
            }
        }

        // Bottom Navigation
        binding.bottomNav.selectedItemId = R.id.nav_profile
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_orders -> {
                    startActivity(Intent(this, OrdersActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
    }
    
    private fun updateLocationToggle() {
        val hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        binding.switchLocation.isChecked = hasPermission
        
        val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
        val locationEnabled = prefs.getBoolean("location_enabled", false)
        binding.switchLocation.isChecked = locationEnabled
    }
    
    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
        } else {
            enableLocation()
        }
    }
    
    private fun enableLocation() {
        val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("location_enabled", true).apply()
        Toast.makeText(this, "Location enabled", Toast.LENGTH_SHORT).show()
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    enableLocation()
                } else {
                    binding.switchLocation.isChecked = false
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
