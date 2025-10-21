Eato — App flow, features, and implementation guide (Markdown)

Below is a detailed, structured Markdown file you can drop into your project as EATO_SPEC.md. It contains: app flow, features, data models, navigation, and full, copy-pasteable Android (Kotlin + XML) code for a working prototype covering:

Login / registration (separate user & vendor screens)

Customer side: browse stalls, view menu, add to cart, prices

Cart screen with calculated amount

User profile (username + location enablement)

Payment screen with simulated payment method

Orders screen: current order with status, previous orders, recommendations

Persistent UI: home, cart, logout, profile visible; hamburger menu with Orders/help

A simple vendor-update simulator that updates order status and notifies user (local notifications)

This is a prototype meant for Android Studio (Kotlin, view-based XML). It uses in-memory repositories + SharedPreferences to keep things simple and runnable without a backend. You can later replace DataRepository with Firebase / server APIs.

Table of contents

App overview & user flows

Data models

Navigation & screens

Notifications & vendor updates (simulated)

Permissions & manifest entries

Gradle dependencies

Full code — Kotlin and XML files (copy into your Android project)

How to run & extend

1) App overview & user flows
Actors

Customer (User): browses stalls, places orders, pays (simulated), watches order status, picks up using OTP.

Vendor (Stall owner): (separate registration screen) — in this prototype, vendor updates are simulated by a background simulator. Real deployment: vendor app/UI would call API to update order status.

Major flows
A. Auth flow

Launch → check SharedPreferences for saved session.

If not signed in → LoginActivity with buttons to Register as User or Register as Vendor.

After login → MainActivity (customer view).

B. Browsing & ordering

Home / Stalls list shows all vendors (name, brief, open/closed).

Tap a stall → StallMenuActivity showing menu items with prices and + to add to cart.

Cart button (always visible in top bar) → CartActivity (list items, quantities, subtotal, tax, total). Proceed to PaymentActivity.

C. Payment & order placement

PaymentActivity: several payment options shown; one simulated method ("Simulate Payment") that will mark order as CONFIRMED and create a new Order in repository with status PLACED.

When order is placed the vendor update simulator will (after some delay) change status to PREPARING → READY and send notifications. User sees order status in OrdersActivity.

D. Order pickup

When vendor marks order READY, the user goes to vendor counter and provides OTP in vendor system (simulated). App would allow verification via OTP (not included here in vendor UI) — prototype stores OTP in order and lists it in order details for testing.

E. Profile & location

ProfileActivity shows logged-in username and lets user toggle "Enable Location" (requests location permission; stores value). This is needed for Geo-fencing later.

2) Data models (Kotlin classes)

User (id, username, email, isVendor flag)

Vendor (stallId, name, description, location)

MenuItem (id, name, price, description)

OrderItem (menuItem, quantity)

Order (orderId, userId, vendorId, items, total, status, createdAt, otp)

OrderStatus enum: PLACED, PREPARING, READY, COMPLETED, CANCELLED

All implemented in the models/ package.

3) Navigation & screens

Activities

LoginActivity — Login UI; navigates to registration screens

RegisterUserActivity, RegisterVendorActivity

MainActivity — hosts fragments and top bar; persistent cart/profile/logout buttons; navigation drawer (hamburger) to open Orders/help

StallMenuActivity — shows menu for chosen vendor

CartActivity — show cart + checkout button

PaymentActivity — simulate payment

ProfileActivity — show user info + location toggle

OrdersActivity — current orders, previous orders, recommendations

Fragments (inside MainActivity)

HomeFragment (stalls list)

Optionally RecommendationsFragment (simple recommendations based on past orders)

4) Notifications & vendor updates (simulated)

VendorUpdateSimulator is a Kotlin coroutine-run singleton that changes order status after delays and posts local Android notifications to the user via NotificationManager.

It demonstrates the flow: PLACED → after X secs → PREPARING → after Y secs → READY.

The Orders screen observes repository changes (simple LiveData / observer pattern in repo) and updates UI.

5) Permissions & manifest

INTERNET (for future real APIs)

ACCESS_FINE_LOCATION (for location toggle)

Notification channel creation in Application or MainActivity

Activities declared in manifest

6) Gradle dependencies

Add to module build.gradle (app):

plugins {
    id 'com.android.application'
    id 'kotlin-android'
}

android {
    compileSdk 34

    defaultConfig {
        applicationId "com.example.eato"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildFeatures {
        viewBinding true
    }
}

dependencies {
    implementation "org.jetbrains.kotlin:kotlin-stdlib:1.9.0"
    implementation 'androidx.core:core-ktx:1.11.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.9.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.1'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1'
    implementation 'com.squareup.moshi:moshi:1.15.0' // optional
}


Enable viewBinding to simplify UI code.

7) Full code — copy into Android Studio

Create packages:

com.example.eato (root)

com.example.eato.models

com.example.eato.repo

com.example.eato.ui and subpackages auth, main, order, cart, profile, vendor

Below are the essential files. For brevity: XML is minimal but functional.

1) AndroidManifest.xml
<manifest package="com.example.eato" xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET"/>
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>

    <application
        android:name=".EatoApp"
        android:allowBackup="true"
        android:label="Eato"
        android:theme="@style/Theme.AppCompat.Light.NoActionBar">
        <activity android:name=".ui.auth.RegisterVendorActivity"/>
        <activity android:name=".ui.auth.RegisterUserActivity"/>
        <activity android:name=".ui.auth.LoginActivity">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
        <activity android:name=".ui.main.MainActivity"/>
        <activity android:name=".ui.vendor.StallMenuActivity"/>
        <activity android:name=".ui.cart.CartActivity"/>
        <activity android:name=".ui.payment.PaymentActivity"/>
        <activity android:name=".ui.profile.ProfileActivity"/>
        <activity android:name=".ui.order.OrdersActivity"/>
    </application>
</manifest>

2) EatoApp.kt (application class for notifications)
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

3) Models (models/*.kt)

models/User.kt

package com.example.eato.models

data class User(
    val id: String,
    val username: String,
    val email: String,
    val isVendor: Boolean = false
)


models/MenuItem.kt

package com.example.eato.models

data class MenuItem(
    val id: String,
    val name: String,
    val description: String?,
    val price: Double
)


models/OrderItem.kt

package com.example.eato.models

data class OrderItem(
    val item: MenuItem,
    var qty: Int = 1
) {
    fun subtotal() = item.price * qty
}


models/Order.kt

package com.example.eato.models

import java.util.*

enum class OrderStatus { PLACED, PREPARING, READY, COMPLETED, CANCELLED }

data class Order(
    val orderId: String = UUID.randomUUID().toString(),
    val userId: String,
    val vendorId: String,
    val items: MutableList<OrderItem>,
    var total: Double,
    var status: OrderStatus = OrderStatus.PLACED,
    val createdAt: Long = System.currentTimeMillis(),
    val otp: String = (1000..9999).random().toString()
)

4) Repository & Cart Manager (repo/DataRepository.kt)
package com.example.eato.repo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.eato.models.*
import kotlinx.coroutines.*

object DataRepository {
    // sample stalls and menus
    data class Stall(val id: String, val name: String, val desc: String)

    private val stalls = listOf(
        Stall("stall1","Tasty Bites","Fast snacks and sandwiches"),
        Stall("stall2","Green Bowl","Healthy bowls & salads"),
        Stall("stall3","Pasta Hub","Pasta and Italian treats")
    )

    private val menus = mapOf(
        "stall1" to listOf(
            MenuItem("m1","Veg Sandwich","Toasted veg sandwich", 60.0),
            MenuItem("m2","Fries","Crunchy fries", 40.0)
        ),
        "stall2" to listOf(
            MenuItem("m3","Quinoa Bowl","Quinoa with veggies", 120.0),
            MenuItem("m4","Caesar Salad","Classic salad", 100.0)
        ),
        "stall3" to listOf(
            MenuItem("m5","Spaghetti","Tomato spaghetti", 150.0),
            MenuItem("m6","Penne Alfredo","Creamy penne", 160.0)
        )
    )

    fun getStalls() = stalls
    fun getMenuForStall(stallId: String) = menus[stallId] ?: emptyList()

    // Orders
    private val _orders = MutableLiveData<MutableList<Order>>(mutableListOf())
    val orders: LiveData<MutableList<Order>> = _orders

    fun placeOrder(order: Order) {
        _orders.value?.add(0, order)
        _orders.postValue(_orders.value)
        // simulate vendor updates via simulator
        VendorUpdateSimulator.enqueue(order)
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        val list = _orders.value ?: return
        val idx = list.indexOfFirst { it.orderId == orderId }
        if (idx >= 0) {
            list[idx].status = status
            _orders.postValue(list)
        }
    }

    // Simple user store (SharedPrefs used for session; repository holds sample users)
    private val users = mutableListOf<User>(
        User("u1", "alice", "alice@example.com"),
        User("u2", "bob", "bob@example.com")
    )

    fun registerUser(user: User) { users.add(user) }
    fun findUserByEmail(email: String) = users.find { it.email == email }
}


repo/CartManager.kt

package com.example.eato.repo

import com.example.eato.models.OrderItem
import com.example.eato.models.MenuItem

object CartManager {
    private val items = mutableListOf<OrderItem>()
    fun add(item: MenuItem, qty: Int = 1) {
        val existing = items.find { it.item.id == item.id }
        if (existing != null) existing.qty += qty else items.add(OrderItem(item, qty))
    }
    fun remove(itemId: String) { items.removeAll { it.item.id == itemId } }
    fun clear() = items.clear()
    fun items(): List<OrderItem> = items.toList()
    fun subtotal() = items.sumOf { it.subtotal() }
    fun totalWithTax(taxPercent: Double = 5.0) = subtotal() * (1 + taxPercent/100.0)
}


repo/VendorUpdateSimulator.kt

package com.example.eato.repo

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.eato.models.Order
import com.example.eato.models.OrderStatus
import kotlinx.coroutines.*

object VendorUpdateSimulator {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun enqueue(order: Order) {
        // simulate vendor preparing and then ready
        scope.launch {
            delay(3000) // 3 sec -> preparing
            DataRepository.updateOrderStatus(order.orderId, OrderStatus.PREPARING)
            notifyUser(order, "Your order is being prepared")
            delay(5000) // 5 sec -> ready
            DataRepository.updateOrderStatus(order.orderId, OrderStatus.READY)
            notifyUser(order, "Your order is ready for pickup. OTP: ${order.otp}")
        }
    }

    private fun notifyUser(order: Order, message: String) {
        // This will be called from coroutine; we need application context
        val ctx = AppContextHolder.appContext ?: return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val notification = NotificationCompat.Builder(ctx, "eato_orders")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Eato - Order ${order.orderId.take(6)}")
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        nm.notify(order.orderId.hashCode(), notification)
    }
}


repo/AppContextHolder.kt

package com.example.eato.repo

import android.content.Context

object AppContextHolder {
    var appContext: Context? = null
}


Remember to set AppContextHolder.appContext = applicationContext in EatoApp.onCreate() or MainActivity.onCreate().

5) Auth UI

ui/auth/LoginActivity.kt

package com.example.eato.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.eato.databinding.ActivityLoginBinding
import com.example.eato.models.User
import com.example.eato.repo.DataRepository
import com.example.eato.ui.main.MainActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            if (email.isEmpty() || username.isEmpty()) {
                Toast.makeText(this, "Enter username and email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            var user = DataRepository.findUserByEmail(email)
            if (user == null) {
                // quick-register
                user = User("u${System.currentTimeMillis()}", username, email)
                DataRepository.registerUser(user)
            }
            // save session
            val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
            prefs.edit().putString("user_email", user.email).putString("user_name", user.username).apply()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnRegisterUser.setOnClickListener {
            startActivity(Intent(this, RegisterUserActivity::class.java))
        }
        binding.btnRegisterVendor.setOnClickListener {
            startActivity(Intent(this, RegisterVendorActivity::class.java))
        }
    }
}


res/layout/activity_login.xml (via viewBinding generated ActivityLoginBinding)

<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
  xmlns:android="http://schemas.android.com/apk/res/android"
  xmlns:app="http://schemas.android.com/apk/res-auto"
  android:layout_width="match_parent"
  android:layout_height="match_parent"
  android:padding="16dp">

    <TextView
        android:id="@+id/tvTitle"
        android:text="Eato - Login / Quick Sign"
        android:textSize="20sp"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <EditText
        android:id="@+id/etUsername"
        android:hint="Username"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="16dp"/>

    <EditText
        android:id="@+id/etEmail"
        android:hint="Email"
        android:inputType="textEmailAddress"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toBottomOf="@id/etUsername"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="8dp"/>

    <Button
        android:id="@+id/btnLogin"
        android:text="Login / Continue"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toBottomOf="@id/etEmail"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="12dp"/>

    <Button
        android:id="@+id/btnRegisterUser"
        android:text="Register as User"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toBottomOf="@id/btnLogin"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="12dp"/>

    <Button
        android:id="@+id/btnRegisterVendor"
        android:text="Register as Vendor"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintTop_toBottomOf="@id/btnRegisterUser"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="8dp"/>
</androidx.constraintlayout.widget.ConstraintLayout>


ui/auth/RegisterUserActivity.kt and RegisterVendorActivity.kt are similar — they create user object and save to DataRepository and SharedPreferences.

6) MainActivity.kt (persistent header + bottom nav + drawer)

ui/main/MainActivity.kt

package com.example.eato.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eato.R
import com.example.eato.databinding.ActivityMainBinding
import com.example.eato.repo.AppContextHolder
import com.example.eato.repo.CartManager
import com.example.eato.repo.DataRepository
import com.example.eato.ui.cart.CartActivity
import com.example.eato.ui.order.OrdersActivity
import com.example.eato.ui.profile.ProfileActivity
import com.example.eato.ui.vendor.StallsAdapter

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private var username = "Guest"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppContextHolder.appContext = applicationContext

        val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
        username = prefs.getString("user_name", "Guest") ?: "Guest"
        binding.tvHeaderTitle.text = "Welcome, $username"

        // Drawer
        drawerToggle = ActionBarDrawerToggle(this, binding.drawerLayout, R.string.open, R.string.close)
        binding.drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_orders -> startActivity(Intent(this, OrdersActivity::class.java))
                R.id.nav_help -> {} // fake help
            }
            binding.drawerLayout.close()
            true
        }

        // Buttons always visible: cart, profile, logout
        binding.btnCart.setOnClickListener { startActivity(Intent(this, CartActivity::class.java)) }
        binding.btnProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
        binding.btnLogout.setOnClickListener {
            val prefs = getSharedPreferences("eato_prefs", MODE_PRIVATE)
            prefs.edit().clear().apply()
            finish()
        }

        // show stalls list in RecyclerView
        val stalls = DataRepository.getStalls()
        binding.recyclerStalls.layoutManager = LinearLayoutManager(this)
        binding.recyclerStalls.adapter = StallsAdapter(stalls) { stall ->
            val intent = Intent(this, com.example.eato.ui.vendor.StallMenuActivity::class.java)
            intent.putExtra("stallId", stall.id)
            intent.putExtra("stallName", stall.name)
            startActivity(intent)
        }

        // Observe orders to update header badge
        DataRepository.orders.observe(this, Observer { orders ->
            val active = orders.count { it.status != com.example.eato.models.OrderStatus.COMPLETED && it.status != com.example.eato.models.OrderStatus.CANCELLED }
            binding.tvOrdersCount.isVisible = active > 0
            binding.tvOrdersCount.text = active.toString()
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (drawerToggle.onOptionsItemSelected(item)) return true
        return super.onOptionsItemSelected(item)
    }
}


res/layout/activity_main.xml

<?xml version="1.0" encoding="utf-8"?>
<androidx.drawerlayout.widget.DrawerLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/drawerLayout"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <LinearLayout android:orientation="vertical" android:layout_width="match_parent" android:layout_height="match_parent">
        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="56dp"
            android:background="?attr/colorPrimary"
            android:padding="8dp">

            <TextView
                android:id="@+id/tvHeaderTitle"
                android:text="Welcome"
                android:textColor="#fff"
                android:textSize="18sp"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent"/>

            <ImageButton
                android:id="@+id/btnCart"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:src="@android:drawable/ic_menu_save"
                android:contentDescription="Cart"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintTop_toTopOf="parent"/>

            <TextView
                android:id="@+id/tvOrdersCount"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0"
                android:background="@android:drawable/btn_default_small"
                android:visibility="gone"
                app:layout_constraintEnd_toStartOf="@id/btnCart"
                app:layout_constraintTop_toTopOf="parent"
                android:padding="4dp"/>
            <ImageButton
                android:id="@+id/btnProfile"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:src="@android:drawable/ic_menu_myplaces"
                android:contentDescription="Profile"
                app:layout_constraintEnd_toStartOf="@id/tvOrdersCount"
                app:layout_constraintTop_toTopOf="parent" />

            <ImageButton
                android:id="@+id/btnLogout"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:src="@android:drawable/ic_lock_power_off"
                android:contentDescription="Logout"
                app:layout_constraintEnd_toStartOf="@id/btnProfile"
                app:layout_constraintTop_toTopOf="parent" />

        </androidx.constraintlayout.widget.ConstraintLayout>

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/recyclerStalls"
            android:layout_width="match_parent"
            android:layout_height="match_parent"/>
    </LinearLayout>

    <com.google.android.material.navigation.NavigationView
        android:id="@+id/navView"
        android:layout_width="wrap_content"
        android:layout_height="match_parent