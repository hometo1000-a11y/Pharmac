package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CouponEntity
import com.example.data.local.MedicineEntity
import com.example.ui.components.MedicinePackArtwork
import com.example.ui.components.NoticeBanner
import com.example.ui.components.QuantityOrAddButton
import com.example.ui.components.RxBadge
import com.example.ui.model.CartSummary
import com.example.ui.model.DeliveryLocation
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BackgroundWarm
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartSummary: CartSummary,
    coupons: List<CouponEntity>,
    onBack: () -> Unit,
    onAdd: (MedicineEntity) -> Unit,
    onDecrement: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onClearCoupon: () -> Unit,
    onProceedCheckout: () -> Unit,
    onBrowseMedicines: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var couponInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Your Cart (${cartSummary.itemCount})", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )

            if (cartSummary.lines.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.sticker_med_cart),
                            contentDescription = "Empty cart",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(120.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Your medicine cart is empty", style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                        Text("Explore medicines or compare substitutes to start saving.", style = MaterialTheme.typography.bodyMedium, color = NavyMuted)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onBrowseMedicines,
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) { Text("Browse Medicines") }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Savings strip
                    item {
                        val progress = if (cartSummary.isEdgeMember) 1f else (cartSummary.totalSelling.toFloat() / cartSummary.freeDeliveryThreshold).coerceIn(0f, 1f)
                        Surface(color = EmeraldSoft, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, EmeraldBorder)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.sticker_free_delivery),
                                    contentDescription = "Free delivery",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(54.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (cartSummary.remainingForFreeDelivery == 0)
                                            "Free express delivery unlocked • Saving ₹${cartSummary.totalSavings}!"
                                        else
                                            "Add ₹${cartSummary.remainingForFreeDelivery} more for FREE delivery",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldSavings
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                        color = EmeraldSavings,
                                        trackColor = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Cart line items
                    items(cartSummary.lines, key = { it.medicine.id }) { line ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, OutlineLight)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                MedicinePackArtwork(line.medicine.dosageForm, line.medicine.accentHex, size = 60.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(line.medicine.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                                        if (line.medicine.requiresRx) RxBadge()
                                    }
                                    Text(line.medicine.packSize, style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("₹${line.lineSelling}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                                        Text("₹${line.lineMrp}", style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough), color = NavyMuted)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    IconButton(onClick = { onRemove(line.medicine.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove item", tint = NavyMuted, modifier = Modifier.size(20.dp))
                                    }
                                    QuantityOrAddButton(
                                        quantity = line.quantity,
                                        onAdd = { onAdd(line.medicine) },
                                        onDecrement = { onDecrement(line.medicine.id) },
                                        testTagPrefix = "cart_${line.medicine.id}"
                                    )
                                }
                            }
                        }
                    }

                    // Coupon Box
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, OutlineLight)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Apply Coupon", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                                }
                                if (cartSummary.appliedCoupon != null) {
                                    Surface(color = EmeraldSoft, shape = RoundedCornerShape(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${cartSummary.appliedCoupon.code} applied (-₹${cartSummary.couponDiscount})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldSavings
                                            )
                                            TextButton(onClick = onClearCoupon) { Text("Remove", color = CoralPrimary) }
                                        }
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = couponInput,
                                            onValueChange = { couponInput = it },
                                            placeholder = { Text("Enter SAVE15 or FIRST20") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("coupon_input")
                                        )
                                        Button(
                                            onClick = { onApplyCoupon(couponInput) },
                                            modifier = Modifier.height(52.dp).testTag("apply_coupon_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                            shape = RoundedCornerShape(12.dp)
                                        ) { Text("Apply") }
                                    }
                                    coupons.forEach { c ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onApplyCoupon(c.code) }.padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(c.code, style = MaterialTheme.typography.labelLarge, color = CoralPrimary)
                                                Text(c.description, style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                                            }
                                            Text("TAP", style = MaterialTheme.typography.labelSmall, color = EmeraldSavings)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bill Summary
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, OutlineLight)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Bill Summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                                BillRow("Total MRP", "₹${cartSummary.totalMrp}")
                                BillRow("Medicine Discount", "-₹${cartSummary.medicineSavings}", EmeraldSavings)
                                if (cartSummary.couponDiscount > 0) {
                                    BillRow("Coupon Discount", "-₹${cartSummary.couponDiscount}", EmeraldSavings)
                                }
                                BillRow("Delivery Fee", if (cartSummary.deliveryFee == 0) "FREE" else "₹${cartSummary.deliveryFee}", if (cartSummary.deliveryFee == 0) EmeraldSavings else DeepNavy)
                                HorizontalDivider(color = OutlineLight)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Payable", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                                    Text("₹${cartSummary.finalPayable}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                                }
                            }
                        }
                    }
                }

                // Bottom CTA
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceWhite,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("₹${cartSummary.finalPayable}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                            Text("Saving ₹${cartSummary.totalSavings}", style = MaterialTheme.typography.labelSmall, color = EmeraldSavings)
                        }
                        Button(
                            onClick = onProceedCheckout,
                            modifier = Modifier.height(52.dp).width(196.dp).testTag("proceed_checkout_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Proceed to Checkout", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    cartSummary: CartSummary,
    location: DeliveryLocation,
    onBack: () -> Unit,
    onOpenPrescription: () -> Unit,
    onPlaceOrder: (customerName: String, address: String, paymentMethod: String) -> Unit,
) {
    BackHandler(onBack = onBack)
    var customerName by remember { mutableStateOf("Rohan Mehta") }
    var address by remember { mutableStateOf("42, 12th Main, ${location.area} ${location.pinCode}") }
    var paymentMethod by remember { mutableStateOf("UPI / Google Pay") }

    val paymentMethods = listOf("UPI / Google Pay", "PhonePe UPI", "Credit / Debit Card", "Net Banking", "Cash on Delivery")

    Column(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        TopAppBar(
            title = { Text("Checkout", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoticeBanner(
                    text = stringResource(R.string.demo_payment_notice),
                    bgColor = AmberSoft,
                    tintColor = AmberWarn
                )
            }

            if (cartSummary.hasRxItems) {
                item {
                    Surface(color = CoralSoft, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.25f))) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Prescription Required", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CoralPrimary)
                                Text("Your cart includes Rx medicines. Upload or review before dispatch.", style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                            }
                            OutlinedButton(onClick = onOpenPrescription) { Text("Upload") }
                        }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Customer & Delivery Address", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                        OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Delivery Address") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Payment Method", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                        paymentMethods.forEach { method ->
                            val selected = paymentMethod == method
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { paymentMethod = method },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) CoralSoft else BackgroundWarm,
                                border = BorderStroke(1.dp, if (selected) CoralPrimary else OutlineLight)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(method, style = MaterialTheme.typography.labelLarge, color = DeepNavy)
                                    if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = CoralPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(color = SurfaceWhite, shadowElevation = 10.dp) {
            Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                Button(
                    onClick = { onPlaceOrder(customerName, address, "$paymentMethod (Demo)") },
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("place_order_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSavings)
                ) {
                    Text("Place Demo Order • ₹${cartSummary.finalPayable}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(
    orderNumber: String,
    amount: Int,
    savings: Int,
    onViewOrders: () -> Unit,
    onGoHome: () -> Unit,
) {
    BackHandler(onBack = onGoHome)
    Column(
        modifier = Modifier.fillMaxSize().background(SurfaceWhite).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.sticker_delivery_rider),
            contentDescription = "Order on the way",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(148.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Order Placed (Demo)!", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
        Spacer(Modifier.height(6.dp))
        Text("Order ID: $orderNumber", style = MaterialTheme.typography.titleMedium, color = CoralPrimary)
        Spacer(Modifier.height(10.dp))
        Text(
            "Saved ₹$savings on total ₹$amount. No real payment was charged. Track it live in Orders or update it in Admin/Delivery Desk.",
            style = MaterialTheme.typography.bodyMedium,
            color = NavyMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onViewOrders,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Track Order") }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onGoHome,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Back to Home") }
    }
}

@Composable
private fun BillRow(label: String, value: String, valueColor: Color = DeepNavy) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = NavyMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = valueColor)
    }
}
