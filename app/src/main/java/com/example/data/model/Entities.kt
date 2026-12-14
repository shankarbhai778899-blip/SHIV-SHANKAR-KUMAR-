package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog_items")
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val hindiName: String,
    val description: String,
    val category: String,
    val subCategory: String,
    val priceInr: Int,
    val originalPriceInr: Int,
    val rating: Float,
    val prepMinutes: Int,
    val isVeg: Boolean,
    val availableSizes: String, // e.g. "S,M,L,XL" for clothes, "" for food
    val badgeText: String,
    val imageKey: String,
    val inStock: Boolean = true
) {
    val categoryEnum: ProductCategory
        get() = ProductCategory.entries.firstOrNull { it.name == category } ?: ProductCategory.FOOD

    val subCategoryEnum: SubCategory
        get() = SubCategory.entries.firstOrNull { it.name == subCategory } ?: SubCategory.NORTH_INDIAN

    val sizeList: List<String>
        get() = availableSizes.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val discountPercent: Int
        get() = if (originalPriceInr > priceInr && originalPriceInr > 0) {
            (((originalPriceInr - priceInr) * 100f) / originalPriceInr).toInt()
        } else 0
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val productName: String,
    val category: String,
    val selectedSize: String,
    val unitPriceInr: Int,
    val quantity: Int,
    val imageKey: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderCode: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val distanceKm: Double,
    val itemsSummary: String,
    val totalItems: Int,
    val subtotalInr: Int,
    val deliveryFeeInr: Int,
    val totalInr: Int,
    val paymentMethod: String,
    val paymentTypeLabel: String, // "Prepaid" or "Cash"
    val paymentStatus: String,
    val upiReference: String,
    val status: String,
    val etaMinutes: Int,
    val deliveryPartnerName: String,
    val deliveryPartnerPhone: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    val statusEnum: OrderStatus
        get() = OrderStatus.entries.firstOrNull { it.name == status } ?: OrderStatus.PLACED

    val paymentMethodEnum: PaymentMethod
        get() = PaymentMethod.entries.firstOrNull { it.name == paymentMethod } ?: PaymentMethod.CASH_ON_DELIVERY

    val paymentStatusEnum: PaymentStatus
        get() = PaymentStatus.entries.firstOrNull { it.name == paymentStatus } ?: PaymentStatus.PENDING_COD
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val phone: String,
    val email: String,
    val savedAddress: String,
    val landmark: String,
    val distanceKm: Double,
    val activeRole: String = UserRole.CUSTOMER.name
) {
    val activeRoleEnum: UserRole
        get() = UserRole.entries.firstOrNull { it.name == activeRole } ?: UserRole.CUSTOMER

    val isWithinDeliveryZone: Boolean
        get() = distanceKm in 0.1..MAX_DELIVERY_RADIUS_KM
}
