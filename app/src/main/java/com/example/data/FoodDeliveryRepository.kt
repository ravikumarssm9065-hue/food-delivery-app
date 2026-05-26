package com.example.data

import kotlinx.coroutines.flow.Flow

class FoodDeliveryRepository(private val dao: FoodDeliveryDao) {

    val allCartItems: Flow<List<CartItem>> = dao.getAllCartItems()
    val allOrders: Flow<List<OrderHistory>> = dao.getAllOrders()

    suspend fun addToCart(dish: FoodDish) {
        // Check if existing item exists
        // Since we are running on flow, we can do it cleanly
        // Wait, since we are inside a coroutine, we can get current items or have Dao support it. Let's let the DB insert/update directly. Let's have a custom query or handle it inside repository.
        // Let's implement handles in ViewModel or here. ViewModel is excellent for fetching existing cart first or simply storing/updating. Let's do it in ViewModel so we don't have to block.
    }

    suspend fun insertCartItem(item: CartItem) {
        dao.insertCartItem(item)
    }

    suspend fun updateCartItem(item: CartItem) {
        dao.updateCartItem(item)
    }

    suspend fun deleteCartItem(id: String) {
        dao.deleteCartItem(id)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun insertOrder(order: OrderHistory) {
        dao.insertOrder(order)
    }
}
