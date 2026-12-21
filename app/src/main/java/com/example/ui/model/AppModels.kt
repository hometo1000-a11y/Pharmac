package com.example.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.CouponEntity
import com.example.data.local.MedicineEntity

enum class AppRole(val label: String) {
    CUSTOMER("Customer"),
    ADMIN("Admin"),
    PHARMACIST("Pharmacist"),
    DELIVERY("Delivery"),
}

enum class BottomTab(val label: String) {
    HOME("Home"),
    WALLET("Wallet"),
    ORDERS("Orders"),
    REFER("Refer"),
    EDGE("Edge"),
}

sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data object Categories : ScreenRoute
    data object Search : ScreenRoute
    data object Substitute : ScreenRoute
    data object Prescription : ScreenRoute
    data class ProductList(val categoryId: String?, val title: String) : ScreenRoute
    data class ProductDetail(val medicineId: Int) : ScreenRoute
    data object Cart : ScreenRoute
    data object Checkout : ScreenRoute
    data class OrderSuccess(val orderNumber: String, val amount: Int, val savings: Int) : ScreenRoute
    data object Wallet : ScreenRoute
    data object Orders : ScreenRoute
    data object Refer : ScreenRoute
    data object Edge : ScreenRoute
    data object AdminDashboard : ScreenRoute
    data object PharmacistDashboard : ScreenRoute
    data object DeliveryDashboard : ScreenRoute
}

data class PharmacyCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val icon: ImageVector,
    val bgColor: Color,
    val tintColor: Color,
    val subcategories: List<String>,
)

val pharmacyCategories: List<PharmacyCategory> = listOf(
    PharmacyCategory(
        id = "personal_care",
        title = "Personal Care",
        shortTitle = "Personal",
        icon = Icons.Rounded.Spa,
        bgColor = Color(0xFFFFF1F2),
        tintColor = Color(0xFFE11D48),
        subcategories = listOf("Vitamins", "Oral Care", "Hygiene")
    ),
    PharmacyCategory(
        id = "health_conditions",
        title = "Health Conditions",
        shortTitle = "Conditions",
        icon = Icons.Rounded.LocalHospital,
        bgColor = Color(0xFFF3E8FF),
        tintColor = Color(0xFF7C3AED),
        subcategories = listOf("Acidity & Gastro", "Thyroid", "Allergy")
    ),
    PharmacyCategory(
        id = "diabetes_heart",
        title = "Diabetes & Heart",
        shortTitle = "Diabetes",
        icon = Icons.Rounded.Favorite,
        bgColor = Color(0xFFFFE4E6),
        tintColor = Color(0xFFE83E52),
        subcategories = listOf("Blood Sugar", "Cholesterol", "BP Care")
    ),
    PharmacyCategory(
        id = "devices",
        title = "Healthcare Devices",
        shortTitle = "Devices",
        icon = Icons.Rounded.MonitorHeart,
        bgColor = Color(0xFFE0F2FE),
        tintColor = Color(0xFF0284C7),
        subcategories = listOf("Glucometers", "Oximeters", "BP Monitors")
    ),
    PharmacyCategory(
        id = "baby_mom",
        title = "Baby & Mom Care",
        shortTitle = "Baby & Mom",
        icon = Icons.Rounded.ChildCare,
        bgColor = Color(0xFFFCE7F3),
        tintColor = Color(0xFFDB2777),
        subcategories = listOf("Baby Lotion", "Nutrition", "Diapers")
    ),
    PharmacyCategory(
        id = "bone_joint",
        title = "Bone & Joint",
        shortTitle = "Bone & Joint",
        icon = Icons.Rounded.AccessibilityNew,
        bgColor = Color(0xFFFEF3C7),
        tintColor = Color(0xFFD97706),
        subcategories = listOf("Calcium", "Pain Gels", "Supports")
    ),
    PharmacyCategory(
        id = "cough_cold",
        title = "Cough & Cold",
        shortTitle = "Cold Care",
        icon = Icons.Rounded.Healing,
        bgColor = Color(0xFFDCFCE7),
        tintColor = Color(0xFF059669),
        subcategories = listOf("Fever", "Cough Syrup", "Lozenges")
    ),
    PharmacyCategory(
        id = "hair_care",
        title = "Hair Care",
        shortTitle = "Hair Care",
        icon = Icons.Rounded.Face,
        bgColor = Color(0xFFEDE9FE),
        tintColor = Color(0xFF6D28D9),
        subcategories = listOf("Hair Serum", "Shampoo", "Biotin")
    ),
    PharmacyCategory(
        id = "sexual_wellness",
        title = "Sexual Wellness",
        shortTitle = "Wellness",
        icon = Icons.Rounded.VolunteerActivism,
        bgColor = Color(0xFFFFE4E6),
        tintColor = Color(0xFFBE123C),
        subcategories = listOf("Protection", "Lubricants", "Intimate")
    ),
    PharmacyCategory(
        id = "body_care",
        title = "Body Care",
        shortTitle = "Body Care",
        icon = Icons.Rounded.Sanitizer,
        bgColor = Color(0xFFE0F2FE),
        tintColor = Color(0xFF0369A1),
        subcategories = listOf("Lotions", "Body Wash", "Sunscreen")
    ),
    PharmacyCategory(
        id = "skin_care",
        title = "Skin Care",
        shortTitle = "Skin Care",
        icon = Icons.Rounded.AutoAwesome,
        bgColor = Color(0xFFECFDF5),
        tintColor = Color(0xFF047857),
        subcategories = listOf("Cleansers", "Derma Creams", "Serums")
    ),
    PharmacyCategory(
        id = "misc",
        title = "Miscellaneous",
        shortTitle = "Essentials",
        icon = Icons.Rounded.MedicalServices,
        bgColor = Color(0xFFF1F5F9),
        tintColor = Color(0xFF334155),
        subcategories = listOf("ORS", "First Aid", "Thermometers")
    ),
)

data class DeliveryLocation(
    val area: String,
    val pinCode: String,
    val eta: String,
)

val savedLocations = listOf(
    DeliveryLocation("Indiranagar, Bengaluru", "560038", "Express 2 hrs"),
    DeliveryLocation("Koramangala 4th Block", "560034", "Express 90 mins"),
    DeliveryLocation("Bandra West, Mumbai", "400050", "Same-day 4 hrs"),
    DeliveryLocation("Hauz Khas, New Delhi", "110016", "Express 2 hrs"),
)

data class CartLineItem(
    val medicine: MedicineEntity,
    val quantity: Int,
) {
    val lineMrp: Int get() = medicine.mrp * quantity
    val lineSelling: Int get() = medicine.sellingPrice * quantity
    val lineSavings: Int get() = lineMrp - lineSelling
}

data class CartSummary(
    val lines: List<CartLineItem> = emptyList(),
    val appliedCoupon: CouponEntity? = null,
    val isEdgeMember: Boolean = false,
) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
    val totalMrp: Int get() = lines.sumOf { it.lineMrp }
    val totalSelling: Int get() = lines.sumOf { it.lineSelling }
    val medicineSavings: Int get() = (totalMrp - totalSelling).coerceAtLeast(0)
    val couponDiscount: Int
        get() {
            val c = appliedCoupon ?: return 0
            if (totalSelling < c.minOrder) return 0
            return ((totalSelling * c.discountPercent) / 100).coerceAtMost(c.maxDiscount)
        }
    val freeDeliveryThreshold: Int get() = 499
    val deliveryFee: Int
        get() = when {
            lines.isEmpty() -> 0
            isEdgeMember -> 0
            totalSelling >= freeDeliveryThreshold -> 0
            else -> 39
        }
    val remainingForFreeDelivery: Int
        get() = if (isEdgeMember) 0 else (freeDeliveryThreshold - totalSelling).coerceAtLeast(0)
    val totalSavings: Int get() = medicineSavings + couponDiscount + if (lines.isNotEmpty() && deliveryFee == 0) 39 else 0
    val finalPayable: Int get() = (totalSelling - couponDiscount + deliveryFee).coerceAtLeast(0)
    val hasRxItems: Boolean get() = lines.any { it.medicine.requiresRx }
}

data class NotificationItem(
    val id: Int,
    val title: String,
    val body: String,
    val timeAgo: String,
)
