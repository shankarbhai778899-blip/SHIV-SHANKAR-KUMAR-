package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.SubCategory
import com.example.data.model.UserRole
import com.example.ui.theme.ExpressEmerald
import com.example.ui.theme.StatusDanger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    orders: List<OrderEntity>,
    catalogItems: List<CatalogItemEntity>,
    onAcceptOrder: (OrderEntity) -> Unit,
    onRejectOrder: (OrderEntity) -> Unit,
    onMarkPreparing: (OrderEntity) -> Unit,
    onDispatchToPartner: (OrderEntity) -> Unit,
    onVerifyPayment: (OrderEntity) -> Unit,
    onToggleStock: (CatalogItemEntity) -> Unit,
    onAddProduct: (String, String, ProductCategory, SubCategory, Int, String, Boolean) -> Unit,
    onSwitchRole: (UserRole) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    val totalRevenue = orders.filter { it.statusEnum != OrderStatus.REJECTED }.sumOf { it.totalInr }
    val pendingCount = orders.count { it.statusEnum == OrderStatus.PLACED }
    val activeCount = orders.count {
        it.statusEnum == OrderStatus.ACCEPTED ||
            it.statusEnum == OrderStatus.PREPARING ||
            it.statusEnum == OrderStatus.OUT_FOR_DELIVERY
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text("Admin Account", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Owner Dashboard • All Orders & Payments",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onSwitchRole(UserRole.DELIVERY_PARTNER) },
                        modifier = Modifier.testTag("admin_to_delivery_btn")
                    ) {
                        Text("Rider View")
                    }
                    TextButton(
                        onClick = { onSwitchRole(UserRole.CUSTOMER) },
                        modifier = Modifier.testTag("admin_to_customer_btn")
                    ) {
                        Text("Customer")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddProductDialog = true },
                    modifier = Modifier.testTag("admin_add_product_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Catalog Product")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("admin_screen")
        ) {
            // KPI Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard("Revenue", "₹$totalRevenue", Modifier.weight(1f))
                AdminKpiCard("New Orders", "$pendingCount", Modifier.weight(1f))
                AdminKpiCard("In Progress", "$activeCount", Modifier.weight(1f))
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Orders (${orders.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Catalog (${catalogItems.size})") }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(orders, key = { it.id }) { order ->
                        AdminOrderCard(
                            order = order,
                            onAccept = { onAcceptOrder(order) },
                            onReject = { onRejectOrder(order) },
                            onMarkPreparing = { onMarkPreparing(order) },
                            onDispatch = { onDispatchToPartner(order) },
                            onVerifyPayment = { onVerifyPayment(order) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(catalogItems, key = { it.id }) { item ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Storefront,
                                    contentDescription = item.name,
                                    tint = if (item.categoryEnum == ProductCategory.FOOD) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${item.subCategoryEnum.label} • ₹${item.priceInr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = item.inStock,
                                    onCheckedChange = { onToggleStock(item) },
                                    modifier = Modifier.testTag("admin_stock_switch_${item.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProductDialog) {
        AddCatalogProductDialog(
            onDismiss = { showAddProductDialog = false },
            onAdd = { name, hindi, cat, sub, price, desc, veg ->
                onAddProduct(name, hindi, cat, sub, price, desc, veg)
                showAddProductDialog = false
            }
        )
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderEntity,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMarkPreparing: () -> Unit,
    onDispatch: () -> Unit,
    onVerifyPayment: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.orderCode} • ${order.customerName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = order.statusEnum.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "📍 ${order.deliveryAddress} (${order.distanceKm} km)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.paymentTypeLabel} • ${order.paymentStatusEnum.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (order.paymentStatusEnum == PaymentStatus.PAID) ExpressEmerald else MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "₹${order.totalInr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (order.statusEnum) {
                    OrderStatus.PLACED -> {
                        Button(
                            onClick = onAccept,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_accept_${order.orderCode}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "Accept", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Accept")
                        }
                        OutlinedButton(
                            onClick = onReject,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Reject", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reject")
                        }
                    }
                    OrderStatus.ACCEPTED -> {
                        OutlinedButton(
                            onClick = onMarkPreparing,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Mark Preparing")
                        }
                        Button(
                            onClick = onDispatch,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_dispatch_${order.orderCode}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.DeliveryDining, contentDescription = "Dispatch", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Dispatch Rider")
                        }
                    }
                    OrderStatus.PREPARING -> {
                        Button(
                            onClick = onDispatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_dispatch_${order.orderCode}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.DeliveryDining, contentDescription = "Dispatch", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Assign & Dispatch Delivery Partner")
                        }
                    }
                    else -> Unit
                }
            }

            if (order.paymentStatusEnum != PaymentStatus.PAID && order.statusEnum != OrderStatus.REJECTED) {
                TextButton(onClick = onVerifyPayment) {
                    Icon(Icons.Filled.Verified, contentDescription = "Confirm Payment", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark Payment Received")
                }
            }
        }
    }
}

@Composable
private fun AddCatalogProductDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, ProductCategory, SubCategory, Int, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var hindi by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("199") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ProductCategory.FOOD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = category == ProductCategory.FOOD,
                        onClick = { category = ProductCategory.FOOD },
                        label = { Text("Food") }
                    )
                    FilterChip(
                        selected = category == ProductCategory.CLOTHES,
                        onClick = { category = ProductCategory.CLOTHES },
                        label = { Text("Clothes") }
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = hindi,
                    onValueChange = { hindi = it },
                    label = { Text("Hindi Subtitle") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Price (INR)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sub = if (category == ProductCategory.FOOD) SubCategory.NORTH_INDIAN else SubCategory.MEN
                    val price = priceText.toIntOrNull() ?: 199
                    if (name.isNotBlank()) {
                        onAdd(name, hindi, category, sub, price, description, true)
                    }
                }
            ) {
                Text("Add Item")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
