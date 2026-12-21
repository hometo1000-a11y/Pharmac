package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MedicineEntity
import com.example.ui.model.CartSummary
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.SurfaceWhite

@Composable
fun PremiumRxLogo(modifier: Modifier = Modifier, lightText: Boolean = false) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (lightText) Color(0xFF1A243C) else DeepNavy),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.36f, h * 0.08f),
                    size = Size(w * 0.28f, h * 0.84f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.08f, h * 0.36f),
                    size = Size(w * 0.84f, h * 0.28f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawCircle(
                    color = CoralPrimary,
                    radius = w * 0.19f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawCircle(
                    color = EmeraldBright,
                    radius = w * 0.11f,
                    center = Offset(w * 0.84f, h * 0.18f)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Premium",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (lightText) Color.White else DeepNavy
            )
            Text(
                text = "Rx",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = CoralPrimary
            )
        }
    }
}

@Composable
fun MedicinePackArtwork(
    dosageForm: String,
    accentHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
) {
    val accent = Color(accentHex)
    val darkerAccent = Color(
        red = (accent.red * 0.68f).coerceIn(0f, 1f),
        green = (accent.green * 0.68f).coerceIn(0f, 1f),
        blue = (accent.blue * 0.68f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val lighterAccent = Color(
        red = (accent.red + (1f - accent.red) * 0.35f).coerceIn(0f, 1f),
        green = (accent.green + (1f - accent.green) * 0.35f).coerceIn(0f, 1f),
        blue = (accent.blue + (1f - accent.blue) * 0.35f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val icon = when (dosageForm) {
        "Device" -> Icons.Rounded.MonitorHeart
        "Syrup" -> Icons.Rounded.LocalPharmacy
        "Cream" -> Icons.Rounded.Sanitizer
        "Drops" -> Icons.Rounded.WaterDrop
        "Powder" -> Icons.Rounded.Vaccines
        else -> Icons.Rounded.Medication
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.22f),
                        accent.copy(alpha = 0.06f),
                        Color.White
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // 3D isometric box + soft studio ground shadow
        Canvas(modifier = Modifier.size(size * 0.88f)) {
            val w = this.size.width
            val h = this.size.height

            // Soft ground shadow oval
            drawOval(
                color = DeepNavy.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.14f, h * 0.78f),
                size = Size(w * 0.72f, h * 0.14f)
            )

            // 3D Side depth face (left extruded bevel)
            val leftFace = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.16f, h * 0.26f)
                lineTo(w * 0.30f, h * 0.18f)
                lineTo(w * 0.30f, h * 0.74f)
                lineTo(w * 0.16f, h * 0.82f)
                close()
            }
            drawPath(path = leftFace, color = darkerAccent)

            // 3D Top sunlit lid face
            val topFace = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.16f, h * 0.26f)
                lineTo(w * 0.30f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.18f)
                lineTo(w * 0.72f, h * 0.26f)
                close()
            }
            drawPath(path = topFace, color = lighterAccent)

            // 3D Front crisp glossy medicine box face
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, accent.copy(alpha = 0.10f))
                ),
                topLeft = Offset(w * 0.26f, h * 0.24f),
                size = Size(w * 0.56f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )

            // Accent color header band across the 3D box
            drawRoundRect(
                color = accent,
                topLeft = Offset(w * 0.26f, h * 0.24f),
                size = Size(w * 0.56f, h * 0.15f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )

            // Glossy diagonal specular highlight
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(w * 0.32f, h * 0.29f),
                end = Offset(w * 0.64f, h * 0.29f),
                strokeWidth = w * 0.03f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            // Subtle bottom right rim accent
            drawLine(
                color = accent.copy(alpha = 0.45f),
                start = Offset(w * 0.34f, h * 0.76f),
                end = Offset(w * 0.74f, h * 0.76f),
                strokeWidth = w * 0.035f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
        // Floating centered dosage icon on front face
        Icon(
            imageVector = icon,
            contentDescription = dosageForm,
            tint = accent,
            modifier = Modifier
                .padding(top = size * 0.12f, start = size * 0.06f)
                .size(size * 0.32f)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(listOf(accent, darkerAccent))
                )
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = dosageForm.take(3).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
fun MedicineGridCard3D(
    medicine: MedicineEntity,
    quantity: Int,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 3D layered bevel container with crisp drop shadow & 1:1 square artwork
    val accent = Color(medicine.accentHex)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFDDE3EF)) // lower 3D plinth lip
            .padding(bottom = 3.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
                .testTag("grid_medicine_card_${medicine.id}"),
            shape = RoundedCornerShape(18.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Color.White),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Strict 1:1 square 3D artwork box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(accent.copy(alpha = 0.14f), Color(0xFFF8FAFF))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    MedicinePackArtwork(
                        dosageForm = medicine.dosageForm,
                        accentHex = medicine.accentHex,
                        size = 76.dp
                    )
                    if (medicine.requiresRx) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(4.dp),
                            color = AmberSoft,
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                "Rx",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = AmberWarn
                            )
                        }
                    }
                    if (medicine.discountPercent >= 5) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp),
                            color = EmeraldSavings,
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                "-${medicine.discountPercent}%",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    ),
                    color = DeepNavy,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "₹${medicine.sellingPrice}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = DeepNavy
                    )
                    if (medicine.mrp > medicine.sellingPrice) {
                        Text(
                            text = "₹${medicine.mrp}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = NavyMuted
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                // Compact 48.dp touch-safe 3D ADD / Stepper bar
                if (quantity <= 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFFFF6476), CoralPrimary))
                            )
                            .clickable(onClick = onAdd)
                            .testTag("grid_add_${medicine.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ADD",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = Color.White
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldSavings
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clickable(onClick = onDecrement)
                                    .testTag("grid_dec_${medicine.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "−",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                            Text(
                                quantity.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clickable(onClick = onAdd)
                                    .testTag("grid_inc_${medicine.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RxBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = AmberSoft,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = "Rx",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = AmberWarn
        )
    }
}

@Composable
fun SavingsPill(discountPercent: Int, modifier: Modifier = Modifier) {
    if (discountPercent <= 0) return
    Surface(
        modifier = modifier,
        color = EmeraldSoft,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.5.dp, EmeraldBorder)
    ) {
        Text(
            text = "$discountPercent% OFF",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = EmeraldSavings
        )
    }
}

@Composable
fun QuantityOrAddButton(
    quantity: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "qty",
) {
    if (quantity <= 0) {
        Button(
            onClick = onAdd,
            modifier = modifier
                .height(48.dp)
                .testTag("${testTagPrefix}_add"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CoralSoft,
                contentColor = CoralPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.3f)),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("ADD", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
    } else {
        Surface(
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = CoralPrimary
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag("${testTagPrefix}_dec")
                ) {
                    Icon(
                        Icons.Rounded.Remove,
                        contentDescription = "Decrease quantity",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = quantity.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.testTag("${testTagPrefix}_inc")
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Increase quantity",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBarButton(
    placeholder: String,
    onClick: () -> Unit,
    onVoiceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_search_bar"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, OutlineLight),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = CoralPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = NavyMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onVoiceClick,
                modifier = Modifier.testTag("voice_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice search",
                    tint = DeepNavy,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MedicineListCard(
    medicine: MedicineEntity,
    quantity: Int,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("medicine_card_${medicine.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, OutlineLight),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MedicinePackArtwork(
                dosageForm = medicine.dosageForm,
                accentHex = medicine.accentHex,
                size = 76.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (medicine.requiresRx) RxBadge()
                    if (medicine.discountPercent >= 10) SavingsPill(medicine.discountPercent)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DeepNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${medicine.composition} • ${medicine.strength}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${medicine.manufacturer} • ${medicine.packSize}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8390AA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "₹${medicine.sellingPrice}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DeepNavy
                            )
                            if (medicine.mrp > medicine.sellingPrice) {
                                Text(
                                    text = "₹${medicine.mrp}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = NavyMuted
                                )
                            }
                        }
                        if (medicine.savingsAmount > 0) {
                            Text(
                                text = "Save ₹${medicine.savingsAmount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSavings
                            )
                        }
                    }
                    QuantityOrAddButton(
                        quantity = quantity,
                        onAdd = onAdd,
                        onDecrement = onDecrement,
                        testTagPrefix = "med_${medicine.id}"
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingCartSavingsBar(
    summary: CartSummary,
    onViewCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = summary.itemCount > 0,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onViewCart)
                .testTag("floating_cart_bar"),
            shape = RoundedCornerShape(18.dp),
            color = EmeraldSavings,
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.ShoppingBag,
                                contentDescription = "Cart",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${summary.itemCount} item${if (summary.itemCount > 1) "s" else ""} • ₹${summary.finalPayable}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = if (summary.totalSavings > 0)
                                    "You save ₹${summary.totalSavings} (MRP ₹${summary.totalMrp})"
                                else
                                    "MRP ₹${summary.totalMrp}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "View Cart",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open cart",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val progress = if (summary.isEdgeMember) 1f
                else (summary.totalSelling.toFloat() / summary.freeDeliveryThreshold.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.28f),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (summary.remainingForFreeDelivery == 0)
                        "Free express delivery unlocked!"
                    else
                        "Add ₹${summary.remainingForFreeDelivery} more for free delivery",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@Composable
fun NoticeBanner(
    text: String,
    bgColor: Color = EmeraldSoft,
    tintColor: Color = EmeraldSavings,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, tintColor.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                color = tintColor
            )
        }
    }
}

@Composable
fun TouchSafeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) DeepNavy else SurfaceWhite,
        border = BorderStroke(1.dp, if (selected) DeepNavy else OutlineLight)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else DeepNavy,
            maxLines = 1
        )
    }
}
