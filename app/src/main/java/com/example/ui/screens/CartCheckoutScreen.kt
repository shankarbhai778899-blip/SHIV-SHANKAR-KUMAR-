package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CartItemEntity
import com.example.data.model.MAX_DELIVERY_RADIUS_KM
import com.example.data.model.PaymentMethod
import com.example.data.model.UserProfileEntity
import com.example.ui.components.ExpressDeliveryPill
import com.example.ui.components.QuantityStepper
import com.example.ui.components.UpiQrCodeCard
import com.example.ui.components.ZoneStatusChip
import com.example.ui.components.drawableForImageKey
import com.example.ui.theme.ExpressEmerald
import com.example.ui.viewmodel.AddressPreset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    cartItems: List<CartItemEntity>,
    userProfile: UserProfileEntity,
    addressPresets: List<AddressPreset>,
    onBack: () -> Unit,
    onUpdateQuantity: (CartItemEntity, Int) -> Unit,
    onSelectAddressPreset: (AddressPreset) -> Unit,
    onPlaceOrder: (PaymentMethod, String) -> Unit,
    onBrowseStore: () -> Unit
) {
    var selectedPayment by remember { mutableStateOf(PaymentMethod.UPI_QR) }
    var upiTxnRef by remember { mutableStateOf("") }
    var showAddressSheet by remember { mutableStateOf(false) }

    val subtotal = cartItems.sumOf { it.unitPriceInr * it.quantity }
    val deliveryFee = if (subtotal >= 299 || subtotal == 0) 0 else 19
    val total = subtotal + deliveryFee
    val inZone = userProfile.distanceKm <= MAX_DELIVERY_RADIUS_KM

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(stringResource(R.string.cart_title))
                        if (cartItems.isNotEmpty()) {
                            ExpressDeliveryPill(minutes = 10)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("cart_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = "Empty basket",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Your ShankarBhai Basket is Empty",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add delicious food or stylish clothes for 10-minute delivery within 15 KM.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onBrowseStore,
                    modifier = Modifier.testTag("empty_cart_browse_button")
                ) {
                    Text("Explore Food & Clothes")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("cart_checkout_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Delivery Address + 15 KM Radius Validation Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAddressSheet = true },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (inZone) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error
                        )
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Address",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Delivery Address",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${userProfile.fullName} • ${userProfile.phone}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${userProfile.savedAddress} (${userProfile.landmark})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ZoneStatusChip(
                                distanceKm = userProfile.distanceKm,
                                onClick = { showAddressSheet = true }
                            )
                            if (!inZone) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Warning,
                                            contentDescription = "Out of zone",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Text(
                                            text = stringResource(R.string.out_of_zone_warning),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Basket Items
                items(cartItems, key = { it.id }) { cartItem ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = drawableForImageKey(cartItem.imageKey)),
                                contentDescription = cartItem.productName,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cartItem.productName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (cartItem.selectedSize.isNotBlank()) {
                                    Text(
                                        text = "Size: ${cartItem.selectedSize}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text(
                                    text = "₹${cartItem.unitPriceInr} x ${cartItem.quantity} = ₹${cartItem.unitPriceInr * cartItem.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            QuantityStepper(
                                quantity = cartItem.quantity,
                                onIncrement = { onUpdateQuantity(cartItem, cartItem.quantity + 1) },
                                onDecrement = { onUpdateQuantity(cartItem, cartItem.quantity - 1) },
                                testTagPrefix = "cart_item_${cartItem.id}"
                            )
                        }
                    }
                }

                // Payment Options (Prepaid UPI / QR Code vs Cash on Delivery)
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Payment System (Prepaid & Cash)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            PaymentOptionRow(
                                selected = selectedPayment == PaymentMethod.UPI_QR,
                                title = PaymentMethod.UPI_QR.label,
                                tag = "Prepaid",
                                icon = Icons.Filled.QrCode2,
                                onClick = { selectedPayment = PaymentMethod.UPI_QR },
                                testTag = "payment_upi_qr"
                            )
                            PaymentOptionRow(
                                selected = selectedPayment == PaymentMethod.UPI_ONLINE,
                                title = PaymentMethod.UPI_ONLINE.label,
                                tag = "Prepaid",
                                icon = Icons.Filled.AccountBalanceWallet,
                                onClick = { selectedPayment = PaymentMethod.UPI_ONLINE },
                                testTag = "payment_upi_app"
                            )
                            PaymentOptionRow(
                                selected = selectedPayment == PaymentMethod.CASH_ON_DELIVERY,
                                title = PaymentMethod.CASH_ON_DELIVERY.label,
                                tag = "Cash",
                                icon = Icons.Filled.Payments,
                                onClick = { selectedPayment = PaymentMethod.CASH_ON_DELIVERY },
                                testTag = "payment_cod"
                            )

                            if (selectedPayment == PaymentMethod.UPI_QR) {
                                UpiQrCodeCard(amountInr = total)
                            }
                            if (selectedPayment == PaymentMethod.UPI_QR || selectedPayment == PaymentMethod.UPI_ONLINE) {
                                OutlinedTextField(
                                    value = upiTxnRef,
                                    onValueChange = { upiTxnRef = it },
                                    label = { Text("UPI Transaction ID (Optional)") },
                                    placeholder = { Text("e.g. UPI-448219 or leave blank for auto-ref") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Bill Summary
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Bill Summary", style = MaterialTheme.typography.titleSmall)
                            BillRow("Items Subtotal", "₹$subtotal")
                            BillRow(
                                "10-Min Express Delivery",
                                if (deliveryFee == 0) "FREE" else "₹$deliveryFee",
                                highlight = deliveryFee == 0
                            )
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "To Pay (${selectedPayment.paymentTypeLabel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "₹$total",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Place Order Button
                item {
                    Button(
                        onClick = { onPlaceOrder(selectedPayment, upiTxnRef) },
                        enabled = inZone,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Confirm Order",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedPayment == PaymentMethod.CASH_ON_DELIVERY) {
                                "Place COD Order • ₹$total"
                            } else {
                                "Pay & Place Prepaid Order • ₹$total"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showAddressSheet) {
        AddressPickerBottomSheet(
            presets = addressPresets,
            currentDistance = userProfile.distanceKm,
            onSelect = {
                onSelectAddressPreset(it)
                showAddressSheet = false
            },
            onDismiss = { showAddressSheet = false }
        )
    }
}

@Composable
private fun PaymentOptionRow(
    selected: Boolean,
    title: String,
    tag: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = if (tag == "Prepaid") ExpressEmerald.copy(alpha = 0.15f) else MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (tag == "Prepaid") ExpressEmerald else MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun BillRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) ExpressEmerald else MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressPickerBottomSheet(
    presets: List<AddressPreset>,
    currentDistance: Double,
    onSelect: (AddressPreset) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Select Delivery Location (15 KM Area)",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "ShankarBhai delivers within 15 km of the city hub in ~10 minutes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            presets.forEach { preset ->
                val inRange = preset.distanceKm <= MAX_DELIVERY_RADIUS_KM
                val selected = currentDistance == preset.distanceKm
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(preset) }
                        .testTag("preset_address_${preset.distanceKm}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            !inRange -> MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (inRange) Icons.Filled.LocationOn else Icons.Filled.Warning,
                            contentDescription = preset.label,
                            tint = if (inRange) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (inRange) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "${preset.address} • ${preset.landmark}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
