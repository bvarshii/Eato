package com.example.eato.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    onBackClick: () -> Unit,
    currentOrders: List<OrderDisplayItem>,
    previousOrders: List<OrderDisplayItem>
) {
    var selectedTab by remember { mutableStateOf("Current Orders") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
    ) {
        // Top Bar
        TopAppBar(
            title = {
                Text(
                    text = "Orders",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF6B46C1)
            )
        )
        
        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TabButton(
                text = "Current Orders",
                isSelected = selectedTab == "Current Orders",
                onClick = { selectedTab = "Current Orders" }
            )
            TabButton(
                text = "Previous Orders",
                isSelected = selectedTab == "Previous Orders",
                onClick = { selectedTab = "Previous Orders" }
            )
        }
        
        // Orders List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            val orders = if (selectedTab == "Current Orders") currentOrders else previousOrders
            
            if (orders.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == "Current Orders") 
                                "No current orders" 
                            else 
                                "No previous orders",
                            fontSize = 16.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            } else {
                items(orders) { order ->
                    OrderCard(order = order)
                }
            }
        }
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF6B46C1) else Color(0xFFF3F4F6)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color(0xFF6B7280),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun OrderCard(order: OrderDisplayItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Order Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.orderName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D1B69)
                )
                
                StatusBadge(status = order.status)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Order Details
            Text(
                text = "Order ID: ${order.orderId}",
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            )
            
            if (order.otp != null) {
                Text(
                    text = "OTP: ${order.otp}",
                    fontSize = 14.sp,
                    color = Color(0xFF6B46C1),
                    fontWeight = FontWeight.Bold
                )
            }
            
            Text(
                text = "Date: ${order.date}",
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Items List
            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.name} x${item.quantity}",
                        fontSize = 14.sp,
                        color = Color(0xFF2D1B69)
                    )
                    Text(
                        text = "₹${item.totalPrice.toInt()}",
                        fontSize = 14.sp,
                        color = Color(0xFF6B46C1),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D1B69)
                )
                Text(
                    text = "₹${order.totalAmount.toInt()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6B46C1)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val backgroundColor = when (status) {
        "Placed" -> Color(0xFFFFD700) // Yellow
        "Preparing" -> Color(0xFF4CAF50) // Green
        "Ready" -> Color(0xFF2196F3) // Blue
        "Delivered" -> Color(0xFF9E9E9E) // Gray
        else -> Color(0xFF6B7280)
    }
    
    Box(
        modifier = Modifier
            .background(
                backgroundColor,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

data class OrderDisplayItem(
    val orderId: String,
    val orderName: String,
    val date: String,
    val totalAmount: Double,
    val status: String,
    val items: List<OrderItemDisplay>,
    val otp: String? = null
)

data class OrderItemDisplay(
    val name: String,
    val quantity: Int,
    val totalPrice: Double
)
