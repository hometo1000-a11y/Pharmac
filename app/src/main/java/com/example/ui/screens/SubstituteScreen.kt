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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MedicineEntity
import com.example.ui.components.NoticeBanner
import com.example.ui.components.QuantityOrAddButton
import com.example.ui.components.RxBadge
import com.example.ui.components.SavingsPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BackgroundWarm
import com.example.ui.theme.CoralBlush
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubstituteScreen(
    medicines: List<MedicineEntity>,
    cartQuantities: Map<Int, Int>,
    onBack: () -> Unit,
    onOpenProductDetail: (Int) -> Unit,
    onAddToCart: (MedicineEntity) -> Unit,
    onDecrementCart: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    var search by remember { mutableStateOf("") }

    val grouped = remember(medicines, search) {
        val q = search.trim().lowercase()
        medicines
            .filter { it.substituteGroupId != null }
            .groupBy { it.substituteGroupId!! }
            .values
            .filter { group ->
                q.isEmpty() || group.any {
                    it.name.lowercase().contains(q) ||
                        it.composition.lowercase().contains(q) ||
                        it.manufacturer.lowercase().contains(q)
                }
            }
            .map { group -> group.sortedWith(compareByDescending<MedicineEntity> { it.isReferenceBrand }.thenBy { it.sellingPrice }) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        TopAppBar(
            title = {
                Text(
                    "Substitute Finder",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("substitute_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search brand or salt (e.g., Pan-40, Metformin)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CoralPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("substitute_search_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = OutlineLight
                    )
                )
            }

            // Doctor & Compare Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFF2F4), Color(0xFFEAF3FF))
                            )
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sticker_doctor),
                        contentDescription = "Doctor explaining same composition substitutes",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp)
                            .size(140.dp)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.sticker_compare_save),
                        contentDescription = "Compare and save",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 104.dp)
                            .size(64.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "WHY CHOOSE SUBSTITUTES?",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CoralPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Same Salt.\nSame Strength.\nLower Price.",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = DeepNavy
                        )
                    }
                }
            }

            // 3 Trust Pillars
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrustPillarCard("Same\nComposition", Icons.Rounded.Science, PurpleSoft, RoyalPurple, Modifier.weight(1f))
                    TrustPillarCard("Certified\nMakers", Icons.Rounded.Factory, CoralSoft, CoralPrimary, Modifier.weight(1f))
                    TrustPillarCard("Save Up To\n60%", Icons.Rounded.Savings, EmeraldSoft, EmeraldSavings, Modifier.weight(1f))
                }
            }

            item {
                NoticeBanner(
                    text = stringResource(R.string.substitute_disclaimer),
                    bgColor = AmberSoft,
                    tintColor = AmberWarn
                )
            }

            // Comparison Groups
            items(grouped) { group ->
                val original = group.first()
                val lowestPrice = group.minOf { it.sellingPrice }
                val maxSave = (original.mrp - lowestPrice).coerceAtLeast(0)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, OutlineLight),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${original.composition} • ${original.strength}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DeepNavy
                                )
                                Text(
                                    "${original.dosageForm} • ${original.packSize}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyMuted
                                )
                            }
                            if (maxSave > 0) {
                                Surface(color = EmeraldSoft, shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        "Save up to ₹$maxSave",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldSavings
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        group.forEachIndexed { idx, med ->
                            val isBest = med.sellingPrice == lowestPrice && !med.isReferenceBrand
                            val tag = when {
                                med.isReferenceBrand -> "Original Brand"
                                isBest -> "Best Value Substitute"
                                else -> "Substitute ${('A' + (idx - 1))}"
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenProductDetail(med.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isBest) EmeraldSoft.copy(alpha = 0.65f) else BackgroundWarm,
                                border = BorderStroke(
                                    width = if (isBest) 1.5.dp else 1.dp,
                                    color = if (isBest) EmeraldBorder else OutlineLight
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                tag,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isBest) EmeraldSavings else NavyMuted
                                            )
                                            if (med.requiresRx) RxBadge()
                                        }
                                        Text(
                                            med.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DeepNavy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            med.manufacturer,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NavyMuted
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                "₹${med.sellingPrice}",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (isBest) EmeraldSavings else DeepNavy
                                            )
                                            Text(
                                                "₹${med.mrp}",
                                                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                                color = NavyMuted
                                            )
                                            SavingsPill(med.discountPercent)
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    QuantityOrAddButton(
                                        quantity = cartQuantities[med.id] ?: 0,
                                        onAdd = { onAddToCart(med) },
                                        onDecrement = { onDecrementCart(med.id) },
                                        testTagPrefix = "sub_${med.id}"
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

@Composable
private fun TrustPillarCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = DeepNavy,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
