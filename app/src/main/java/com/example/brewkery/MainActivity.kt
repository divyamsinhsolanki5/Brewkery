package com.example.brewkery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.brewkery.screens.CartScreen
import com.example.brewkery.screens.ItemDetailScreen
import com.example.brewkery.screens.MenuScreen
import com.example.brewkery.screens.OrderStatusScreen
import com.example.brewkery.ui.theme.BrewkeryTheme
import com.example.brewkery.viewmodel.BrewkeryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BrewkeryTheme {
                val navController = rememberNavController()
                val brewkeryViewModel: BrewkeryViewModel = viewModel()

                NavHost(
                    navController = navController,
                    startDestination = "menu"
                ) {
                    // Screen 1: Menu Catalog
                    composable("menu") {
                        MenuScreen(
                            viewModel = brewkeryViewModel,
                            onItemClick = { itemId ->
                                navController.navigate("detail/$itemId")
                            },
                            onCartClick = {
                                navController.navigate("cart")
                            }
                        )
                    }

                    // Screen 2: Item Detail & Customizer
                    composable(
                        route = "detail/{itemId}",
                        arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                        ItemDetailScreen(
                            itemId = itemId,
                            viewModel = brewkeryViewModel,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Screen 3: Cart & Checkout
                    composable("cart") {
                        CartScreen(
                            viewModel = brewkeryViewModel,
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onOrderPlaced = {
                                navController.navigate("order_status")
                            }
                        )
                    }

                    // Screen 4: Order Status
                    composable("order_status") {
                        OrderStatusScreen(
                            viewModel = brewkeryViewModel,
                            onBackToMenu = {
                                navController.navigate("menu") {
                                    popUpTo("menu") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}