package com.example.eato.models

data class Stall(
    val id: String,
    val name: String,
    val email: String,
    val caption: String,
    val menuItems: List<MenuItem>
)
