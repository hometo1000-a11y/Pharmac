package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OrderEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.components.TouchSafeChip
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BackgroundWarm
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SurfaceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    balance: Int,
    transactions: List<WalletTransactionEntity>,
) {
    val totalCashback = remember(transactions) {
        transactions.filter { it.isCredit }.sumOf { it.amount }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundWarm),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("PremiumRx Wallet", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(DeepNavy, Color(0xFF283A73))))
                    .padding(20.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.sticker_piggy_bank),
                        contentDescription = "Wallet savings piggy bank",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.align(Alignment.TopEnd).size(96.dp)
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Color(0xFFFDA4AF))
                            Text("Available Balance", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("₹$balance", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                        Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text("Cashback Earned", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                Text("₹$totalCashback", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF6EE7B7))
                            }
                        }
                        Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text("Reward Status", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                Text("Silver Tier", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                    }
                }
                }
            }
        }
        item {
            Text("Transaction History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
        }
        items(transactions, key = { it.id }) { tx ->
            val date = remember(tx.timestampMillis) {
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(tx.timestampMillis))
            }
            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(if (tx.isCredit) EmeraldSoft else CoralSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (tx.isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = if (tx.isCredit) EmeraldSavings else CoralPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                        Text("${tx.subtitle} • $date", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                    }
                    Text(
                        "${if (tx.isCredit) "+" else "-"}₹${tx.amount}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (tx.isCredit) EmeraldSavings else CoralPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun OrdersScreen(
    orders: List<OrderEntity>,
    onReorder: () -> Unit,
) {
    var filter by remember { mutableStateOf("Active") }
    val filtered = remember(orders, filter) {
        if (filter == "Active") orders.filter { it.status != "Delivered" }
        else orders.filter { it.status == "Delivered" }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundWarm),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("My Orders", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TouchSafeChip("Active (${orders.count { it.status != "Delivered" }})", filter == "Active", { filter = "Active" })
                TouchSafeChip("Previous (${orders.count { it.status == "Delivered" }})", filter == "Previous", { filter = "Previous" })
            }
        }
        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = NavyMuted, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No $filter orders yet", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { order ->
                val date = remember(order.createdAtMillis) {
                    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(order.createdAtMillis))
                }
                val (bg, fg) = when (order.status) {
                    "Delivered" -> EmeraldSoft to EmeraldSavings
                    "Out for Delivery" -> PurpleSoft to PurpleAccent
                    else -> AmberSoft to AmberWarn
                }
                Surface(shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                            Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
                                Text(order.status, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg)
                            }
                        }
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, color = NavyMuted)
                        Text("Partner: ${order.deliveryPartner} • $date", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                        // Mini tracking bar
                        val steps = listOf("Placed", "Packed", "Out", "Done")
                        val stepIndex = when (order.status) {
                            "Delivered" -> 3
                            "Out for Delivery" -> 2
                            "Packed" -> 1
                            else -> 0
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            steps.forEachIndexed { idx, label ->
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                                            .background(if (idx <= stepIndex) EmeraldSavings else OutlineLight)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = if (idx <= stepIndex) DeepNavy else NavyMuted)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Paid ₹${order.finalAmount}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                                Text("Saved ₹${order.discountAmount}", style = MaterialTheme.typography.labelSmall, color = EmeraldSavings)
                            }
                            OutlinedButton(onClick = onReorder, shape = RoundedCornerShape(10.dp)) {
                                Text("Shop Again")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferScreen(
    onCopyMessage: (String) -> Unit,
    onClaimDemoBonus: () -> Unit,
) {
    val context = LocalContext.current
    val referralCode = "PRXROHAN100"

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundWarm),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(CoralPrimary, Color(0xFFFF7588))))
                    .padding(20.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.sticker_family_care),
                        contentDescription = "Refer family and friends",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.align(Alignment.BottomEnd).size(104.dp)
                    )
                    Column(modifier = Modifier.padding(end = 90.dp)) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Refer & Earn ₹100", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Share with family & friends. Both receive ₹100 wallet cashback on their first order.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your Referral Code", style = MaterialTheme.typography.labelLarge, color = NavyMuted)
                    Surface(
                        color = CoralSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(referralCode, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = CoralPrimary)
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Referral Code", referralCode))
                                    onCopyMessage("Code $referralCode copied!")
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Save up to 60% on medicines with PremiumRx! Use code $referralCode for ₹100 cashback.")
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "Share PremiumRx")) }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_referral_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Share Invitation")
                    }
                    OutlinedButton(
                        onClick = onClaimDemoBonus,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Simulate Referral Credit (Demo)") }
                }
            }
        }
    }
}

@Composable
fun EdgeScreen(
    isEdgeMember: Boolean,
    onToggleMembership: () -> Unit,
    onApplyEdgeCoupon: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundWarm),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(RoyalPurple, PurpleAccent)))
                    .padding(22.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.sticker_better_health),
                        contentDescription = "Better health membership badge",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.align(Alignment.TopEnd).size(92.dp)
                    )
                    Column(modifier = Modifier.padding(end = 80.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(28.dp))
                            Text(
                                if (isEdgeMember) "ACTIVE MEMBER (DEMO)" else "MEDICARE+ EDGE",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFDE68A)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Care That Pays For Itself",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Free express delivery on every order, 5% extra cashback, and priority pharmacist review.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onToggleMembership,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("toggle_edge_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEdgeMember) EmeraldSavings else Color.White,
                        contentColor = if (isEdgeMember) Color.White else RoyalPurple
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        if (isEdgeMember) "Edge Active • Tap to Preview Off" else "Activate Edge Preview (₹199/3 mo Demo)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        item {
            Text("Member Benefits", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
        }
        items(
            listOf(
                "Zero Delivery Charges" to "No minimum cart value for free express shipping.",
                "5% Extra Cashback" to "Credited straight to your PremiumRx Wallet on every order.",
                "Exclusive EDGE25 Coupon" to "Flat 25% off orders above ₹499 (max ₹400).",
                "Priority Pharmacist Call" to "Dedicated callback support for prescription refills."
            )
        ) { (title, desc) ->
            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, OutlineLight)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PurpleAccent)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                    }
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onApplyEdgeCoupon,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Copy & Apply EDGE25 in Cart") }
        }
    }
}
