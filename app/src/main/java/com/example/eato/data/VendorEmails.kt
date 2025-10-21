package com.example.eato.data

object VendorEmails {
    val emails = listOf(
        "burger@eato.com",
        "pizza@eato.com", 
        "sushi@eato.com",
        "coffee@eato.com",
        "vendor1@gmail.com",
        "vendor2@gmail.com",
        "vendor3@gmail.com"
    )
    
    fun isVendorEmail(email: String): Boolean {
        return emails.contains(email.lowercase())
    }
}
