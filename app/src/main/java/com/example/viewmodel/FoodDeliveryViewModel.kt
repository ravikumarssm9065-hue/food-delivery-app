package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CartItem
import com.example.data.FoodDish
import com.example.data.FoodDeliveryRepository
import com.example.data.OrderHistory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoodDeliveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FoodDeliveryRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = FoodDeliveryRepository(database.dao())
    }

    // Auth State
    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail.asStateFlow()

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName.asStateFlow()

    // Menu Filtering State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Database Streams
    val cartItems: StateFlow<List<CartItem>> = repository.allCartItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val ordersList: StateFlow<List<OrderHistory>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Last Placed Order details (for the Success screen)
    private val _lastPlacedOrder = MutableStateFlow<OrderHistory?>(null)
    val lastPlacedOrder: StateFlow<OrderHistory?> = _lastPlacedOrder.asStateFlow()

    // Real-time Global Order Status Progress (1: Placed & Reviewing, 2: Crafting/Preparing, 3: Out for Delivery, 4: Delivered)
    private val _deliveryProgressState = MutableStateFlow(1)
    val deliveryProgressState: StateFlow<Int> = _deliveryProgressState.asStateFlow()

    // Estimated minutes left logic synced across views
    private val _estimatedMinutesLeft = MutableStateFlow(25)
    val estimatedMinutesLeft: StateFlow<Int> = _estimatedMinutesLeft.asStateFlow()

    // In-memory User Registry
    private val userRegistry = mutableMapOf<String, Pair<String, String>>(
        "guest@delicious.com" to Pair("Gourmet Lover", "demo1234"),
        "ravi@fooding.com" to Pair("Ravi Kumar", "owner123")
    )

    // Auth Actions
    fun registerNewUser(email: String, name: String, password: String): Boolean {
        val normalizedEmail = email.trim().lowercase()
        if (userRegistry.containsKey(normalizedEmail)) {
            return false
        }
        userRegistry[normalizedEmail] = Pair(name.trim(), password)
        return true
    }

    fun verifyLogin(email: String, password: String): Boolean {
        val normalizedEmail = email.trim().lowercase()
        val user = userRegistry[normalizedEmail]
        return user != null && user.second == password
    }

    fun resetUserPassword(email: String, newPassword: String): Boolean {
        val normalizedEmail = email.trim().lowercase()
        val user = userRegistry[normalizedEmail]
        if (user != null) {
            userRegistry[normalizedEmail] = Pair(user.first, newPassword)
            return true
        }
        userRegistry[normalizedEmail] = Pair(normalizedEmail.substringBefore("@"), newPassword)
        return true
    }

    fun loginUser(email: String, name: String) {
        val normalizedEmail = email.trim().lowercase()
        _userEmail.value = normalizedEmail
        val registeredName = userRegistry[normalizedEmail]?.first ?: name.ifBlank { email.substringBefore("@") }
        _userName.value = registeredName
    }

    fun logout() {
        _userEmail.value = null
        _userName.value = null
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // Menu actions
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    // Cart actions
    fun addDishToCart(dish: FoodDish) {
        viewModelScope.launch {
            val currentItems = cartItems.value
            val existingItem = currentItems.find { it.id == dish.id }
            if (existingItem != null) {
                repository.updateCartItem(existingItem.copy(quantity = existingItem.quantity + 1))
            } else {
                repository.insertCartItem(
                    CartItem(
                        id = dish.id,
                        name = dish.name,
                        category = dish.category,
                        price = dish.price,
                        quantity = 1,
                        imageUrl = dish.emoji
                    )
                )
            }
        }
    }

    fun incrementCartItem(item: CartItem) {
        viewModelScope.launch {
            repository.updateCartItem(item.copy(quantity = item.quantity + 1))
        }
    }

    fun decrementCartItem(item: CartItem) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                repository.updateCartItem(item.copy(quantity = item.quantity - 1))
            } else {
                repository.deleteCartItem(item.id)
            }
        }
    }

    fun removeCartItem(item: CartItem) {
        viewModelScope.launch {
            repository.deleteCartItem(item.id)
        }
    }

    // Place Order Flow
    fun placeOrder(cardHolder: String, cardNumber: String) {
        val currentItems = cartItems.value
        if (currentItems.isEmpty()) return

        val itemsSummary = currentItems.joinToString(", ") { "${it.quantity}x ${it.name}" }
        val itemCount = currentItems.sumOf { it.quantity }
        val subtotal = currentItems.sumOf { it.price * it.quantity }
        val tax = subtotal * 0.08
        val deliveryFee = 3.99
        val totalAmount = subtotal + tax + deliveryFee

        val newOrder = OrderHistory(
            timestamp = System.currentTimeMillis(),
            totalAmount = totalAmount,
            itemCount = itemCount,
            status = "Order Placed",
            itemsSummary = itemsSummary
        )

        _deliveryProgressState.value = 1
        _estimatedMinutesLeft.value = 25

        viewModelScope.launch {
            repository.insertOrder(newOrder)
            _lastPlacedOrder.value = newOrder
            repository.clearCart()

            // Coroutine background loop for real-time order status tracking updates
            launch {
                kotlinx.coroutines.delay(4500)
                _deliveryProgressState.value = 2 // Preparing
                _estimatedMinutesLeft.value = 18
                repository.insertOrder(newOrder.copy(status = "Preparing"))

                kotlinx.coroutines.delay(5500)
                _deliveryProgressState.value = 3 // Out for Delivery
                _estimatedMinutesLeft.value = 9
                repository.insertOrder(newOrder.copy(status = "Out for Delivery"))

                kotlinx.coroutines.delay(6500)
                _deliveryProgressState.value = 4 // Delivered
                _estimatedMinutesLeft.value = 0
                repository.insertOrder(newOrder.copy(status = "Delivered"))
            }
        }
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrder.value = null
        _deliveryProgressState.value = 1
        _estimatedMinutesLeft.value = 25
    }
}
