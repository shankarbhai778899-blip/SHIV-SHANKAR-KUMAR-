package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SeedCatalogData
import com.example.data.model.CartItemEntity
import com.example.data.model.CatalogItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.SubCategory
import com.example.data.model.UserProfileEntity
import com.example.data.model.UserRole
import com.example.data.repository.ShankarBhaiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Success(val items: List<CatalogItemEntity>) : CatalogUiState
}

data class AddressPreset(
    val label: String,
    val address: String,
    val landmark: String,
    val distanceKm: Double
)

class ShankarBhaiViewModel(
    private val repository: ShankarBhaiRepository
) : ViewModel() {

    val addressPresets: List<AddressPreset> = listOf(
        AddressPreset("Home • 2.4 km", "Flat 304, Shanti Niketan, Civil Lines", "Near Central Market Gate 2", 2.4),
        AddressPreset("Office • 6.8 km", "Plot 19, Tech Park Phase 1, Station Road", "Opposite Metro Pillar 14", 6.8),
        AddressPreset("Family • 12.5 km", "B-42, Rajendra Nagar, Outer Ring Road", "Behind City Hospital", 12.5),
        AddressPreset("Outskirts • 18.2 km", "Green Valley Farms, Highway Sector 9", "Outside 15 KM Zone (Test)", 18.2)
    )

    val catalogItems: StateFlow<List<CatalogItemEntity>> = repository.catalogItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalogUiState: StateFlow<CatalogUiState> = repository.catalogItems
        .combine(MutableStateFlow(Unit)) { items, _ ->
            if (items.isEmpty()) CatalogUiState.Loading else CatalogUiState.Success(items)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogUiState.Loading)

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity> = repository.userProfile
        .combine(MutableStateFlow(Unit)) { profile, _ ->
            profile ?: SeedCatalogData.defaultProfile()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedCatalogData.defaultProfile())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _lastPlacedOrderId = MutableStateFlow<String?>(null)
    val lastPlacedOrderId: StateFlow<String?> = _lastPlacedOrderId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrderId.value = null
    }

    fun addToCart(item: CatalogItemEntity, selectedSize: String = "") {
        viewModelScope.launch {
            repository.addToCart(item, selectedSize)
            val sizeTag = if (selectedSize.isNotBlank()) " ($selectedSize)" else ""
            _snackbarMessage.value = "Added ${item.name}$sizeTag to basket"
        }
    }

    fun updateCartQuantity(cartItem: CartItemEntity, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItem, newQuantity)
        }
    }

    fun selectAddressPreset(preset: AddressPreset) {
        viewModelScope.launch {
            repository.updateDeliveryAddress(preset.address, preset.landmark, preset.distanceKm)
            val msg = if (preset.distanceKm <= 15.0) {
                "Delivery address updated (${preset.distanceKm} km • Within 15 KM Zone)"
            } else {
                "Address is ${preset.distanceKm} km away — outside 15 KM express zone"
            }
            _snackbarMessage.value = msg
        }
    }

    fun saveProfile(
        fullName: String,
        phone: String,
        email: String,
        address: String,
        landmark: String,
        distanceKm: Double
    ) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveProfile(
                current.copy(
                    fullName = fullName.trim().ifBlank { current.fullName },
                    phone = phone.trim().ifBlank { current.phone },
                    email = email.trim().ifBlank { current.email },
                    savedAddress = address.trim().ifBlank { current.savedAddress },
                    landmark = landmark.trim().ifBlank { current.landmark },
                    distanceKm = distanceKm.coerceIn(0.2, 30.0)
                )
            )
            _snackbarMessage.value = "Account profile saved"
        }
    }

    fun switchRole(role: UserRole) {
        viewModelScope.launch {
            repository.updateRole(role)
            _snackbarMessage.value = "Switched to ${role.title}"
        }
    }

    fun placeOrder(paymentMethod: PaymentMethod, upiTxnRef: String) {
        viewModelScope.launch {
            val result = repository.placeOrder(
                profile = userProfile.value,
                cart = cartItems.value,
                paymentMethod = paymentMethod,
                upiTxnRef = upiTxnRef
            )
            result.onSuccess { order ->
                _lastPlacedOrderId.value = order.id
                _snackbarMessage.value = "Order ${order.orderCode} placed! Admin notified."
            }.onFailure { error ->
                _snackbarMessage.value = error.message ?: "Unable to place order"
            }
        }
    }

    fun reorder(order: OrderEntity) {
        viewModelScope.launch {
            repository.reorderItems(order, catalogItems.value)
            _snackbarMessage.value = "Items from ${order.orderCode} added to basket"
        }
    }

    // ADMIN ACTIONS
    fun adminAcceptOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.adminAcceptOrder(order)
            _snackbarMessage.value = "Accepted ${order.orderCode}"
        }
    }

    fun adminMarkPreparing(order: OrderEntity) {
        viewModelScope.launch {
            repository.adminMarkPreparing(order)
            _snackbarMessage.value = "${order.orderCode} marked Packing / Preparing"
        }
    }

    fun adminDispatchToPartner(order: OrderEntity, partnerName: String = "Raju Yadav") {
        viewModelScope.launch {
            repository.adminAssignAndDispatch(order, partnerName)
            _snackbarMessage.value = "${order.orderCode} dispatched to $partnerName"
        }
    }

    fun adminRejectOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.adminRejectOrder(order)
            _snackbarMessage.value = "Order ${order.orderCode} cancelled"
        }
    }

    fun adminVerifyPayment(order: OrderEntity) {
        viewModelScope.launch {
            repository.adminVerifyPayment(order)
            _snackbarMessage.value = "Payment confirmed for ${order.orderCode}"
        }
    }

    fun toggleCatalogStock(item: CatalogItemEntity) {
        viewModelScope.launch {
            repository.toggleCatalogStock(item)
            _snackbarMessage.value = if (item.inStock) "${item.name} marked Out of Stock" else "${item.name} is back In Stock"
        }
    }

    fun addCatalogProduct(
        name: String,
        hindiName: String,
        category: ProductCategory,
        subCategory: SubCategory,
        priceInr: Int,
        description: String,
        isVeg: Boolean
    ) {
        if (name.isBlank() || priceInr <= 0) return
        viewModelScope.launch {
            repository.addCatalogProduct(name, hindiName, category, subCategory, priceInr, description, isVeg)
            _snackbarMessage.value = "Added $name to ShankarBhai catalog"
        }
    }

    // DELIVERY PARTNER ACTIONS
    fun partnerPickUpOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.partnerPickUpOrder(order)
            _snackbarMessage.value = "Picked up ${order.orderCode} — Out for Delivery!"
        }
    }

    fun partnerMarkDelivered(order: OrderEntity) {
        viewModelScope.launch {
            repository.partnerMarkDelivered(order)
            _snackbarMessage.value = "${order.orderCode} delivered successfully!"
        }
    }

    companion object {
        fun factory(repository: ShankarBhaiRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ShankarBhaiViewModel(repository) as T
                }
            }
    }
}
