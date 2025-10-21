package com.example.eato.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.eato.databinding.ActivityLoginBinding
import com.example.eato.data.VendorEmails
import com.example.eato.models.User
import com.example.eato.utils.ValidationUtils
import com.example.eato.ui.vendor.VendorHomeActivity
import com.example.eato.ui.customer.CustomerHomeActivity
import com.example.eato.ui.compose.BrowseStallsActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var isCustomerMode = true
    private var isCustomerPasswordVisible = false
    private var isVendorPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupClickListeners()
        setupTabLayout()
    }

    private fun setupClickListeners() {
        // Tab buttons
        binding.btnCustomerTab.setOnClickListener {
            switchToCustomerMode()
        }

        binding.btnVendorTab.setOnClickListener {
            switchToVendorMode()
        }

        // Password visibility toggles
        binding.ivCustomerPasswordToggle.setOnClickListener {
            toggleCustomerPasswordVisibility()
        }

        binding.ivVendorPasswordToggle.setOnClickListener {
            toggleVendorPasswordVisibility()
        }

        // Forgot password
        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot password functionality coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Login button
        binding.btnLogin.setOnClickListener {
            handleLogin()
        }

        // Footer text click to go to signup
        binding.tvSignupLink.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun setupTabLayout() {
        // Set initial state
        switchToCustomerMode()
    }

    private fun switchToCustomerMode() {
        isCustomerMode = true
        binding.layoutCustomerForm.visibility = android.view.View.VISIBLE
        binding.layoutVendorForm.visibility = android.view.View.GONE
        
        // Update tab appearance
        binding.btnCustomerTab.setTextColor(resources.getColor(com.example.eato.R.color.eato_tab_selected, null))
        binding.btnCustomerTab.setTypeface(null, android.graphics.Typeface.BOLD)
        binding.btnVendorTab.setTextColor(resources.getColor(com.example.eato.R.color.eato_tab_unselected, null))
        binding.btnVendorTab.setTypeface(null, android.graphics.Typeface.NORMAL)
    }

    private fun switchToVendorMode() {
        isCustomerMode = false
        binding.layoutCustomerForm.visibility = android.view.View.GONE
        binding.layoutVendorForm.visibility = android.view.View.VISIBLE
        
        // Update tab appearance
        binding.btnVendorTab.setTextColor(resources.getColor(com.example.eato.R.color.eato_tab_selected, null))
        binding.btnVendorTab.setTypeface(null, android.graphics.Typeface.BOLD)
        binding.btnCustomerTab.setTextColor(resources.getColor(com.example.eato.R.color.eato_tab_unselected, null))
        binding.btnCustomerTab.setTypeface(null, android.graphics.Typeface.NORMAL)
    }

    private fun toggleCustomerPasswordVisibility() {
        isCustomerPasswordVisible = !isCustomerPasswordVisible
        if (isCustomerPasswordVisible) {
            binding.etCustomerPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.ivCustomerPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility)
        } else {
            binding.etCustomerPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.ivCustomerPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility_off)
        }
        binding.etCustomerPassword.setSelection(binding.etCustomerPassword.text.length)
    }

    private fun toggleVendorPasswordVisibility() {
        isVendorPasswordVisible = !isVendorPasswordVisible
        if (isVendorPasswordVisible) {
            binding.etVendorPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.ivVendorPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility)
        } else {
            binding.etVendorPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.ivVendorPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility_off)
        }
        binding.etVendorPassword.setSelection(binding.etVendorPassword.text.length)
    }

    private fun handleLogin() {
        if (isCustomerMode) {
            handleCustomerLogin()
        } else {
            handleVendorLogin()
        }
    }

    private fun handleCustomerLogin() {
        val email = binding.etCustomerEmail.text.toString().trim()
        val password = binding.etCustomerPassword.text.toString().trim()

        if (!ValidationUtils.isValidEmail(email)) {
            binding.etCustomerEmail.error = "Valid email is required"
            binding.etCustomerEmail.requestFocus()
            return
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.etCustomerPassword.error = "Password is required"
            binding.etCustomerPassword.requestFocus()
            return
        }

        performLogin(email, password)
    }

    private fun handleVendorLogin() {
        val email = binding.etVendorEmail.text.toString().trim()
        val password = binding.etVendorPassword.text.toString().trim()

        if (!ValidationUtils.isValidEmail(email)) {
            binding.etVendorEmail.error = "Valid email is required"
            binding.etVendorEmail.requestFocus()
            return
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.etVendorPassword.error = "Password is required"
            binding.etVendorPassword.requestFocus()
            return
        }

        // Check if it's a predefined vendor email
        if (!VendorEmails.isVendorEmail(email)) {
            binding.etVendorEmail.error = "Invalid vendor email. Use predefined emails."
            binding.etVendorEmail.requestFocus()
            return
        }

        performLogin(email, password)
    }

    private fun performLogin(email: String, password: String) {
        // Show loading state
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Signing in..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        // Fetch user document from Firestore
                        firestore.collection("users")
                            .document(firebaseUser.uid)
                            .get()
                            .addOnSuccessListener { document ->
                                if (document.exists()) {
                                    val user = document.toObject(User::class.java)
                                    if (user != null) {
                                        // Navigate based on role
                                        when (user.role) {
                                            "vendor" -> {
                                                Toast.makeText(this, "Welcome back, Vendor!", Toast.LENGTH_SHORT).show()
                                                startActivity(Intent(this, BrowseStallsActivity::class.java))
                                            }
                                            "customer" -> {
                                                Toast.makeText(this, "Welcome back, Customer!", Toast.LENGTH_SHORT).show()
                                                startActivity(Intent(this, BrowseStallsActivity::class.java))
                                            }
                                            else -> {
                                                Toast.makeText(this, "Invalid user role", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        finish()
                                    } else {
                                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
                                        resetLoginButton()
                                    }
                                } else {
                                    Toast.makeText(this, "User document not found", Toast.LENGTH_SHORT).show()
                                    resetLoginButton()
                                }
                            }
                            .addOnFailureListener { e ->
                                // If Firebase fails, check local storage
                                val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
                                val localEmail = prefs.getString("user_email", "")
                                val localName = prefs.getString("user_name", "")
                                
                                if (localEmail == email && !localName.isNullOrEmpty()) {
                                    // User exists locally, navigate to main screen
                                    Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, com.example.eato.ui.main.MainActivity::class.java))
                                    finish()
                                } else {
                                    Toast.makeText(this, "Failed to fetch user data: ${e.message}", Toast.LENGTH_SHORT).show()
                                    resetLoginButton()
                                }
                            }
                    }
                } else {
                    val errorMessage = when {
                        task.exception?.message?.contains("password is invalid") == true -> 
                            "Invalid password"
                        task.exception?.message?.contains("no user record") == true -> 
                            "No account found with this email"
                        task.exception?.message?.contains("network") == true -> 
                            "Network error. Please check your connection"
                        else -> "Login failed: ${task.exception?.message}"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                    resetLoginButton()
                }
            }
    }

    private fun resetLoginButton() {
        binding.btnLogin.isEnabled = true
        binding.btnLogin.text = "Log in"
    }
}
