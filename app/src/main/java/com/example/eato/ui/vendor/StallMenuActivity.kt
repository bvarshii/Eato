package com.example.eato.ui.vendor

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eato.databinding.ActivityStallMenuBinding
import com.example.eato.repo.CartManager
import com.example.eato.repo.DataRepository

class StallMenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStallMenuBinding
    private lateinit var menuAdapter: MenuAdapter
    private var stallId: String = ""
    private var stallName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStallMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        stallId = intent.getStringExtra("stallId") ?: ""
        stallName = intent.getStringExtra("stallName") ?: ""
        
        binding.tvStallName.text = stallName
        
        val menuItems = DataRepository.getMenuForStall(stallId)
        menuAdapter = MenuAdapter(menuItems) { menuItem ->
            CartManager.add(menuItem)
            Toast.makeText(this, "${menuItem.name} added to cart", Toast.LENGTH_SHORT).show()
        }
        
        binding.recyclerMenu.layoutManager = LinearLayoutManager(this)
        binding.recyclerMenu.adapter = menuAdapter
    }
}
