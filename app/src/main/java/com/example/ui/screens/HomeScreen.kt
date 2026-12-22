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
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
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
    var previewBanner by remember { mutableStateOf<HeroBannerItem?>(null) }
    var savedReminders by remember {
        mutableStateOf(listOf("Dolo-650 • 08:00 AM (Daily)", "Melmet SR 500 • 09:00 PM (After Dinner)"))
    }

    val heroBanners = remember {
        listOf(
            HeroBannerItem(
                imageRes = R.drawable.hero_doctor_recover,
                badge = "DOCTOR RECOMMENDED",
                title = "Recover Faster with Daily Nutrition",
                subtitle = "Immunity, energy, bone & heart wellness",
                ctaLabel = "Explore Vitamins",
                contentScale = ContentScale.Fit,
                bgColor = Color(0xFFF3F8FF),
                categoryId = "vitamins",
                categoryTitle = "Vitamins & Supplements"
            ),
            HeroBannerItem(
                imageRes = R.drawable.hero_complete_nutrition,
                badge = "MEN & WOMEN",
                title = "Complete Nutrition for Healthier You",
                subtitle = "Balanced daily multivitamin & mineral care",
                ctaLabel = "Shop Wellness",
                contentScale = ContentScale.Fit,
                bgColor = Color(0xFFEFF6FF),
                categoryId = "vitamins",
                categoryTitle = "Vitamins & Supplements"
            ),
            HeroBannerItem(
                imageRes = R.drawable.hero_women_multivitamin,
                badge = "WOMEN'S DAILY",
                title = "Daily Multivitamin & Glow Support",
                subtitle = "Skin, hair, nails, bones & hormonal balance",
                ctaLabel = "View Range",
                contentScale = ContentScale.Fit,
                bgColor = Color(0xFFFFF1F6),
                categoryId = "baby_mom",
                categoryTitle = "Baby & Mom Care"
            ),
            HeroBannerItem(
                imageRes = R.drawable.hero_franchise_india,
                badge = "PAN INDIA NETWORK",
                title = "Pharmivo Healthcare Distribution",
                subtitle = "Trusted quality & fast doorstep supply",
                ctaLabel = "Browse Catalog",
                contentScale = ContentScale.Fit,
                bgColor = Color(0xFFF0F9FF),
                categoryId = "",
                categoryTitle = "All Medicines"
            ),
            HeroBannerItem(
                imageRes = R.drawable.hero_men_multivitamin,
                badge = "FITNESS & ENERGY",
                title = "Men Multivitamin & Mineral Formula",
                subtitle = "Strength, focus, immunity & daily vitality",
                ctaLabel = "Shop Men Care",
                contentScale = ContentScale.Fit,
                bgColor = Color(0xFF0B162C),
                categoryId = "vitamins",
                categoryTitle = "Vitamins & Supplements"
            ),
            HeroBannerItem(
                imageRes = R.drawable.hero_max_force,
                badge = "HERBAL BLEND",
                title = "Max Force Vitality Capsules",
                subtitle = "Natural botanical extracts & stamina support",
                ctaLabel = "View Details",
                contentScale = ContentScale.Fit,
                bgColor = Color(0xFFE8F3FF),
                categoryId = "ayurveda",
                categoryTitle = "Ayurveda & Herbal"
            )
        )
    }

    val deliveryPartnerBanner = remember {
        HeroBannerItem(
            imageRes = R.drawable.hero_delivery_partner,
            badge = "DELIVERY PARTNER",
            title = "Safe & Fast Doorstep Delivery",
            subtitle = "Pharmivo × Xtraazenn Healthcare Express Network",
            ctaLabel = "Go to Cart",
            contentScale = ContentScale.Fit,
            bgColor = Color(0xFFF0F8FF),
            categoryId = "CART",
            categoryTitle = "Cart"
        )
    }

    val sealPartnerBanner = remember {
        HeroBannerItem(
            imageRes = R.drawable.hero_pharmivo_seal,
            badge = "OFFICIAL PARTNER",
            title = "Pharmivo × Xtraazenn Healthcare",
            subtitle = "Affordable medicine delivery at your doorstep",
            ctaLabel = "Compare Substitutes",
            contentScale = ContentScale.Fit,
            bgColor = Color.White,
            categoryId = "SUBSTITUTE",
            categoryTitle = "Substitutes"
        )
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

            // HERO SECTION: Auto-Scrolling Brand Banner Carousel + Delivery Strip + Partner Seal Spotlight
            item {
                Spacer(Modifier.height(14.dp))
                val heroPagerState = rememberPagerState(pageCount = { heroBanners.size })

                LaunchedEffect(heroPagerState.currentPage) {
                    delay(4200)
                    val nextPage = (heroPagerState.currentPage + 1) % heroBanners.size
                    heroPagerState.animateScrollToPage(nextPage)
                }

                HorizontalPager(
                    state = heroPagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_hero_carousel")
                ) { page ->
                    val banner = heroBanners[page]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFFCFD9EC))
                            .padding(bottom = 4.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { previewBanner = banner }
                                .testTag("home_hero_banner_$page"),
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, OutlineLight),
                            shadowElevation = 3.dp
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9.8f)
                                        .background(banner.bgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = banner.imageRes),
                                        contentDescription = banner.title,
                                        contentScale = banner.contentScale,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = Color(0xFF00459B).copy(alpha = 0.88f),
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "${page + 1}/${heroBanners.size}",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SurfaceWhite)
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = banner.badge,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.sp,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = Color(0xFF009B6A),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = banner.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = DeepNavy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = Color(0xFF00459B),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "View",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(heroBanners.size) { index ->
                        val active = heroPagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(0xFF00459B) else OutlineLight)
                        )
                    }
                }

                // Wide Delivery Partner Hero Banner (exact 3:1 aspect ratio, zero cropping)
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { previewBanner = deliveryPartnerBanner }
                        .testTag("hero_delivery_partner_banner"),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, OutlineLight),
                    shadowElevation = 2.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hero_delivery_partner),
                        contentDescription = "Pharmivo and Xtraazenn Delivery Partner Banner",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f)
                    )
                }

                // Brand Seal + Featured Wellness Spotlight Strip (all key posters visible at a glance)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroSpotlightTile(
                        imageRes = R.drawable.hero_pharmivo_seal,
                        label = "Official Seal",
                        bgColor = Color.White,
                        onClick = { previewBanner = sealPartnerBanner },
                        modifier = Modifier.weight(1f)
                    )
                    HeroSpotlightTile(
                        imageRes = R.drawable.hero_men_multivitamin,
                        label = "Men Care",
                        bgColor = Color(0xFF0B162C),
                        onClick = { previewBanner = heroBanners[4] },
                        modifier = Modifier.weight(1f)
                    )
                    HeroSpotlightTile(
                        imageRes = R.drawable.hero_women_multivitamin,
                        label = "Women Care",
                        bgColor = Color(0xFFFFF1F6),
                        onClick = { previewBanner = heroBanners[2] },
                        modifier = Modifier.weight(1f)
                    )
                    HeroSpotlightTile(
                        imageRes = R.drawable.hero_max_force,
                        label = "Max Force",
                        bgColor = Color(0xFFE8F3FF),
                        onClick = { previewBanner = heroBanners[5] },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Compact Substitute Savings Hero Strip (retains 60% off sticker & primary CTA)
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenSubstitute)
                        .testTag("hero_compare_cta"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF2F5),
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.sticker_discount_60),
                            contentDescription = "Up to 60 percent off",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(48.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DeepNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Same salt, same strength • Save up to 60%",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = NavyMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = CoralPrimary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Compare",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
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

    previewBanner?.let { banner ->
        Dialog(
            onDismissRequest = { previewBanner = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceWhite,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = banner.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF009B6A)
                            )
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DeepNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { previewBanner = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close banner preview", tint = DeepNavy)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(banner.bgColor)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = banner.imageRes),
                            contentDescription = banner.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyMuted
                        )
                        Button(
                            onClick = {
                                val target = banner.categoryId
                                val title = banner.categoryTitle
                                previewBanner = null
                                when (target) {
                                    "CART" -> onOpenCart()
                                    "SUBSTITUTE" -> onOpenSubstitute()
                                    else -> onOpenCategory(target, title)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00459B))
                        ) {
                            Text(banner.ctaLabel, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

private data class HeroBannerItem(
    val imageRes: Int,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val contentScale: ContentScale,
    val bgColor: Color,
    val categoryId: String,
    val categoryTitle: String,
)

@Composable
private fun HeroSpotlightTile(
    imageRes: Int,
    label: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, OutlineLight),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(4.dp))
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
            Spacer(Modifier.height(2.dp))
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
