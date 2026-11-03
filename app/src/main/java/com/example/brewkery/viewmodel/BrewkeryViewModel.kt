package com.example.brewkery.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.brewkery.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<out T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    val size: String,
    val milk: String?,
    val sugar: String?,
    var quantity: Int
)

class BrewkeryViewModel : ViewModel() {
    private val api = RetrofitClient.api

    // મેનૂ ડેટા સ્ટેટ (Screen 1)
    private val _menuState = MutableStateFlow<UiState<MenuResponse>>(UiState.Loading)
    val menuState: StateFlow<UiState<MenuResponse>> = _menuState

    // આઇટમ ડિટેલ સ્ટેટ (Screen 2)
    private val _itemDetailState = MutableStateFlow<UiState<ItemDetailResponse>>(UiState.Loading)
    val itemDetailState: StateFlow<UiState<ItemDetailResponse>> = _itemDetailState

    // કાર્ટ સ્ટેટ (Screen 3)
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    // ઓર્ડર ટિકિટ સ્ટેટ (Screen 4)
    private val _orderTicketId = MutableStateFlow<String?>(null)
    val orderTicketId: StateFlow<String?> = _orderTicketId

    var storeInfo: StoreInfo? = null

    init {
        fetchMenu()
    }

    fun fetchMenu() {
        viewModelScope.launch {
            _menuState.value = UiState.Loading
            try {
                val response = api.getMenu()
                storeInfo = response.storeInfo
                _menuState.value = UiState.Success(response)
            } catch (e: Exception) {
                _menuState.value = UiState.Error(e.localizedMessage ?: "નેટવર્ક એરર આવી છે.")
            }
        }
    }

    fun fetchItemDetail(id: String) {
        viewModelScope.launch {
            _itemDetailState.value = UiState.Loading
            try {
                // Jo id ma already .json aavtu hoy to clean karva mate
                val cleanId = id.removeSuffix(".json")
                val response = api.getItemDetail(cleanId)
                _itemDetailState.value = UiState.Success(response)
            } catch (e: Exception) {
                _itemDetailState.value = UiState.Error(e.localizedMessage ?: "Item load karvama error aavi.")
            }
        }
    }

    // કાર્ટમાં નવી વસ્તુ ઉમેરવી
    fun addToCart(item: CartItem) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst {
            it.id == item.id && it.size == item.size && it.milk == item.milk && it.sugar == item.sugar
        }
        if (index != -1) {
            current[index].quantity += item.quantity
        } else {
            current.add(item)
        }
        _cartItems.value = current
    }

    // પ્લસ / માઇનસ કરવું
    fun updateQuantity(cartItem: CartItem, isIncrement: Boolean) {
        val current = _cartItems.value.map {
            if (it == cartItem) {
                val newQty = if (isIncrement) it.quantity + 1 else it.quantity - 1
                it.copy(quantity = newQty)
            } else it
        }.filter { it.quantity > 0 }
        _cartItems.value = current
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    // ઓર્ડર ટિકિટ જનરેટ કરવી (Screen 4)
    fun placeOrder() {
        _orderTicketId.value = "BK-${(10000..99999).random()}"
    }

    fun resetOrder() {
        _orderTicketId.value = null
        clearCart()
    }
}