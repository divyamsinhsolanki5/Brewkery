package com.example.brewkery.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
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
import com.example.brewkery.data.Option
import com.example.brewkery.viewmodel.BrewkeryViewModel
import com.example.brewkery.viewmodel.CartItem
import com.example.brewkery.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    itemId: String,
    viewModel: BrewkeryViewModel,
    onBackClick: () -> Unit
) {
    LaunchedEffect(itemId) {
        viewModel.fetchItemDetail(itemId)
    }

    val detailState by viewModel.itemDetailState.collectAsState()
    val primaryOrange = Color(0xFFD35400)
    val selectedBg = Color(0xFFFAF0E6)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ITEM CUSTOMIZER", fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorite", tint = Color.Red)
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = detailState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryOrange)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(state.message, color = Color.Red, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.fetchItemDetail(itemId) },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryOrange)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
            is UiState.Success -> {
                val item = state.data

                val sizes = item.customizations.sizes.ifEmpty {
                    listOf(Option(name = "Regular", priceModifier = 0.0, default = true))
                }

                var selectedSize by remember(item.id) {
                    mutableStateOf(sizes.firstOrNull { it.default } ?: sizes.first())
                }
                var selectedMilk by remember(item.id) {
                    mutableStateOf(item.customizations.milkOptions?.firstOrNull { it.default } ?: item.customizations.milkOptions?.firstOrNull())
                }
                var selectedSugar by remember(item.id) {
                    mutableStateOf(item.customizations.sugarLevels?.firstOrNull() ?: "")
                }
                var quantity by remember { mutableStateOf(1) }

                val calculatedPrice = (item.finalPrice +
                        selectedSize.finalPriceModifier +
                        (selectedMilk?.finalPriceModifier ?: 0.0)) * quantity

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Image with Badge[cite: 33, 37, 38]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        AsyncImage(
                            model = item.finalImageUrl,
                            contentDescription = item.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        if (!item.badge.isNullOrBlank()) {
                            Surface(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .align(Alignment.TopStart),
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.75f)
                            ) {
                                Text(
                                    item.badge.uppercase(),
                                    color = Color(0xFFFFB300),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                item.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "$${String.format("%.2f", item.finalPrice)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryOrange
                            )
                        }

                        if (item.description.isNotBlank()) {
                            Text(
                                item.description,
                                color = Color.Gray,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        // Key Ingredients[cite: 32, 33, 37, 38]
                        if (item.ingredients.isNotEmpty()) {
                            Text(
                                "KEY INGREDIENTS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            LazyRow(modifier = Modifier.padding(vertical = 8.dp)) {
                                items(item.ingredients) { ing ->
                                    Surface(
                                        modifier = Modifier.padding(end = 8.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE5E5E5))
                                    ) {
                                        Text(
                                            ing,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontSize = 12.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }
                        }

                        // Size Selection Card Container[cite: 33, 37, 38]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFEBEBEB))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    "Size Selection",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    sizes.forEach { size ->
                                        val isSelected = selectedSize.displayName == size.displayName
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) primaryOrange else Color(0xFFE5E5E5),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .background(
                                                    color = if (isSelected) selectedBg else Color.White,
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .clickable { selectedSize = size }
                                                .padding(vertical = 12.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    size.displayName,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) primaryOrange else Color(0xFF2B2B2B)
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = if (size.finalPriceModifier > 0.0) "+$${String.format("%.2f", size.finalPriceModifier)}" else "+$0.00",
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) primaryOrange else Color.Gray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Milk Options / Spreads Card Container[cite: 33, 37, 38]
                        item.customizations.milkOptions?.let { milks ->
                            if (milks.isNotEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFEBEBEB))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            "Milk Options / Spreads",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            milks.forEach { milk ->
                                                val isSelected = selectedMilk?.displayName == milk.displayName
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .border(
                                                            width = if (isSelected) 1.5.dp else 1.dp,
                                                            color = if (isSelected) primaryOrange else Color(0xFFE5E5E5),
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .background(
                                                            color = if (isSelected) selectedBg else Color.White,
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { selectedMilk = milk }
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        milk.displayName,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) primaryOrange else Color(0xFF2B2B2B)
                                                    )
                                                    Text(
                                                        text = if (milk.finalPriceModifier > 0.0) "+$${String.format("%.2f", milk.finalPriceModifier)}" else "+$0.00",
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) primaryOrange else Color.Gray
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Sugar Levels Card Container
                        item.customizations.sugarLevels?.let { sugars ->
                            if (sugars.isNotEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFFEBEBEB))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            "Sugar Levels / Serving",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            sugars.forEach { sugar ->
                                                val isSelected = selectedSugar == sugar
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .border(
                                                            width = if (isSelected) 1.5.dp else 1.dp,
                                                            color = if (isSelected) primaryOrange else Color(0xFFE5E5E5),
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .background(
                                                            color = if (isSelected) selectedBg else Color.White,
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { selectedSugar = sugar }
                                                        .padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        sugar,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) primaryOrange else Color.Black
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Bottom Actions (Quantity Selector + Add to Cart Button)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(1.dp, Color.LightGray, shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    "$quantity",
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { quantity++ },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Button(
                                onClick = {
                                    viewModel.addToCart(
                                        CartItem(
                                            id = item.id,
                                            name = item.name,
                                            price = item.finalPrice + selectedSize.finalPriceModifier + (selectedMilk?.finalPriceModifier ?: 0.0),
                                            size = selectedSize.displayName,
                                            milk = selectedMilk?.displayName,
                                            sugar = selectedSugar.ifBlank { null },
                                            quantity = quantity
                                        )
                                    )
                                    onBackClick()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "Add to Cart • $${String.format("%.2f", calculatedPrice)}",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


