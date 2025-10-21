package com.example.eato.ui.vendor

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.firebase.auth.FirebaseAuth

class VendorHomeActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        auth = FirebaseAuth.getInstance()
        
        // Create a simple layout programmatically
        val layout = ConstraintLayout(this)
        val textView = TextView(this).apply {
            text = "Welcome to Vendor Dashboard!\n\nThis is a placeholder screen for vendors.\n\nFeatures coming soon:\n• Manage menu items\n• View orders\n• Update order status\n• Analytics dashboard"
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
