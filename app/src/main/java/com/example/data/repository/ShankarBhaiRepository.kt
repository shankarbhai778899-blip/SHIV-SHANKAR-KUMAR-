package com.example.data.repository

import com.example.data.local.SeedCatalogData
import com.example.data.local.ShankarBhaiDatabase
import com.example.data.model.CartItemEntity
import com.example.data.model.CatalogItemEntity
import com.example.data.model.EXPRESS_ETA_MINUTES
import com.example.data.model.MAX_DELIVERY_RADIUS_KM
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.SubCategory
import com.example.data.model.UserProfileEntity
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.math.roundToInt

class ShankarBhaiRepository(private val db: ShankarBhaiDatabase) {
    private val catalogDao = db.catalogDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val profileDao = db.userProfileDao()

    val catalogItems: Flow<List<CatalogItemEntity>> = catalogDao.observeAllItems()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.observeCartItems()
    val orders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()
    val userProfile: Flow<UserProfileEntity?> = profileDao.observeProfile()

    fun observeOrder(orderId: String): Flow<OrderEntity?> = orderDao.observeOrderById(orderId)

    suspend fun ensureSeeded() {
        if (catalogDao.countItems() == 0) {
            catalogDao.insertAll(SeedCatalogData.initialCatalog())
        }
        if (profileDao.getProfileOnce() == null) {
            profileDao.upsertProfile(SeedCatalogData.defaultProfile())
        }
        if (orderDao.countOrders() == 0) {
            orderDao.insertAll(SeedCatalogData.initialOrders())
        }
    }

    suspend fun addToCart(item: CatalogItemEntity, selectedSize: String) {
        if (!item.inStock) return
        val normalizedSize = if (item.sizeList.isNotEmpty()) {
            selectedSize.ifBlank { item.sizeList.first() }
        } else {
            ""
        }
        val existing = cartDao.findCartItem(item.id, normalizedSize)
        if (existing != null) {
            cartDao.updateQuantity(existing.id, existing.quantity + 1)
        } else {
            cartDao.upsertCartItem(
                CartItemEntity(
                    productId = item.id,
                    productName = item.name,
                    category = item.category,
                    selectedSize = normalizedSize,
                    unitPriceInr = item.priceInr,
                    quantity = 1,
                    imageKey = item.imageKey
                )
            )
        }
    }

    suspend fun updateCartQuantity(cartItem: CartItemEntity, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(cartItem.id)
        } else {
            cartDao.updateQuantity(cartItem.id, newQuantity)
        }
    }

    suspend fun placeOrder(
        profile: UserProfileEntity,
        cart: List<CartItemEntity>,
        paymentMethod: PaymentMethod,
        upiTxnRef: String
    ): Result<OrderEntity> {
        if (cart.isEmpty()) {
            return Result.failure(IllegalStateException("Your basket is empty."))
        }
        if (profile.distanceKm > MAX_DELIVERY_RADIUS_KM) {
            return Result.failure(
                IllegalArgumentException(
                    "Delivery is available within $MAX_DELIVERY_RADIUS_KM km only. Your selected address is ${profile.distanceKm} km away."
                )
            )
        }

        val subtotal = cart.sumOf { it.unitPriceInr * it.quantity }
        val deliveryFee = if (subtotal >= 299) 0 else 19
        val total = subtotal + deliveryFee
        val totalCount = cart.sumOf { it.quantity }
        val summary = cart.joinToString(", ") { item ->
            val sizeTag = if (item.selectedSize.isNotBlank()) " (${item.selectedSize})" else ""
            "${item.quantity}x ${item.productName}$sizeTag"
        }

        val now = System.currentTimeMillis()
        val shortCode = "SB-${(1050..9999).random()}"
        val eta = calculateEtaMinutes(profile.distanceKm)
        val paymentStatus = when (paymentMethod) {
            PaymentMethod.UPI_ONLINE, PaymentMethod.UPI_QR -> PaymentStatus.PAID
            PaymentMethod.CASH_ON_DELIVERY -> PaymentStatus.PENDING_COD
        }
        val cleanRef = when (paymentMethod) {
            PaymentMethod.CASH_ON_DELIVERY -> "COD-ON-DELIVERY"
            else -> upiTxnRef.ifBlank { "UPI-SB${(100000..999999).random()}" }
        }

        val order = OrderEntity(
            id = "ord_${UUID.randomUUID().toString().take(8)}",
            orderCode = shortCode,
            customerName = profile.fullName,
            customerPhone = profile.phone,
            deliveryAddress = "${profile.savedAddress} (${profile.landmark})",
            distanceKm = profile.distanceKm,
            itemsSummary = summary,
            totalItems = totalCount,
            subtotalInr = subtotal,
            deliveryFeeInr = deliveryFee,
            totalInr = total,
            paymentMethod = paymentMethod.name,
            paymentTypeLabel = paymentMethod.paymentTypeLabel,
            paymentStatus = paymentStatus.name,
            upiReference = cleanRef,
            status = OrderStatus.PLACED.name,
            etaMinutes = eta,
            deliveryPartnerName = "Awaiting Assignment",
            deliveryPartnerPhone = "+91 98110 22445",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        orderDao.insertOrder(order)
        cartDao.clearCart()
        return Result.success(order)
    }

    suspend fun reorderItems(order: OrderEntity, catalog: List<CatalogItemEntity>) {
        // Match catalog items mentioned in summary or add first matching popular items
        val matched = catalog.filter { item ->
            item.inStock && order.itemsSummary.contains(item.name, ignoreCase = true)
        }
        if (matched.isNotEmpty()) {
            matched.forEach { addToCart(it, it.sizeList.firstOrNull().orEmpty()) }
        }
    }

    suspend fun updateRole(role: UserRole) {
        profileDao.updateRole(role.name)
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        profileDao.upsertProfile(profile)
    }

    suspend fun updateDeliveryAddress(address: String, landmark: String, distanceKm: Double) {
        profileDao.updateAddress(address, landmark, distanceKm)
    }

    // ADMIN ACTIONS
    suspend fun adminAcceptOrder(order: OrderEntity) {
        orderDao.updateOrderDispatch(
            orderId = order.id,
            status = OrderStatus.ACCEPTED.name,
            etaMinutes = order.etaMinutes.coerceAtLeast(8),
            partnerName = "Raju Yadav",
            partnerPhone = "+91 98110 22445",
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun adminMarkPreparing(order: OrderEntity) {
        orderDao.updateOrderDispatch(
            orderId = order.id,
            status = OrderStatus.PREPARING.name,
            etaMinutes = order.etaMinutes.coerceAtLeast(7),
            partnerName = "Raju Yadav",
            partnerPhone = "+91 98110 22445",
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun adminAssignAndDispatch(order: OrderEntity, partnerName: String = "Raju Yadav") {
        orderDao.updateOrderDispatch(
            orderId = order.id,
            status = OrderStatus.OUT_FOR_DELIVERY.name,
            etaMinutes = calculateEtaMinutes(order.distanceKm).coerceAtMost(9),
            partnerName = partnerName,
            partnerPhone = "+91 98110 22445",
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun adminRejectOrder(order: OrderEntity) {
        orderDao.updateOrderCompletion(
            orderId = order.id,
            status = OrderStatus.REJECTED.name,
            paymentStatus = order.paymentStatus,
            etaMinutes = 0,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun adminVerifyPayment(order: OrderEntity) {
        orderDao.updateOrder(
            order.copy(
                paymentStatus = PaymentStatus.PAID.name,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleCatalogStock(item: CatalogItemEntity) {
        catalogDao.updateStock(item.id, !item.inStock)
    }

    suspend fun addCatalogProduct(
        name: String,
        hindiName: String,
        category: ProductCategory,
        subCategory: SubCategory,
        priceInr: Int,
        description: String,
        isVeg: Boolean
    ) {
        val id = "custom_${System.currentTimeMillis()}"
        catalogDao.insertItem(
            CatalogItemEntity(
                id = id,
                name = name.trim(),
                hindiName = hindiName.trim().ifBlank { name.trim() },
                description = description.trim().ifBlank { "Express 10-minute delivery item from ShankarBhai." },
                category = category.name,
                subCategory = subCategory.name,
                priceInr = priceInr,
                originalPriceInr = (priceInr * 1.25f).roundToInt(),
                rating = 4.7f,
                prepMinutes = 8,
                isVeg = isVeg,
                availableSizes = if (category == ProductCategory.CLOTHES) "S,M,L,XL" else "",
                badgeText = "New Arrival",
                imageKey = if (category == ProductCategory.FOOD) "food_feast" else "fashion_wear",
                inStock = true
            )
        )
    }

    // DELIVERY PARTNER ACTIONS
    suspend fun partnerPickUpOrder(order: OrderEntity) {
        orderDao.updateOrderDispatch(
            orderId = order.id,
            status = OrderStatus.OUT_FOR_DELIVERY.name,
            etaMinutes = calculateEtaMinutes(order.distanceKm).coerceAtMost(8),
            partnerName = if (order.deliveryPartnerName == "Awaiting Assignment") "Raju Yadav" else order.deliveryPartnerName,
            partnerPhone = "+91 98110 22445",
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun partnerMarkDelivered(order: OrderEntity) {
        orderDao.updateOrderCompletion(
            orderId = order.id,
            status = OrderStatus.DELIVERED.name,
            paymentStatus = PaymentStatus.PAID.name,
            etaMinutes = 0,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun calculateEtaMinutes(distanceKm: Double): Int {
        return when {
            distanceKm <= 5.0 -> EXPRESS_ETA_MINUTES
            distanceKm <= 10.0 -> 14
            else -> 18
        }
    }
}
