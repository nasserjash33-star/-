package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JashDao {

    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun observeCart(): Flow<List<CartEntity>>

    @Query("SELECT * FROM cart_items WHERE cartKey = :cartKey LIMIT 1")
    suspend fun getCartItem(cartKey: String): CartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartEntity)

    @Query("DELETE FROM cart_items WHERE cartKey = :cartKey")
    suspend fun deleteCartItem(cartKey: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    @Query("SELECT productId FROM favorite_items ORDER BY savedAt DESC")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_items WHERE productId = :productId)")
    suspend fun isFavorite(productId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorite_items WHERE productId = :productId")
    suspend fun removeFavorite(productId: String)

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("SELECT adId FROM local_favorite_ads ORDER BY savedAt DESC")
    fun observeLocalFavoriteAdIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM local_favorite_ads WHERE adId = :adId)")
    suspend fun isLocalFavoriteAd(adId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addLocalFavoriteAd(item: LocalFavoriteAdEntity)

    @Query("DELETE FROM local_favorite_ads WHERE adId = :adId")
    suspend fun removeLocalFavoriteAd(adId: String)
}
