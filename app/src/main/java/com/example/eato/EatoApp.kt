package com.example.eato

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class EatoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "eato_orders",
                "Order updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Order status updates from vendors"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }
}
