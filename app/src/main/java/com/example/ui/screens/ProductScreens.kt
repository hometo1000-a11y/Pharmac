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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.local.MedicineEntity
import com.example.ui.components.MedicineListCard
import com.example.ui.components.MedicinePackArtwork
import com.example.ui.components.NoticeBanner
import com.example.ui.components.QuantityOrAddButton
import com.example.ui.components.RxBadge
import com.example.ui.components.SavingsPill
import com.example.ui.components.TouchSafeChip
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BackgroundWarm
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    title: String,
    categoryId: String?,
    medicines: List<MedicineEntity>,
    cartQuantities: Map<Int, Int>,
    cartCount: Int,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProductDetail: (Int) -> Unit,
    onAddToCart: (MedicineEntity) -> Unit,
    onDecrementCart: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    var filter by remember { mutableStateOf("All") }

    val filtered = remember(medicines, categoryId, filter) {
        val byCat = if (categoryId.isNullOrBlank()) medicines else medicines.filter { it.categoryId == categoryId }
        when (filter) {
            "Rx" -> byCat.filter { it.requiresRx }
            "OTC" -> byCat.filter { !it.requiresRx }
            "Top Savings" -> byCat.sortedByDescending { it.discountPercent }
            else -> byCat
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        TopAppBar(
            title = { Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = onOpenCart) {
                    BadgedBox(badge = { if (cartCount > 0) Badge(containerColor = CoralPrimary) { Text("$cartCount") } }) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = "Cart")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("All", "Top Savings", "Rx", "OTC")) { label ->
                TouchSafeChip(label, filter == label, { filter = label })
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { med ->
                MedicineListCard(
                    medicine = med,
                    quantity = cartQuantities[med.id] ?: 0,
                    onClick = { onOpenProductDetail(med.id) },
                    onAdd = { onAddToCart(med) },
                    onDecrement = { onDecrementCart(med.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    medicine: MedicineEntity?,
    allMedicines: List<MedicineEntity>,
    cartQuantity: Int,
    onBack: () -> Unit,
    onAddToCart: (MedicineEntity) -> Unit,
    onDecrementCart: (Int) -> Unit,
    onOpenCart: () -> Unit,
    onOpenProductDetail: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)

    if (medicine == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Medicine not found")
        }
        return
    }

    val alternatives = remember(medicine, allMedicines) {
        val group = medicine.substituteGroupId ?: return@remember emptyList()
        allMedicines.filter { it.substituteGroupId == group && it.id != medicine.id }
            .sortedBy { it.sellingPrice }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Medicine Details", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenCart) {
                        Icon(Icons.Rounded.ShoppingCart, contentDescription = "Open cart")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, OutlineLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MedicinePackArtwork(
                                dosageForm = medicine.dosageForm,
                                accentHex = medicine.accentHex,
                                size = 120.dp
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (medicine.requiresRx) RxBadge()
                                SavingsPill(medicine.discountPercent)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                medicine.name,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DeepNavy
                            )
                            Text(
                                "${medicine.composition} • ${medicine.strength}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = NavyMuted
                            )
                            Text(
                                "Manufactured by ${medicine.manufacturer}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyMuted
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailTrustSticker(
                                    stickerRes = R.drawable.sticker_genuine_badge,
                                    label = "100% Genuine",
                                    modifier = Modifier.weight(1f)
                                )
                                DetailTrustSticker(
                                    stickerRes = R.drawable.sticker_health_shield,
                                    label = "Quality Checked",
                                    modifier = Modifier.weight(1f)
                                )
                                DetailTrustSticker(
                                    stickerRes = R.drawable.sticker_fast_delivery,
                                    label = "Express Drop",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Price card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = EmeraldSoft,
                        border = BorderStroke(1.dp, EmeraldBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Best Price", style = MaterialTheme.typography.labelSmall, color = EmeraldSavings)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        "₹${medicine.sellingPrice}",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DeepNavy
                                    )
                                    Text(
                                        "MRP ₹${medicine.mrp}",
                                        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                                        color = NavyMuted
                                    )
                                }
                                Text(medicine.packSize, style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                            }
                            if (medicine.savingsAmount > 0) {
                                Surface(color = EmeraldSavings, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        "Save ₹${medicine.savingsAmount}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Alternatives section
                if (alternatives.isNotEmpty()) {
                    item {
                        Text(
                            "Verified Same-Salt Alternatives",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepNavy
                        )
                    }
                    items(alternatives, key = { it.id }) { alt ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenProductDetail(alt.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, EmeraldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(alt.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                                    Text("${alt.manufacturer} • ${alt.packSize}", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                                    Text("₹${alt.sellingPrice} (${alt.discountPercent}% off)", style = MaterialTheme.typography.labelMedium, color = EmeraldSavings)
                                }
                                Button(
                                    onClick = { onAddToCart(alt) },
                                    modifier = Modifier.height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSavings),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Add Alt")
                                }
                            }
                        }
                    }
                    item {
                        NoticeBanner(
                            text = stringResource(R.string.substitute_disclaimer),
                            bgColor = AmberSoft,
                            tintColor = AmberWarn
                        )
                    }
                }

                // Specifications
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, OutlineLight)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Product Information", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                            Text(medicine.description, style = MaterialTheme.typography.bodyMedium, color = NavyMuted)
                            SpecRow("Composition", "${medicine.composition} ${medicine.strength}")
                            SpecRow("Dosage Form", medicine.dosageForm)
                            SpecRow("Pack Size", medicine.packSize)
                            SpecRow("Batch / Expiry", "${medicine.batchNumber} • ${medicine.expiryDate}")
                            SpecRow("Prescription", if (medicine.requiresRx) "Required (Rx)" else "Not Required (OTC)")
                            SpecRow("Storage", medicine.storageInfo)
                        }
                    }
                }
            }
        }

        // Sticky Add Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = SurfaceWhite,
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("₹${medicine.sellingPrice}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                    Text("Inclusive of all taxes", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                }
                if (cartQuantity > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        QuantityOrAddButton(cartQuantity, { onAddToCart(medicine) }, { onDecrementCart(medicine.id) })
                        Button(
                            onClick = onOpenCart,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Go to Cart")
                        }
                    }
                } else {
                    Button(
                        onClick = { onAddToCart(medicine) },
                        modifier = Modifier
                            .height(50.dp)
                            .width(180.dp)
                            .testTag("detail_add_to_cart"),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Add to Cart", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTrustSticker(
    stickerRes: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = BackgroundWarm,
        border = BorderStroke(1.dp, OutlineLight)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(stickerRes),
                contentDescription = label,
                modifier = Modifier.size(34.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = DeepNavy,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = NavyMuted, modifier = Modifier.weight(0.38f))
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = DeepNavy, modifier = Modifier.weight(0.62f))
    }
}
