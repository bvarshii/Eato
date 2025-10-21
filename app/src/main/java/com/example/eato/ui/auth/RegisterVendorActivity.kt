package com.example.eato.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.eato.databinding.ActivityRegisterVendorBinding
import com.example.eato.models.User
import com.example.eato.repo.DataRepository
import com.example.eato.ui.main.MainActivity

class RegisterVendorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterVendorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterVendorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val stallName = binding.etStallName.text.toString().trim()
            
            if (email.isEmpty() || username.isEmpty() || password.isEmpty() || stallName.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val user = User(
                uid = "v${System.currentTimeMillis()}",
                name = username,
                email = email,
                role = "vendor"
            )
            DataRepository.registerUser(user)
            
            // save session
            val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
            prefs.edit().putString("user_email", user.email).putString("user_name", user.name).apply()
            
            Toast.makeText(this, "Vendor registration successful!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
