package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.CatalogItemEntity
import com.example.data.model.OrderStatus
import com.example.data.model.ProductCategory
import com.example.data.model.UserRole
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddressPickerBottomSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DeliveryPartnerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderTrackingDetailScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailBottomSheet
import com.example.ui.viewmodel.ShankarBhaiViewModel

const val ROUTE_HOME = "home"
const val ROUTE_FOOD = "food"
const val ROUTE_CLOTHES = "clothes"
const val ROUTE_ORDERS = "orders"
const val ROUTE_ACCOUNT = "account"
const val ROUTE_CART = "cart"
const val ROUTE_TRACKING = "tracking"

private data class CustomerNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val customerNavItems = listOf(
    CustomerNavItem(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    CustomerNavItem(ROUTE_FOOD, "Food", Icons.Filled.Fastfood, Icons.Outlined.Fastfood),
    CustomerNavItem(ROUTE_CLOTHES, "Clothes", Icons.Filled.Checkroom, Icons.Outlined.Checkroom),
    CustomerNavItem(ROUTE_ORDERS, "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    CustomerNavItem(ROUTE_ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun ShankarBhaiRoot(viewModel: ShankarBhaiViewModel) {
    val catalogItems by viewModel.catalogItems.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val lastPlacedOrderId by viewModel.lastPlacedOrderId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var selectedProduct by remember { mutableStateOf<CatalogItemEntity?>(null) }
    var showAddressPicker by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(lastPlacedOrderId) {
        lastPlacedOrderId?.let { orderId ->
            viewModel.clearLastPlacedOrder()
            navController.navigate("$ROUTE_TRACKING/$orderId") {
                popUpTo(ROUTE_HOME)
            }
        }
    }

    val activeOrder = orders.firstOrNull {
        it.statusEnum != OrderStatus.DELIVERED && it.statusEnum != OrderStatus.REJECTED
    }

    val totalCartCount = cartItems.sumOf { it.quantity }
    val totalCartPrice = cartItems.sumOf { it.unitPriceInr * it.quantity }

    val handleIncrementProduct: (CatalogItemEntity) -> Unit = { item ->
        val existing = cartItems.firstOrNull { it.productId == item.id }
        if (existing != null) {
            viewModel.updateCartQuantity(existing, existing.quantity + 1)
        } else {
            viewModel.addToCart(item, item.sizeList.firstOrNull().orEmpty())
        }
    }
    val handleDecrementProduct: (CatalogItemEntity) -> Unit = { item ->
        val existing = cartItems.firstOrNull { it.productId == item.id }
        if (existing != null) {
            viewModel.updateCartQuantity(existing, existing.quantity - 1)
        }
    }
    val handleQuickAdd: (CatalogItemEntity) -> Unit = { item ->
        if (item.sizeList.isNotEmpty()) {
            selectedProduct = item
        } else {
            viewModel.addToCart(item)
        }
    }

    when (userProfile.activeRoleEnum) {
        UserRole.ADMIN -> {
            BackHandler { viewModel.switchRole(UserRole.CUSTOMER) }
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    AdminScreen(
                        orders = orders,
                        catalogItems = catalogItems,
                        onAcceptOrder = viewModel::adminAcceptOrder,
                        onRejectOrder = viewModel::adminRejectOrder,
                        onMarkPreparing = viewModel::adminMarkPreparing,
                        onDispatchToPartner = { order -> viewModel.adminDispatchToPartner(order) },
                        onVerifyPayment = viewModel::adminVerifyPayment,
                        onToggleStock = viewModel::toggleCatalogStock,
                        onAddProduct = viewModel::addCatalogProduct,
                        onSwitchRole = viewModel::switchRole
                    )
                }
            }
        }

        UserRole.DELIVERY_PARTNER -> {
            BackHandler { viewModel.switchRole(UserRole.CUSTOMER) }
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    DeliveryPartnerScreen(
                        orders = orders,
                        onPickUpOrder = viewModel::partnerPickUpOrder,
                        onMarkDelivered = viewModel::partnerMarkDelivered,
                        onSwitchRole = viewModel::switchRole
                    )
                }
            }
        }

        UserRole.CUSTOMER -> {
            val isTopLevelTab = currentRoute in customerNavItems.map { it.route }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        if (!useNavRail && isTopLevelTab) {
                            NavigationBar {
                                customerNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(ROUTE_HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("nav_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail && isTopLevelTab) {
                            NavigationRail {
                                customerNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(ROUTE_HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 840.dp)
                            ) {
                                composable(ROUTE_HOME) {
                                    HomeScreen(
                                        userProfile = userProfile,
                                        catalogItems = catalogItems,
                                        cartItems = cartItems,
                                        activeOrder = activeOrder,
                                        searchQuery = searchQuery,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onOpenFood = { navController.navigate(ROUTE_FOOD) },
                                        onOpenClothes = { navController.navigate(ROUTE_CLOTHES) },
                                        onOpenAddressPicker = { showAddressPicker = true },
                                        onOpenTrackOrder = { orderId ->
                                            navController.navigate("$ROUTE_TRACKING/$orderId")
                                        },
                                        onSelectProduct = { selectedProduct = it },
                                        onQuickAdd = handleQuickAdd,
                                        onIncrementProduct = handleIncrementProduct,
                                        onDecrementProduct = handleDecrementProduct
                                    )
                                }
                                composable(ROUTE_FOOD) {
                                    CatalogScreen(
                                        category = ProductCategory.FOOD,
                                        allItems = catalogItems,
                                        cartItems = cartItems,
                                        onSelectProduct = { selectedProduct = it },
                                        onQuickAdd = handleQuickAdd,
                                        onIncrementProduct = handleIncrementProduct,
                                        onDecrementProduct = handleDecrementProduct
                                    )
                                }
                                composable(ROUTE_CLOTHES) {
                                    CatalogScreen(
                                        category = ProductCategory.CLOTHES,
                                        allItems = catalogItems,
                                        cartItems = cartItems,
                                        onSelectProduct = { selectedProduct = it },
                                        onQuickAdd = handleQuickAdd,
                                        onIncrementProduct = handleIncrementProduct,
                                        onDecrementProduct = handleDecrementProduct
                                    )
                                }
                                composable(ROUTE_ORDERS) {
                                    OrdersScreen(
                                        orders = orders,
                                        onTrackOrder = { orderId ->
                                            navController.navigate("$ROUTE_TRACKING/$orderId")
                                        },
                                        onReorder = { order ->
                                            viewModel.reorder(order)
                                            navController.navigate(ROUTE_CART)
                                        },
                                        onBrowseStore = { navController.navigate(ROUTE_HOME) }
                                    )
                                }
                                composable(ROUTE_ACCOUNT) {
                                    AccountScreen(
                                        userProfile = userProfile,
                                        orders = orders,
                                        onSaveProfile = viewModel::saveProfile,
                                        onOpenAddressPicker = { showAddressPicker = true },
                                        onSwitchRole = viewModel::switchRole,
                                        onOpenOrders = { navController.navigate(ROUTE_ORDERS) }
                                    )
                                }
                                composable(ROUTE_CART) {
                                    CartCheckoutScreen(
                                        cartItems = cartItems,
                                        userProfile = userProfile,
                                        addressPresets = viewModel.addressPresets,
                                        onBack = { navController.popBackStack() },
                                        onUpdateQuantity = viewModel::updateCartQuantity,
                                        onSelectAddressPreset = viewModel::selectAddressPreset,
                                        onPlaceOrder = viewModel::placeOrder,
                                        onBrowseStore = {
                                            navController.navigate(ROUTE_HOME) {
                                                popUpTo(ROUTE_HOME) { inclusive = true }
                                            }
                                        }
                                    )
                                }
                                composable(
                                    route = "$ROUTE_TRACKING/{orderId}",
                                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                                ) { entry ->
                                    val orderId = entry.arguments?.getString("orderId").orEmpty()
                                    val trackedOrder = orders.firstOrNull { it.id == orderId }
                                    OrderTrackingDetailScreen(
                                        order = trackedOrder,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            // Floating Basket Bar when items in cart & on storefront tabs
                            androidx.compose.animation.AnimatedVisibility(
                                visible = totalCartCount > 0 && isTopLevelTab && currentRoute != ROUTE_ACCOUNT,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .then(if (useNavRail) Modifier.navigationBarsPadding() else Modifier)
                            ) {
                                Surface(
                                    onClick = { navController.navigate(ROUTE_CART) },
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                    shape = RoundedCornerShape(16.dp),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 520.dp)
                                        .testTag("floating_cart_bar")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ShoppingCart,
                                                contentDescription = "Basket",
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "$totalCartCount Item${if (totalCartCount > 1) "s" else ""} • ₹$totalCartPrice",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "10 Min Delivery • Tap to Checkout",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.9f)
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "View Basket",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open Basket",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedProduct?.let { product ->
        ProductDetailBottomSheet(
            item = product,
            onDismiss = { selectedProduct = null },
            onAddToCart = { item, size -> viewModel.addToCart(item, size) }
        )
    }

    if (showAddressPicker) {
        AddressPickerBottomSheet(
            presets = viewModel.addressPresets,
            currentDistance = userProfile.distanceKm,
            onSelect = { preset ->
                viewModel.selectAddressPreset(preset)
                showAddressPicker = false
            },
            onDismiss = { showAddressPicker = false }
        )
    }
}
