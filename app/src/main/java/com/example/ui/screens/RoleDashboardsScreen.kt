package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CouponEntity
import com.example.data.local.MedicineEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PrescriptionEntity
import com.example.ui.components.PremiumRxLogo
import com.example.ui.model.AppRole
import com.example.ui.theme.AdminBg
import com.example.ui.theme.AdminBorder
import com.example.ui.theme.AdminCard
import com.example.ui.theme.AdminCyan
import com.example.ui.theme.AdminSurface
import com.example.ui.theme.AdminTextPrimary
import com.example.ui.theme.AdminTextSecondary
import com.example.ui.theme.CoralBright
import com.example.ui.theme.EmeraldBright

@Composable
fun AdminDashboardScreen(
    medicines: List<MedicineEntity>,
    orders: List<OrderEntity>,
    prescriptions: List<PrescriptionEntity>,
    coupons: List<CouponEntity>,
    onSwitchRole: (AppRole) -> Unit,
    onSaveMedicine: (MedicineEntity) -> Unit,
    onDeleteMedicine: (MedicineEntity) -> Unit,
    onUpdateOrderStatus: (Int, String, String) -> Unit,
    onReviewPrescription: (Int, String, String) -> Unit,
) {
    BackHandler { onSwitchRole(AppRole.CUSTOMER) }
    val tabs = listOf(
        "Dashboard", "Medicines", "Orders", "Prescriptions", "Inventory",
        "Customers", "Pharmacists", "Delivery", "Coupons", "Marketing", "Reports", "Settings"
    )
    var selectedTab by remember { mutableStateOf("Dashboard") }
    var showAddMedDialog by remember { mutableStateOf(false) }

    val totalRevenue = remember(orders) { orders.sumOf { it.finalAmount } }
    val pendingRx = remember(prescriptions) { prescriptions.count { it.status == "Pending Review" } }
    val deliveredCount = remember(orders) { orders.count { it.status == "Delivered" } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBg)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Dark Header
            Surface(color = AdminSurface, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PremiumRxLogo(lightText = true)
                        OutlinedButton(
                            onClick = { onSwitchRole(AppRole.CUSTOMER) },
                            border = BorderStroke(1.dp, AdminBorder),
                            modifier = Modifier.testTag("admin_exit_button")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = AdminCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Customer", color = AdminTextPrimary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs) { tab ->
                            val active = selectedTab == tab
                            Surface(
                                color = if (active) CoralBright else AdminCard,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) CoralBright else AdminBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedTab = tab }
                                    .testTag("admin_tab_${tab.lowercase()}")
                            ) {
                                Text(
                                    tab,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else AdminTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    "Dashboard", "Reports" -> {
                        item {
                            Text("Operations Overview", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = AdminTextPrimary)
                            Text("Synced live to local Room demo database", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminStatCard("Customers", "1,284", "+12%", AdminCyan, Modifier.weight(1f))
                                AdminStatCard("New Orders", "${orders.size}", "Live", EmeraldBright, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminStatCard("Medicines", "${medicines.size}", "Catalog", Color(0xFFA78BFA), Modifier.weight(1f))
                                AdminStatCard("Pending Rx", "$pendingRx", "Review", CoralBright, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminStatCard("Revenue", "₹$totalRevenue", "Demo", EmeraldBright, Modifier.weight(1f))
                                AdminStatCard("Deliveries", "$deliveredCount", "Done", AdminCyan, Modifier.weight(1f))
                            }
                        }
                        item {
                            // Revenue Bar Chart via Compose Canvas
                            Surface(color = AdminSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, AdminBorder)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Weekly Order Revenue (Demo)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                                    Spacer(Modifier.height(14.dp))
                                    val values = listOf(0.45f, 0.72f, 0.58f, 0.88f, 0.64f, 0.94f, 0.78f)
                                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                                        val barWidth = size.width / (values.size * 1.8f)
                                        val gap = (size.width - barWidth * values.size) / (values.size + 1)
                                        values.forEachIndexed { idx, v ->
                                            val bh = size.height * v
                                            val x = gap + idx * (barWidth + gap)
                                            drawRoundRect(
                                                color = if (idx == 5) CoralBright else AdminCyan.copy(alpha = 0.75f),
                                                topLeft = Offset(x, size.height - bh),
                                                size = Size(barWidth, bh),
                                                cornerRadius = CornerRadius(10f, 10f)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                            Text(d, style = MaterialTheme.typography.labelSmall, color = AdminTextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Medicines", "Inventory" -> {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedTab, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                                Button(
                                    onClick = { showAddMedDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralBright),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("+ Add Medicine") }
                            }
                        }
                        items(medicines, key = { it.id }) { med ->
                            Surface(color = AdminSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, AdminBorder)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(AdminCard), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Medication, contentDescription = null, tint = AdminCyan)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(med.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                                        Text("${med.composition} • Stock: ${med.stockQty} • Exp: ${med.expiryDate}", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                                        Text("₹${med.sellingPrice} (MRP ₹${med.mrp})", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                                    }
                                    IconButton(onClick = { onDeleteMedicine(med) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete medicine", tint = CoralBright)
                                    }
                                }
                            }
                        }
                    }

                    "Orders", "Delivery" -> {
                        item {
                            Text(selectedTab, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                        }
                        items(orders, key = { it.id }) { order ->
                            Surface(color = AdminSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, AdminBorder)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${order.orderNumber} • ₹${order.finalAmount}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                                        Text(order.status, style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                                    }
                                    Text("${order.customerName} • ${order.address}", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onUpdateOrderStatus(order.id, "Packed", "Warehouse Desk") }) {
                                            Text("Pack", color = AdminTextPrimary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(onClick = { onUpdateOrderStatus(order.id, "Out for Delivery", "Vikram S.") }) {
                                            Text("Dispatch", color = AdminCyan, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Button(
                                            onClick = { onUpdateOrderStatus(order.id, "Delivered", "Vikram S.") },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AdminBg)
                                        ) { Text("Deliver", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                            }
                        }
                    }

                    "Prescriptions", "Pharmacists" -> {
                        item {
                            Text(selectedTab, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                        }
                        items(prescriptions, key = { it.id }) { rx ->
                            Surface(color = AdminSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, AdminBorder)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(rx.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                                        Text(rx.status, style = MaterialTheme.typography.labelSmall, color = AdminCyan)
                                    }
                                    Text("Patient: ${rx.patientName} • ${rx.fileType}", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onReviewPrescription(rx.id, "Verified", "Approved by Dr. Meera (Demo Desk).") },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AdminBg)
                                        ) { Text("Verify", style = MaterialTheme.typography.labelSmall) }
                                        OutlinedButton(onClick = { onReviewPrescription(rx.id, "Rejected", "Image blurry — please re-upload.") }) {
                                            Text("Reject", color = CoralBright, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Coupons", "Marketing" -> {
                        item {
                            Text(selectedTab, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                        }
                        items(coupons, key = { it.code }) { c ->
                            Surface(color = AdminSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, AdminBorder)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(c.code, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CoralBright)
                                        Text(c.description, style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                                    }
                                    Text("${c.discountPercent}% OFF", style = MaterialTheme.typography.labelLarge, color = EmeraldBright)
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Surface(color = AdminSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, AdminBorder)) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("$selectedTab Module", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                                    Text(
                                        "Local preview mode active. Connect a backend API (Node.js/PostgreSQL or Firebase) for multi-user authentication, live payments, and real-time fleet sync.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AdminTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddMedDialog = true },
            containerColor = CoralBright,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add medicine")
        }
    }

    if (showAddMedDialog) {
        var name by remember { mutableStateOf("") }
        var salt by remember { mutableStateOf("") }
        var mrpText by remember { mutableStateOf("120") }
        var priceText by remember { mutableStateOf("79") }

        AlertDialog(
            onDismissRequest = { showAddMedDialog = false },
            title = { Text("Add Medicine to Catalog") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Medicine Name") }, singleLine = true)
                    OutlinedTextField(value = salt, onValueChange = { salt = it }, label = { Text("Salt / Composition") }, singleLine = true)
                    OutlinedTextField(value = mrpText, onValueChange = { mrpText = it }, label = { Text("MRP (₹)") }, singleLine = true)
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Selling Price (₹)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val mrp = mrpText.toIntOrNull() ?: 100
                    val price = priceText.toIntOrNull() ?: 80
                    if (name.isNotBlank()) {
                        onSaveMedicine(
                            MedicineEntity(
                                name = name.trim(),
                                composition = salt.ifBlank { "Standard Formulation" },
                                strength = "Standard",
                                dosageForm = "Tablets",
                                manufacturer = "PremiumRx Demo Lab",
                                categoryId = "misc",
                                packSize = "Strip of 10 tablets",
                                mrp = mrp,
                                sellingPrice = price.coerceAtMost(mrp),
                                requiresRx = false,
                                batchNumber = "PRXNEW",
                                expiryDate = "12/2028",
                                stockQty = 50,
                                substituteGroupId = null,
                                description = "Added live via Admin Panel."
                            )
                        )
                        showAddMedDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddMedDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun PharmacistDashboardScreen(
    prescriptions: List<PrescriptionEntity>,
    onReview: (Int, String, String) -> Unit,
    onExitToCustomer: () -> Unit,
) {
    BackHandler(onBack = onExitToCustomer)
    Column(modifier = Modifier.fillMaxSize().background(AdminBg).statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(AdminSurface).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier.size(44.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sticker_doctor),
                        contentDescription = "Pharmacist",
                        modifier = Modifier.padding(4.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Column {
                    Text("Pharmacist Desk", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = AdminTextPrimary)
                    Text("${prescriptions.count { it.status == "Pending Review" }} pending verification", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                }
            }
            OutlinedButton(onClick = onExitToCustomer, border = BorderStroke(1.dp, AdminBorder)) {
                Text("Exit", color = AdminTextPrimary)
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(prescriptions, key = { it.id }) { rx ->
                Surface(color = AdminSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, AdminBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rx.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                            Text(rx.status, style = MaterialTheme.typography.labelMedium, color = if (rx.status == "Verified") EmeraldBright else CoralBright)
                        }
                        Text("Patient: ${rx.patientName} • Format: ${rx.fileType}", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                        Text("Remarks: ${rx.pharmacistRemarks}", style = MaterialTheme.typography.bodySmall, color = AdminCyan)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onReview(rx.id, "Verified", "Verified by Pharmacist. Substitutes approved.") },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AdminBg),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = { onReview(rx.id, "Rejected", "Unclear prescription — request clearer photo.") },
                                border = BorderStroke(1.dp, CoralBright),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = CoralBright, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject", color = CoralBright)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryDashboardScreen(
    orders: List<OrderEntity>,
    onUpdateStatus: (Int, String, String) -> Unit,
    onExitToCustomer: () -> Unit,
) {
    BackHandler(onBack = onExitToCustomer)
    Column(modifier = Modifier.fillMaxSize().background(AdminBg).statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(AdminSurface).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier.size(44.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sticker_delivery_rider),
                        contentDescription = "Delivery Partner",
                        modifier = Modifier.padding(4.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Column {
                    Text("Delivery Partner", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = AdminTextPrimary)
                    Text("${orders.count { it.status != "Delivered" }} active drops", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                }
            }
            OutlinedButton(onClick = onExitToCustomer, border = BorderStroke(1.dp, AdminBorder)) {
                Text("Exit", color = AdminTextPrimary)
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(orders, key = { it.id }) { order ->
                Surface(color = AdminSurface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, AdminBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AdminTextPrimary)
                            Text(order.status, style = MaterialTheme.typography.labelMedium, color = if (order.status == "Delivered") EmeraldBright else AdminCyan)
                        }
                        Text("${order.customerName} • ${order.address}", style = MaterialTheme.typography.bodySmall, color = AdminTextSecondary)
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = AdminTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onUpdateStatus(order.id, "Out for Delivery", "Vikram S.") },
                                border = BorderStroke(1.dp, AdminCyan),
                                modifier = Modifier.weight(1f)
                            ) { Text("Confirm Pickup", color = AdminCyan) }
                            Button(
                                onClick = { onUpdateStatus(order.id, "Delivered", "Vikram S.") },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AdminBg),
                                modifier = Modifier.weight(1f)
                            ) { Text("Mark Delivered") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    badge: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = AdminSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdminBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = AdminTextSecondary)
                Text(badge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
            }
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = AdminTextPrimary)
        }
    }
}
