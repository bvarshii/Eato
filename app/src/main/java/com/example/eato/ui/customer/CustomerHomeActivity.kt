package com.example.eato.ui.customer

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.firebase.auth.FirebaseAuth

class CustomerHomeActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        auth = FirebaseAuth.getInstance()
        
        // Create a simple layout programmatically
        val layout = ConstraintLayout(this)
        val textView = TextView(this).apply {
            text = "Welcome to Customer Dashboard!\n\nThis is a placeholder screen for customers.\n\nFeatures coming soon:\n• Browse food stalls\n• View menu items\n• Add to cart\n• Place orders\n• Track order status"
            textSize = 16f
            setPadding(32, 32, 32, 32)
            id = android.view.View.generateViewId()
        }
        
        layout.addView(textView)
        
        val params = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
        params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
        params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
        params.topMargin = 100
        
        textView.layoutParams = params
        
        setContentView(layout)
    }
}
