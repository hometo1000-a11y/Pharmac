package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = if (lightText) BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)) else BorderStroke(1.dp, OutlineLight),
            shadowElevation = if (lightText) 0.dp else 1.dp
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_app_logo),
                contentDescription = "Pharmivo app logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(40.dp)
                    .padding(2.dp)
            )
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "PHARMI",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = if (lightText) Color.White else Color(0xFF00459B)
                )
                Text(
                    text = "VO",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = Color(0xFF009B6A)
                )
            }
            Text(
                text = "Your Medicines. Our Priority.",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = if (lightText) Color.White.copy(alpha = 0.78f) else NavyMuted,
                maxLines = 1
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
    val stickerRes = when (dosageForm) {
        "Tablets" -> R.drawable.sticker_capsule_tablet
        "Capsules", "Syrup" -> R.drawable.sticker_med_bottle
        "Device" -> R.drawable.sticker_heart_health
        "Cream", "Drops" -> R.drawable.sticker_natural
        "Powder" -> R.drawable.sticker_essentials
        else -> R.drawable.sticker_capsule_tablet
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.16f),
                        accent.copy(alpha = 0.04f),
                        Color.White
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle 3D ground shadow beneath floating sticker
        Canvas(modifier = Modifier.size(size * 0.85f)) {
            drawOval(
                color = DeepNavy.copy(alpha = 0.12f),
                topLeft = Offset(this.size.width * 0.16f, this.size.height * 0.84f),
                size = Size(this.size.width * 0.68f, this.size.height * 0.10f)
            )
        }
        Image(
            painter = painterResource(id = stickerRes),
            contentDescription = dosageForm,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.88f)
                .padding(bottom = 2.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(3.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(accent.copy(alpha = 0.92f))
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
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.sticker_med_cart),
                                contentDescription = "Cart",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(38.dp)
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
