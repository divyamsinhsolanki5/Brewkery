package com.example.brewkery.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.brewkery.viewmodel.BrewkeryViewModel

@Composable
fun OrderStatusScreen(
    viewModel: BrewkeryViewModel,
    onBackToMenu: () -> Unit
) {
    val ticketId by viewModel.orderTicketId.collectAsState()
    val storeInfo = viewModel.storeInfo
    val primaryColor = Color(0xFFD35400)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color(0xFFFBF4ED), shape = CircleShape)
                    .border(2.dp, Color(0xFFE5A880), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("☕", fontSize = 42.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("ORDER DISPATCHED", color = primaryColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Brewing in Progress!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Your ticket was dispatched to our barista.", color = Color.Gray, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFECECEC)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ORDER TICKET", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Text(ticketId ?: "#BK-74921", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFEF3D6), shape = RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("PREPARING", color = Color(0xFFB7791F), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF0F0F0))

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Estimated Wait:", color = Color.Gray, fontSize = 13.sp)
                        Text(storeInfo?.deliveryEstimate ?: "20 - 30 minutes", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Status:", color = Color.Gray, fontSize = 13.sp)
                        Text("Barista accepted your order!", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.resetOrder()
                onBackToMenu()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Back to Menu", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}