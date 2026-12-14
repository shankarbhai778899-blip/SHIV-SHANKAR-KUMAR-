package com.example.data.model

enum class ProductCategory(val displayTitle: String, val hindiTitle: String) {
    FOOD("Food Delivery", "स्वादिष्ट खाना"),
    CLOTHES("Clothes Delivery", "शानदार कपड़े")
}

enum class SubCategory(
    val category: ProductCategory,
    val label: String
) {
    NORTH_INDIAN(ProductCategory.FOOD, "North Indian"),
    SOUTH_INDIAN(ProductCategory.FOOD, "South Indian"),
    FAST_FOOD(ProductCategory.FOOD, "Fast Food"),
    SWEETS(ProductCategory.FOOD, "Sweets & Drinks"),
    MEN(ProductCategory.CLOTHES, "Men"),
    WOMEN(ProductCategory.CLOTHES, "Women"),
    KIDS(ProductCategory.CLOTHES, "Kids")
}

enum class PaymentMethod(val label: String, val paymentTypeLabel: String) {
    UPI_ONLINE("UPI App (GPay / PhonePe / Paytm)", "Prepaid"),
    UPI_QR("Scan UPI QR Code", "Prepaid"),
    CASH_ON_DELIVERY("Cash on Delivery (COD)", "Cash")
}

enum class PaymentStatus(val label: String) {
    PAID("Paid (Prepaid)"),
    AWAITING_VERIFICATION("UPI Verification Pending"),
    PENDING_COD("Cash on Delivery")
}

enum class OrderStatus(val stepIndex: Int, val label: String, val hindiLabel: String) {
    PLACED(0, "Order Placed", "ऑर्डर प्राप्त"),
    ACCEPTED(1, "Accepted by Admin", "एडमिन द्वारा स्वीकृत"),
    PREPARING(2, "Packing / Preparing", "पैक हो रहा है"),
    OUT_FOR_DELIVERY(3, "Out for Delivery", "रास्ते में है"),
    DELIVERED(4, "Delivered", "डिलीवर हो गया"),
    REJECTED(-1, "Cancelled", "रद्द किया गया")
}

enum class UserRole(val title: String, val subtitle: String) {
    CUSTOMER("Customer App", "खाना और कपड़े ऑर्डर करें"),
    ADMIN("Admin Account", "ऑर्डर, पेमेंट और स्टॉक मैनेज करें"),
    DELIVERY_PARTNER("Delivery Partner", "पिकअप और होम डिलीवरी")
}

const val MAX_DELIVERY_RADIUS_KM = 15.0
const val EXPRESS_ETA_MINUTES = 10
