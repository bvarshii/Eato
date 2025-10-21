package com.example.eato.models

import com.example.eato.R

data class MenuItem(
    val id: String,
    val name: String,
    val price: Double,
    val imageResource: Int = R.drawable.ic_launcher_foreground, // Default image
    val description: String = "",
    val category: String = "Main"
)