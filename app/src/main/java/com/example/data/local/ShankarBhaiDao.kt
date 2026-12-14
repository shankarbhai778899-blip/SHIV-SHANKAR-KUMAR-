package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CartItemEntity
import com.example.data.model.CatalogItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items ORDER BY category ASC, rating DESC")
    fun observeAllItems(): Flow<List<CatalogItemEntity>>

    @Query("SELECT COUNT(*) FROM catalog_items")
    suspend fun countItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CatalogItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: CatalogItemEntity)

    @Query("UPDATE catalog_items SET inStock = :inStock WHERE id = :itemId")
    suspend fun updateStock(itemId: String, inStock: Boolean)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY id ASC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND selectedSize = :selectedSize LIMIT 1")
    suspend fun findCartItem(productId: String, selectedSize: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :cartId")
    suspend fun updateQuantity(cartId: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :cartId")
    suspend fun deleteCartItem(cartId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrderById(orderId: String): Flow<OrderEntity?>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(orders: List<OrderEntity>)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status, etaMinutes = :etaMinutes, deliveryPartnerName = :partnerName, deliveryPartnerPhone = :partnerPhone, updatedAtMillis = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderDispatch(
        orderId: String,
        status: String,
        etaMinutes: Int,
        partnerName: String,
        partnerPhone: String,
        updatedAt: Long
    )

    @Query("UPDATE orders SET status = :status, paymentStatus = :paymentStatus, etaMinutes = :etaMinutes, updatedAtMillis = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderCompletion(
        orderId: String,
        status: String,
        paymentStatus: String,
        etaMinutes: Int,
        updatedAt: Long
    )
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET activeRole = :role WHERE id = 1")
    suspend fun updateRole(role: String)

    @Query("UPDATE user_profile SET savedAddress = :address, landmark = :landmark, distanceKm = :distanceKm WHERE id = 1")
    suspend fun updateAddress(address: String, landmark: String, distanceKm: Double)
}
