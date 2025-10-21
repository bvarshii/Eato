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
            MenuItem("m1","Veg Sandwich", 60.0, description = "Toasted veg sandwich"),
            MenuItem("m2","Fries", 40.0, description = "Crunchy fries")
        ),
        "stall2" to listOf(
            MenuItem("m3","Quinoa Bowl", 120.0, description = "Quinoa with veggies"),
            MenuItem("m4","Caesar Salad", 100.0, description = "Classic salad")
        ),
        "stall3" to listOf(
            MenuItem("m5","Spaghetti", 150.0, description = "Tomato spaghetti"),
            MenuItem("m6","Penne Alfredo", 160.0, description = "Creamy penne")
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
