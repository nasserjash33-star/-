package com.example.data

import com.example.data.local.CartEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.JashDao
import com.example.data.local.OrderEntity
import com.example.model.Product
import kotlinx.coroutines.flow.Flow

class JashRepository(private val dao: JashDao) {

    val allProducts: List<Product> = JashCatalog.products

    fun observeCart(): Flow<List<CartEntity>> = dao.observeCart()

    fun observeFavoriteIds(): Flow<List<String>> = dao.observeFavoriteIds()

    fun observeOrders(): Flow<List<OrderEntity>> = dao.observeOrders()

    suspend fun addToCart(productId: String, variant: String, quantityToAdd: Int = 1) {
        val key = "$productId::$variant"
        val existing = dao.getCartItem(key)
        val newQuantity = (existing?.quantity ?: 0) + quantityToAdd
        dao.upsertCartItem(
            CartEntity(
                cartKey = key,
                productId = productId,
                variant = variant,
                quantity = newQuantity.coerceAtMost(20)
            )
        )
    }

    suspend fun updateCartQuantity(cartKey: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            dao.deleteCartItem(cartKey)
        } else {
            val existing = dao.getCartItem(cartKey) ?: return
            dao.upsertCartItem(existing.copy(quantity = newQuantity.coerceAtMost(20)))
        }
    }

    suspend fun removeFromCart(cartKey: String) {
        dao.deleteCartItem(cartKey)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun toggleFavorite(productId: String) {
        if (dao.isFavorite(productId)) {
            dao.removeFavorite(productId)
        } else {
            dao.addFavorite(FavoriteEntity(productId = productId))
        }
    }

    suspend fun placeOrder(order: OrderEntity) {
        dao.insertOrder(order)
        dao.clearCart()
    }
}
