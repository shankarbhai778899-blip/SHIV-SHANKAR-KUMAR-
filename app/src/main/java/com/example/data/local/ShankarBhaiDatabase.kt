package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CartItemEntity
import com.example.data.model.CatalogItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.SubCategory
import com.example.data.model.UserProfileEntity
import com.example.data.model.UserRole

@Database(
    entities = [
        CatalogItemEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShankarBhaiDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: ShankarBhaiDatabase? = null

        fun getInstance(context: Context): ShankarBhaiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShankarBhaiDatabase::class.java,
                    "shankarbhai_delivery.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedCatalogData {
    fun initialCatalog(): List<CatalogItemEntity> = listOf(
        // FOOD ITEMS
        CatalogItemEntity(
            id = "food_biryani",
            name = "Shahi Hyderabadi Dum Biryani",
            hindiName = "शाही दम बिरयानी",
            description = "Fragrant saffron basmati rice slow-cooked with marinated paneer/spices, served hot with mint raita & salan.",
            category = ProductCategory.FOOD.name,
            subCategory = SubCategory.NORTH_INDIAN.name,
            priceInr = 219,
            originalPriceInr = 279,
            rating = 4.8f,
            prepMinutes = 8,
            isVeg = true,
            availableSizes = "",
            badgeText = "10 Min Bestseller",
            imageKey = "food_feast"
        ),
        CatalogItemEntity(
            id = "food_paneer_thali",
            name = "Butter Paneer & Garlic Naan Thali",
            hindiName = "बटर पनीर नान थाली",
            description = "Rich creamy tomato-cashew butter paneer gravy with 2 crisp tandoori garlic naans, jeera rice & gulab jamun.",
            category = ProductCategory.FOOD.name,
            subCategory = SubCategory.NORTH_INDIAN.name,
            priceInr = 249,
            originalPriceInr = 320,
            rating = 4.7f,
            prepMinutes = 9,
            isVeg = true,
            availableSizes = "",
            badgeText = "Chef Special",
            imageKey = "food_feast"
        ),
        CatalogItemEntity(
            id = "food_masala_dosa",
            name = "Crispy Mysore Masala Dosa",
            hindiName = "क्रिस्पी मसाला डोसा",
            description = "Golden ghee-roasted dosa stuffed with spiced potato masala, served with coconut chutney & hot sambar.",
            category = ProductCategory.FOOD.name,
            subCategory = SubCategory.SOUTH_INDIAN.name,
            priceInr = 129,
            originalPriceInr = 169,
            rating = 4.6f,
            prepMinutes = 7,
            isVeg = true,
            availableSizes = "",
            badgeText = "Hot & Fresh",
            imageKey = "food_feast"
        ),
        CatalogItemEntity(
            id = "food_momos",
            name = "Steamed Darjeeling Momos (8 Pcs)",
            hindiName = "स्टीम्ड मोमोज़",
            description = "Juicy hand-folded vegetable & paneer dumplings served piping hot with fiery red chili garlic chutney.",
            category = ProductCategory.FOOD.name,
            subCategory = SubCategory.FAST_FOOD.name,
            priceInr = 99,
            originalPriceInr = 139,
            rating = 4.5f,
            prepMinutes = 6,
            isVeg = true,
            availableSizes = "",
            badgeText = "Under ₹100",
            imageKey = "food_feast"
        ),
        CatalogItemEntity(
            id = "food_chicken_tikka_bowl",
            name = "Smoky Chicken Tikka Rice Bowl",
            hindiName = "चिकन टिक्का बाउल",
            description = "Char-grilled boneless chicken tikka cubes tossed in makhani gravy over aromatic herb pulao.",
            category = ProductCategory.FOOD.name,
            subCategory = SubCategory.NORTH_INDIAN.name,
            priceInr = 269,
            originalPriceInr = 349,
            rating = 4.8f,
            prepMinutes = 10,
            isVeg = false,
            availableSizes = "",
            badgeText = "High Protein",
            imageKey = "food_feast"
        ),
        CatalogItemEntity(
            id = "food_gulab_lassi",
            name = "Kesar Pista Lassi & Jalebi Combo",
            hindiName = "केसर लस्सी और जलेबी",
            description = "Thick chilled saffron-pistachio clay-cup lassi paired with crisp hot pure-ghee kesar jalebi.",
            category = ProductCategory.FOOD.name,
            subCategory = SubCategory.SWEETS.name,
            priceInr = 149,
            originalPriceInr = 199,
            rating = 4.9f,
            prepMinutes = 5,
            isVeg = true,
            availableSizes = "",
            badgeText = "Sweet Craving",
            imageKey = "food_feast"
        ),

        // CLOTHES ITEMS
        CatalogItemEntity(
            id = "cloth_indigo_kurta",
            name = "Men's Pure Cotton Indigo Kurta",
            hindiName = "पुरुषों का कॉटन कुर्ता",
            description = "Breathable handloom-finish indigo cotton kurta with mandarin collar, ideal for festive and daily wear.",
            category = ProductCategory.CLOTHES.name,
            subCategory = SubCategory.MEN.name,
            priceInr = 699,
            originalPriceInr = 1299,
            rating = 4.7f,
            prepMinutes = 8,
            isVeg = true,
            availableSizes = "S,M,L,XL,XXL",
            badgeText = "46% OFF",
            imageKey = "fashion_wear"
        ),
        CatalogItemEntity(
            id = "cloth_denim_jacket",
            name = "Men's Classic Washed Denim Jacket",
            hindiName = "डेनिम जैकेट",
            description = "Sturdy 12oz indigo washed denim trucker jacket with twin chest pockets and brushed brass buttons.",
            category = ProductCategory.CLOTHES.name,
            subCategory = SubCategory.MEN.name,
            priceInr = 1199,
            originalPriceInr = 2199,
            rating = 4.6f,
            prepMinutes = 9,
            isVeg = true,
            availableSizes = "M,L,XL",
            badgeText = "Trending",
            imageKey = "fashion_wear"
        ),
        CatalogItemEntity(
            id = "cloth_emerald_kurti",
            name = "Women's Embroidered Emerald Kurti",
            hindiName = "महिलाओं की एम्ब्रॉयडर्ड कुर्ती",
            description = "Festive emerald green rayon-silk kurti with intricate gold zari neckline embroidery and 3/4th sleeves.",
            category = ProductCategory.CLOTHES.name,
            subCategory = SubCategory.WOMEN.name,
            priceInr = 849,
            originalPriceInr = 1599,
            rating = 4.9f,
            prepMinutes = 8,
            isVeg = true,
            availableSizes = "S,M,L,XL",
            badgeText = "Festive Pick",
            imageKey = "fashion_wear"
        ),
        CatalogItemEntity(
            id = "cloth_floral_anarkali",
            name = "Women's Cotton Blend Anarkali Set",
            hindiName = "अनारकली सूट सेट",
            description = "Flared breathable ethnic kurta paired with matching palazzo pants and lightweight printed dupatta.",
            category = ProductCategory.CLOTHES.name,
            subCategory = SubCategory.WOMEN.name,
            priceInr = 1099,
            originalPriceInr = 1999,
            rating = 4.7f,
            prepMinutes = 10,
            isVeg = true,
            availableSizes = "S,M,L,XL",
            badgeText = "10 Min Try & Buy",
            imageKey = "fashion_wear"
        ),
        CatalogItemEntity(
            id = "cloth_kids_tee",
            name = "Kids' Printed Safari Cotton T-Shirt",
            hindiName = "बच्चों की कॉटन टी-शर्ट",
            description = "Ultra-soft 100% combed cotton crew-neck tee in cheerful saffron print, gentle on sensitive skin.",
            category = ProductCategory.CLOTHES.name,
            subCategory = SubCategory.KIDS.name,
            priceInr = 349,
            originalPriceInr = 599,
            rating = 4.8f,
            prepMinutes = 7,
            isVeg = true,
            availableSizes = "2-3Y,4-5Y,6-7Y,8-9Y",
            badgeText = "Soft Cotton",
            imageKey = "fashion_wear"
        ),
        CatalogItemEntity(
            id = "cloth_kids_ethnic",
            name = "Kids' Festive Kurta Pajama Set",
            hindiName = "बच्चों का कुर्ता सेट",
            description = "Comfortable silk-blend festive kurta and white drawstring pajama set for celebrations.",
            category = ProductCategory.CLOTHES.name,
            subCategory = SubCategory.KIDS.name,
            priceInr = 599,
            originalPriceInr = 999,
            rating = 4.7f,
            prepMinutes = 8,
            isVeg = true,
            availableSizes = "2-3Y,4-5Y,6-7Y,8-9Y",
            badgeText = "40% OFF",
            imageKey = "fashion_wear"
        )
    )

    fun defaultProfile(): UserProfileEntity = UserProfileEntity(
        id = 1,
        fullName = "Aarav Sharma",
        phone = "+91 98765 43210",
        email = "shankarbhai778899@gmail.com",
        savedAddress = "Flat 304, Shanti Niketan, Civil Lines",
        landmark = "Near Central Market Gate 2",
        distanceKm = 2.4,
        activeRole = UserRole.CUSTOMER.name
    )

    fun initialOrders(): List<OrderEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            OrderEntity(
                id = "ord_live_1042",
                orderCode = "SB-1042",
                customerName = "Aarav Sharma",
                customerPhone = "+91 98765 43210",
                deliveryAddress = "Flat 304, Shanti Niketan, Civil Lines",
                distanceKm = 2.4,
                itemsSummary = "1x Shahi Hyderabadi Dum Biryani, 1x Men's Pure Cotton Indigo Kurta (L)",
                totalItems = 2,
                subtotalInr = 918,
                deliveryFeeInr = 0,
                totalInr = 918,
                paymentMethod = PaymentMethod.UPI_ONLINE.name,
                paymentTypeLabel = "Prepaid",
                paymentStatus = PaymentStatus.PAID.name,
                upiReference = "UPI-SB994821",
                status = OrderStatus.OUT_FOR_DELIVERY.name,
                etaMinutes = 6,
                deliveryPartnerName = "Raju Yadav",
                deliveryPartnerPhone = "+91 98110 22445",
                createdAtMillis = now - 6 * 60 * 1000L,
                updatedAtMillis = now - 2 * 60 * 1000L
            ),
            OrderEntity(
                id = "ord_past_1039",
                orderCode = "SB-1039",
                customerName = "Aarav Sharma",
                customerPhone = "+91 98765 43210",
                deliveryAddress = "Flat 304, Shanti Niketan, Civil Lines",
                distanceKm = 2.4,
                itemsSummary = "2x Crispy Mysore Masala Dosa, 1x Kids' Printed Safari Cotton T-Shirt (4-5Y)",
                totalItems = 3,
                subtotalInr = 607,
                deliveryFeeInr = 0,
                totalInr = 607,
                paymentMethod = PaymentMethod.CASH_ON_DELIVERY.name,
                paymentTypeLabel = "Cash",
                paymentStatus = PaymentStatus.PAID.name,
                upiReference = "COD-SETTLED",
                status = OrderStatus.DELIVERED.name,
                etaMinutes = 0,
                deliveryPartnerName = "Raju Yadav",
                deliveryPartnerPhone = "+91 98110 22445",
                createdAtMillis = now - 26 * 60 * 60 * 1000L,
                updatedAtMillis = now - 25 * 60 * 60 * 1000L
            )
        )
    }
}
