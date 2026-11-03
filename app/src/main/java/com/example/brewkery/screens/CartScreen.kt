package com.example.brewkery.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.brewkery.viewmodel.BrewkeryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: BrewkeryViewModel,
    onBackClick: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val storeInfo = viewModel.storeInfo
    val primaryColor = Color(0xFFD35400)

    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryFee = storeInfo?.deliveryFee ?: 2.50
    val taxRate = storeInfo?.estTaxRate ?: 0.08
    val taxAmount = subtotal * taxRate
    val totalPayable = subtotal + deliveryFee + taxAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("YOUR CART", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (cartItems.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearCart() }) {
                            Text("Clear Cart", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Button(
                    onClick = {
                        viewModel.placeOrder()
                        onOrderPlaced()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🔒 Place Order Now • $${String.format("%.2f", totalPayable)}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Your cart is empty", color = Color.Gray, fontSize = 15.sp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBF9)),
                            border = BorderStroke(1.dp, Color(0xFFEBEBEB)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    val details = listOfNotNull(item.size, item.milk, item.sugar).joinToString(" • ")
                                    if (details.isNotEmpty()) {
                                        Text(details, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                                    }
                                    Text(
                                        "$${String.format("%.2f", item.price * item.quantity)}",
                                        fontWeight = FontWeight.Bold,
                                        color = primaryColor,
                                        fontSize = 14.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .background(Color(0xFFFBECE2), shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { viewModel.updateQuantity(item, false) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Text(
                                        "${item.quantity}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    IconButton(
                                        onClick = { viewModel.updateQuantity(item, true) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Subtotal summary card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                    border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Subtotal", color = Color.Gray, fontSize = 13.sp)
                            Text("$${String.format("%.2f", subtotal)}", fontSize = 13.sp)
                        }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Delivery Fee", color = Color.Gray, fontSize = 13.sp)
                            Text("$${String.format("%.2f", deliveryFee)}", fontSize = 13.sp)
                        }
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Est. Tax (${(taxRate * 100).toInt()}%)", color = Color.Gray, fontSize = 13.sp)
                            Text("$${String.format("%.2f", taxAmount)}", fontSize = 13.sp)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFE0E0E0))
                        Row(
                            Modifier.fillMaxWidth(),
                            Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Payable", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "$${String.format("%.2f", totalPayable)}",
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryColor,
                                fontSize = 17.sp
                            )
                        }
                    }
                }
            }
        }
    }
}