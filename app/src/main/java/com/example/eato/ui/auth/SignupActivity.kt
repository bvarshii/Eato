package com.example.eato.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.eato.databinding.ActivitySignupBinding
import com.example.eato.data.VendorEmails
import com.example.eato.models.User
import com.example.eato.utils.ValidationUtils
import com.example.eato.ui.compose.BrowseStallsActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Password visibility toggle
        binding.ivPasswordToggle.setOnClickListener {
            togglePasswordVisibility()
        }

        binding.ivConfirmPasswordToggle.setOnClickListener {
            toggleConfirmPasswordVisibility()
        }

        // Terms checkbox click
        binding.cbTerms.setOnClickListener {
            // Checkbox state is automatically handled
        }

        // Sign up button
        binding.btnSignup.setOnClickListener {
            handleSignup()
        }

        // Footer text click to go to login
        binding.tvLoginLink.setOnClickListener {
            finish() // Go back to login activity
        }
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        if (isPasswordVisible) {
            binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.ivPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility)
        } else {
            binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.ivPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility_off)
        }
        binding.etPassword.setSelection(binding.etPassword.text.length)
    }

    private fun toggleConfirmPasswordVisibility() {
        isConfirmPasswordVisible = !isConfirmPasswordVisible
        if (isConfirmPasswordVisible) {
            binding.etConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.ivConfirmPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility)
        } else {
            binding.etConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.ivConfirmPasswordToggle.setImageResource(com.example.eato.R.drawable.ic_visibility_off)
        }
        binding.etConfirmPassword.setSelection(binding.etConfirmPassword.text.length)
    }

    private fun handleSignup() {
        val fullName = binding.etFullName.text.toString().trim()
        val phoneNumber = binding.etPhoneNumber.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // Validation
        if (!ValidationUtils.isNotEmpty(fullName)) {
            binding.etFullName.error = "Full name is required"
            binding.etFullName.requestFocus()
            return
        }

        if (!ValidationUtils.isValidPhoneNumber(phoneNumber)) {
            binding.etPhoneNumber.error = "Valid phone number is required"
            binding.etPhoneNumber.requestFocus()
            return
        }

        if (!ValidationUtils.isValidEmail(email)) {
            binding.etEmail.error = "Valid email is required"
            binding.etEmail.requestFocus()
            return
        }

        if (!ValidationUtils.isValidPassword(password)) {
            binding.etPassword.error = "Password must be at least 6 characters"
            binding.etPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            binding.etConfirmPassword.error = "Passwords do not match"
            binding.etConfirmPassword.requestFocus()
            return
        }

        if (!binding.cbTerms.isChecked) {
            Toast.makeText(this, "Please agree to Terms & Conditions", Toast.LENGTH_SHORT).show()
            return
        }

        // Determine user role based on email
        val role = if (VendorEmails.isVendorEmail(email)) "vendor" else "customer"

        // Show loading state
        binding.btnSignup.isEnabled = false
        binding.btnSignup.text = "Creating Account..."

        // Create Firebase user
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        // Create user document in Firestore
                        val user = User(
                            uid = firebaseUser.uid,
                            name = fullName,
                            phone = phoneNumber,
                            email = email,
                            role = role
                        )

                        firestore.collection("users")
                            .document(firebaseUser.uid)
                            .set(user)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    this,
                                    "Account created successfully! Welcome ${if (role == "vendor") "Vendor" else "Customer"}!",
                                    Toast.LENGTH_LONG
                                ).show()
                                
                                // Navigate to BrowseStallsActivity
                                startActivity(Intent(this, BrowseStallsActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this,
                                    "Failed to save user data: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                                resetSignupButton()
                            }
                    }
                } else {
                    val errorMessage = when {
                        task.exception?.message?.contains("email address is already in use") == true -> 
                            "Email is already registered"
                        task.exception?.message?.contains("password is too weak") == true -> 
                            "Password is too weak"
                        else -> "Signup failed: ${task.exception?.message}"
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                    resetSignupButton()
                }
            }
    }

    private fun resetSignupButton() {
        binding.btnSignup.isEnabled = true
        binding.btnSignup.text = "Sign up"
    }
}
