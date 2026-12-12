package com.example.brewkery.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.brewkery.viewmodel.BrewkeryViewModel
import com.example.brewkery.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    viewModel: BrewkeryViewModel,
    onItemClick: (String) -> Unit,
    onCartClick: () -> Unit
) {
    val menuState by viewModel.menuState.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()

    var selectedCategoryId by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    val primaryOrange = Color(0xFFD35400)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Fresh Roast & Bakes", fontSize = 12.sp, color = Color.Gray)
                        Text("Brewkery Artisans", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(36.dp)
                            .background(Color.Black, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("BK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                actions = {
                    IconButton(onClick = onCartClick) {
                        BadgedBox(
                            badge = {
                                if (cartItems.isNotEmpty()) {
                                    Badge(containerColor = primaryOrange) {
                                        Text(cartItems.sumOf { it.quantity }.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Cart", tint = Color.Black)
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                val totalQty = cartItems.sumOf { it.quantity }
                val subtotal = cartItems.sumOf { it.price * it.quantity }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { onCartClick() },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF140F0B)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(primaryOrange, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$totalQty", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("View Your Cart", color = Color.LightGray, fontSize = 11.sp)
                                Text("$${String.format("%.2f", subtotal)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                        Text("Proceed to Checkout →", color = Color(0xFFFFB300), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    ) { paddingValues ->
        when (val state = menuState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryOrange)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = Color.Red)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.fetchMenu() }) { Text("Retry") }
                    }
                }
            }
            is UiState.Success -> {
                val data = state.data
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF5EE)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🛵", fontSize = 26.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("STORE INFO •", color = primaryOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("Delivery in ${data.storeInfo?.deliveryEstimate ?: "20 - 30 mins"}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("$${data.storeInfo?.deliveryFee ?: 2.50} flat fee", color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, Color(0xFFE2D6CB), shape = RoundedCornerShape(12.dp))
                                        .background(Color.White, shape = RoundedCornerShape(12.dp))
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(data.storeInfo?.openStatus ?: "Open", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search roast, cold brew, pastry...", color = Color.Gray, fontSize = 13.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFAFAFA),
                                unfocusedContainerColor = Color(0xFFFAFAFA),
                                unfocusedBorderColor = Color(0xFFEBEBEB)
                            ),
                            singleLine = true
                        )
                    }

                    item {
                        LazyRow(modifier = Modifier.padding(vertical = 10.dp)) {
                            item {
                                Surface(
                                    modifier = Modifier.padding(end = 8.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selectedCategoryId == "all") Color.Black else Color(0xFFF3F3F3),
                                    onClick = { selectedCategoryId = "all" }
                                ) {
                                    Text(
                                        text = "All Items",
                                        color = if (selectedCategoryId == "all") Color.White else Color.Black,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            items(data.categories) { category ->
                                val isSelected = selectedCategoryId.equals(category.id, ignoreCase = true) ||
                                        selectedCategoryId.equals(category.name, ignoreCase = true)
                                Surface(
                                    modifier = Modifier.padding(end = 8.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color.Black else Color(0xFFF3F3F3),
                                    onClick = { selectedCategoryId = category.id }
                                ) {
                                    Text(
                                        text = "${category.icon} ${category.name}",
                                        color = if (isSelected) Color.White else Color.Black,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Flexible match logic category mate:
                    val itemsToDisplay = data.items.filter { item ->
                        val cat = item.finalCategory.lowercase().replace("_", "").replace("-", "").replace(" ", "")
                        val targetCat = selectedCategoryId.lowercase().replace("_", "").replace("-", "").replace(" ", "")

                        val matchesCategory = if (selectedCategoryId == "all") {
                            true
                        } else {
                            cat.contains(targetCat) || targetCat.contains(cat)
                        }
                        val matchesSearch = item.name.contains(searchQuery, ignoreCase = true)
                        matchesCategory && matchesSearch
                    }

                    items(itemsToDisplay) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onItemClick(item.id) },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFEBEBEB)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = item.finalImageUrl,
                                    contentDescription = item.name,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (!item.badge.isNullOrBlank()) {
                                        Text(
                                            item.badge.uppercase(),
                                            color = primaryOrange,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        "⭐ ${item.rating} (${item.finalRatingCount})",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "$${String.format("%.2f", item.finalPrice)}",
                                            fontWeight = FontWeight.Bold,
                                            color = primaryOrange,
                                            fontSize = 15.sp
                                        )
                                        Button(
                                            onClick = { onItemClick(item.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("+ Customize", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    }
}
