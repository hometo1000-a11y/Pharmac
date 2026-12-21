package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val composition: String,
    val strength: String,
    val dosageForm: String, // "Tablets", "Capsules", "Syrup", "Device", "Cream", "Drops", "Powder"
    val manufacturer: String,
    val categoryId: String,
    val packSize: String,
    val mrp: Int,
    val sellingPrice: Int,
    val requiresRx: Boolean,
    val batchNumber: String,
    val expiryDate: String,
    val stockQty: Int,
    val substituteGroupId: String?,
    val isReferenceBrand: Boolean = false,
    val accentHex: Long = 0xFFE83E52,
    val description: String = "",
    val storageInfo: String = "Store in a cool, dry place below 25°C. Keep away from sunlight."
) {
    val discountPercent: Int
        get() = if (mrp > 0) (((mrp - sellingPrice) * 100) / mrp).coerceIn(0, 90) else 0

    val savingsAmount: Int
        get() = (mrp - sellingPrice).coerceAtLeast(0)
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val medicineId: Int,
    val quantity: Int
)

@Entity(tableName = "prescriptions")
data class PrescriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val patientName: String,
    val fileUri: String,
    val fileType: String, // "Image", "PDF"
    val status: String, // "Pending Review", "Verified", "Action Needed", "Rejected"
    val pharmacistRemarks: String,
    val uploadedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val itemsSummary: String,
    val itemCount: Int,
    val totalMrp: Int,
    val totalSelling: Int,
    val discountAmount: Int,
    val deliveryFee: Int,
    val finalAmount: Int,
    val paymentMethod: String,
    val customerName: String,
    val address: String,
    val status: String, // "Placed", "Rx Review", "Packed", "Out for Delivery", "Delivered"
    val deliveryPartner: String = "Unassigned",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val amount: Int,
    val isCredit: Boolean,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val minOrder: Int,
    val maxDiscount: Int,
    val isActive: Boolean = true
)
