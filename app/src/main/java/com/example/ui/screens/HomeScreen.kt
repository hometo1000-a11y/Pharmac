package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.MedicineEntity
import com.example.ui.components.FloatingCartSavingsBar
import com.example.ui.components.MedicineGridCard3D
import com.example.ui.components.MedicinePackArtwork
import com.example.ui.components.PremiumRxLogo
import com.example.ui.components.SearchBarButton
import com.example.ui.model.AppRole
import com.example.ui.model.CartSummary
import com.example.ui.model.DeliveryLocation
import com.example.ui.model.NotificationItem
import com.example.ui.model.pharmacyCategories
import com.example.ui.model.savedLocations
import com.example.ui.theme.BackgroundWarm
import com.example.ui.theme.CoralBlush
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    location: DeliveryLocation,
    medicines: List<MedicineEntity>,
    cartQuantities: Map<Int, Int>,
    cartSummary: CartSummary,
    notifications: List<NotificationItem>,
    onSelectLocation: (DeliveryLocation) -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenPrescription: () -> Unit,
    onOpenSubstitute: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenCategory: (String, String) -> Unit,
    onOpenProductDetail: (Int) -> Unit,
    onOpenCart: () -> Unit,
    onAddToCart: (MedicineEntity) -> Unit,
    onDecrementCart: (Int) -> Unit,
    onSwitchRole: (AppRole) -> Unit,
    onVoiceResultError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showLocationSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showNotifSheet by remember { mutableStateOf(false) }
    var showReminderSheet by remember { mutableStateOf(false) }
    var savedReminders by remember {
        mutableStateOf(listOf("Dolo-650 • 08:00 AM (Daily)", "Melmet SR 500 • 09:00 PM (After Dinner)"))
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val query = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!query.isNullOrBlank()) {
                onOpenSearch(query)
            }
        }
    }

    val triggerVoiceSearch: () -> Unit = {
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak medicine or salt name")
            }
            voiceLauncher.launch(intent)
        }.onFailure {
            onVoiceResultError("Voice search unavailable on this device. Tap search to type.")
        }
    }

    val bestSavingsMeds = remember(medicines) {
        medicines.filter { !it.isReferenceBrand && it.substituteGroupId != null }
            .sortedByDescending { it.discountPercent }
            .take(6)
    }

    val bestsellers = remember(medicines) {
        medicines.take(12)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (cartSummary.itemCount > 0) 118.dp else 24.dp)
        ) {
            // Sticky-style Top Header Card
            item {
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PremiumRxLogo()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { showNotifSheet = true },
                                    modifier = Modifier.testTag("home_notifications_button")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = CoralPrimary) {
                                                Text("${notifications.size}")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Rounded.Notifications,
                                            contentDescription = "Notifications",
                                            tint = DeepNavy
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onOpenCart,
                                    modifier = Modifier.testTag("home_cart_button")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (cartSummary.itemCount > 0) {
                                                Badge(containerColor = EmeraldSavings) {
                                                    Text("${cartSummary.itemCount}")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Rounded.ShoppingCart,
                                            contentDescription = "Shopping cart",
                                            tint = DeepNavy
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showProfileSheet = true },
                                    modifier = Modifier.testTag("home_profile_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(CoralSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = "Profile and dashboards",
                                            tint = CoralPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Location & ETA Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showLocationSheet = true }
                                .padding(vertical = 6.dp)
                                .testTag("location_picker_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = "Delivery location",
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${location.area} • ${location.pinCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Change location",
                                    tint = NavyMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Surface(
                                color = EmeraldSoft,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = location.eta,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldSavings
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        SearchBarButton(
                            placeholder = stringResource(R.string.search_hint),
                            onClick = { onOpenSearch("") },
                            onVoiceClick = triggerVoiceSearch
                        )
                    }
                }
            }

            // Hero Promotional Banner (3D elevated plinth with Doctor + 60% OFF stickers)
            item {
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(CoralPrimary.copy(alpha = 0.24f))
                        .padding(bottom = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFFF4F6), Color(0xFFFFE4EA), Color(0xFFEAF3FF))
                                )
                            )
                            .clickable(onClick = onOpenSubstitute)
                            .testTag("home_hero_banner")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.sticker_doctor),
                            contentDescription = "Doctor recommending verified branded substitutes",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 4.dp)
                                .size(168.dp)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.sticker_discount_60),
                            contentDescription = "Up to 60 percent off",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 10.dp)
                                .size(74.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(0.58f)) {
                                Surface(
                                    color = DeepNavy,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.hero_badge),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.hero_title),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 24.sp
                                    ),
                                    color = DeepNavy
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Save up to 60% with pharmacist-reviewed options.",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                                    color = NavyMuted
                                )
                            }
                            Button(
                                onClick = onOpenSubstitute,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_compare_cta"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                Text(
                                    stringResource(R.string.hero_cta),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4-Tile Quick Actions Strip with custom 3D stickers
            item {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StickerQuickTile(
                        title = "Add Rx",
                        stickerRes = R.drawable.sticker_rx_checklist,
                        bgColor = Color(0xFFEFF6FF),
                        onClick = onOpenPrescription,
                        modifier = Modifier.weight(1f).testTag("quick_add_rx")
                    )
                    StickerQuickTile(
                        title = "Scan & Order",
                        stickerRes = R.drawable.sticker_scan_order,
                        bgColor = Color(0xFFF5F3FF),
                        onClick = onOpenPrescription,
                        modifier = Modifier.weight(1f).testTag("quick_scan_order")
                    )
                    StickerQuickTile(
                        title = "Need Help?",
                        stickerRes = R.drawable.sticker_support,
                        bgColor = Color(0xFFECFDF5),
                        onClick = {
                            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001234567"))
                            runCatching { context.startActivity(dial) }
                        },
                        modifier = Modifier.weight(1f).testTag("quick_order_call")
                    )
                    StickerQuickTile(
                        title = "Reminder",
                        stickerRes = R.drawable.sticker_reminder,
                        bgColor = Color(0xFFFFF1F2),
                        onClick = { showReminderSheet = true },
                        modifier = Modifier.weight(1f).testTag("quick_reminder")
                    )
                }
            }

            // 3D Trust Badge Strip
            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrustStickerChip(R.drawable.sticker_genuine_badge, "100% Genuine", Modifier.weight(1f))
                    TrustStickerChip(R.drawable.sticker_health_shield, "Verified Safe", Modifier.weight(1f))
                    TrustStickerChip(R.drawable.sticker_fast_delivery, "Fast 2 Hr", Modifier.weight(1f))
                }
            }

            // Horizontal Promotional Banner Slider
            item {
                Spacer(Modifier.height(16.dp))
                val pagerState = rememberPagerState(pageCount = { 3 })
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    when (page) {
                        0 -> StickerPromoBanner(
                            stickerRes = R.drawable.sticker_free_delivery,
                            tag = "EXPRESS SHIPPING",
                            title = "Free Delivery",
                            subtitle = "Zero fee on orders above ₹499 or with Edge",
                            colors = listOf(Color(0xFF0F2C6B), Color(0xFF1D4ED8)),
                            onClick = onOpenCart
                        )
                        1 -> StickerPromoBanner(
                            stickerRes = R.drawable.sticker_family_care,
                            tag = "FAMILY CARE",
                            title = "Complete Family Wellness",
                            subtitle = "Baby, mom & daily immunity essentials",
                            colors = listOf(Color(0xFFFFEFF4), Color(0xFFFFD8E4)),
                            darkText = true,
                            onClick = { onOpenCategory("baby_mom", "Baby & Mom Care") }
                        )
                        else -> StickerPromoBanner(
                            stickerRes = R.drawable.sticker_save_more,
                            tag = "CODE: FIRST20",
                            title = "Save More Every Order",
                            subtitle = "Compare salts & unlock extra 20% off",
                            colors = listOf(RoyalPurple, Color(0xFF5B21B6)),
                            onClick = onOpenSubstitute
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) CoralPrimary else OutlineLight)
                        )
                    }
                }
            }

            // Shop by Category Preview Row
            item {
                Spacer(Modifier.height(18.dp))
                SectionHeader(
                    title = stringResource(R.string.shop_by_category),
                    actionLabel = "View All",
                    onAction = onOpenCategories,
                    testTag = "see_all_categories"
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(pharmacyCategories.take(8)) { cat ->
                        Column(
                            modifier = Modifier
                                .width(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenCategory(cat.id, cat.title) }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(cat.bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.title,
                                    tint = cat.tintColor,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cat.shortTitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = DeepNavy,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Highlighted Substitute Savings Carousel (3D 1:1 cards)
            if (bestSavingsMeds.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(20.dp))
                    SectionHeader(
                        title = "Top Substitute Savings",
                        actionLabel = "Compare All",
                        onAction = onOpenSubstitute,
                        badgeStickerRes = R.drawable.sticker_compare_save,
                        testTag = "home_compare_all"
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bestSavingsMeds, key = { it.id }) { med ->
                            MedicineGridCard3D(
                                medicine = med,
                                quantity = cartQuantities[med.id] ?: 0,
                                onClick = { onOpenProductDetail(med.id) },
                                onAdd = { onAddToCart(med) },
                                onDecrement = { onDecrementCart(med.id) },
                                modifier = Modifier.width(126.dp)
                            )
                        }
                    }
                }
            }

            // Admin / Operations Quick Entry Card
            item {
                Spacer(Modifier.height(20.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showProfileSheet = true }
                        .testTag("home_role_switcher_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = DeepNavy
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Explore Pharmacy Dashboards",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    "Admin • Pharmacist • Delivery partner views",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open dashboards",
                            tint = Color.White
                        )
                    }
                }
            }

            // Popular Medicines 3-Column 1:1 3D Grid
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    title = "Popular Medicines",
                    actionLabel = "All Items",
                    badgeStickerRes = R.drawable.sticker_best_seller,
                    onAction = { onOpenCategory("", "All Medicines") }
                )
                Spacer(Modifier.height(10.dp))
            }

            items(bestsellers.chunked(3)) { rowMeds ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowMeds.forEach { med ->
                        MedicineGridCard3D(
                            medicine = med,
                            quantity = cartQuantities[med.id] ?: 0,
                            onClick = { onOpenProductDetail(med.id) },
                            onAdd = { onAddToCart(med) },
                            onDecrement = { onDecrementCart(med.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowMeds.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Floating Emerald Cart Savings Bar
        FloatingCartSavingsBar(
            summary = cartSummary,
            onViewCart = onOpenCart,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showLocationSheet) {
        ModalBottomSheet(onDismissRequest = { showLocationSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Select Delivery Location", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                savedLocations.forEach { loc ->
                    val selected = loc.pinCode == location.pinCode
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectLocation(loc)
                                showLocationSheet = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CoralSoft else SurfaceWhite,
                        border = BorderStroke(1.dp, if (selected) CoralPrimary else OutlineLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(loc.area, style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                                Text("PIN ${loc.pinCode} • ${loc.eta}", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = CoralPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showProfileSheet) {
        ModalBottomSheet(onDismissRequest = { showProfileSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Switch Workspace Role", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Preview all PremiumRx portals synced to the same local database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyMuted
                )
                Spacer(Modifier.height(12.dp))
                listOf(
                    Triple(AppRole.CUSTOMER, "Customer Pharmacy App", "Shop, compare substitutes, upload prescriptions"),
                    Triple(AppRole.ADMIN, "Admin Dashboard (Dark)", "Analytics, medicine CRUD, orders & inventory"),
                    Triple(AppRole.PHARMACIST, "Pharmacist Desk", "Review prescriptions & verify substitutions"),
                    Triple(AppRole.DELIVERY, "Delivery Partner", "Pickups, order status & completed drops"),
                ).forEach { (r, title, sub) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showProfileSheet = false
                                onSwitchRole(r)
                            }
                            .testTag("switch_role_${r.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (r == AppRole.ADMIN) DeepNavy else SurfaceWhite,
                        border = BorderStroke(1.dp, if (r == AppRole.ADMIN) DeepNavy else OutlineLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = if (r == AppRole.ADMIN) Color.White else CoralPrimary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (r == AppRole.ADMIN) Color.White else DeepNavy
                                )
                                Text(
                                    sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (r == AppRole.ADMIN) Color.White.copy(alpha = 0.78f) else NavyMuted
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showNotifSheet) {
        ModalBottomSheet(onDismissRequest = { showNotifSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Notifications", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                notifications.forEach { n ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                                Text(n.timeAgo, style = MaterialTheme.typography.labelSmall, color = NavyMuted)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showReminderSheet) {
        var newMed by remember { mutableStateOf("") }
        var newTime by remember { mutableStateOf("08:00 AM") }
        ModalBottomSheet(onDismissRequest = { showReminderSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.sticker_reminder),
                        contentDescription = "Medicine reminder",
                        modifier = Modifier.size(52.dp)
                    )
                    Column {
                        Text("Medicine Reminders", style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                        Text("Saved locally on this device", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                    }
                }
                androidx.compose.material3.OutlinedTextField(
                    value = newMed,
                    onValueChange = { newMed = it },
                    label = { Text("Medicine name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.material3.OutlinedTextField(
                    value = newTime,
                    onValueChange = { newTime = it },
                    label = { Text("Time (e.g. 09:00 PM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (newMed.isNotBlank()) {
                            savedReminders = savedReminders + "${newMed.trim()} • ${newTime.trim()}"
                            newMed = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Add Reminder") }
                savedReminders.forEach { item ->
                    Surface(
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item, style = MaterialTheme.typography.bodyMedium, color = DeepNavy, modifier = Modifier.weight(1f))
                            TextButton(onClick = { savedReminders = savedReminders - item }) {
                                Text("Remove", color = CoralPrimary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StickerQuickTile(
    title: String,
    stickerRes: Int,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFDDE3EF))
            .padding(bottom = 3.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Color.White),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = stickerRes),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = DeepNavy,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TrustStickerChip(
    stickerRes: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, OutlineLight),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = stickerRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                ),
                color = DeepNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StickerPromoBanner(
    stickerRes: Int,
    tag: String,
    title: String,
    subtitle: String,
    colors: List<Color>,
    darkText: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7.8f)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Image(
            painter = painterResource(id = stickerRes),
            contentDescription = title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(124.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 110.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (darkText) CoralPrimary else Color(0xFFFDE68A)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (darkText) DeepNavy else Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (darkText) NavyMuted else Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    badgeStickerRes: Int? = null,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (badgeStickerRes != null) {
                Image(
                    painter = painterResource(id = badgeStickerRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DeepNavy
            )
        }
        TextButton(
            onClick = onAction,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        ) {
            Text(
                actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = CoralPrimary
            )
        }
    }
}
