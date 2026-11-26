package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey val cartKey: String,
    val productId: String,
    val variant: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_items")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderNumber: String,
    val customerName: String,
    val phone: String,
    val city: String,
    val address: String,
    val paymentMethod: String,
    val subtotalSar: Double,
    val discountSar: Double,
    val totalSar: Double,
    val itemCount: Int,
    val itemsSummary: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_favorite_ads")
data class LocalFavoriteAdEntity(
    @PrimaryKey val adId: String,
    val savedAt: Long = System.currentTimeMillis()
)
