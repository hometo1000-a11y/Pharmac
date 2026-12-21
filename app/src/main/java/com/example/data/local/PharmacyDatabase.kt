package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MedicineEntity::class,
        CartItemEntity::class,
        PrescriptionEntity::class,
        OrderEntity::class,
        WalletTransactionEntity::class,
        CouponEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PharmacyDatabase : RoomDatabase() {
    abstract fun pharmacyDao(): PharmacyDao

    companion object {
        @Volatile
        private var INSTANCE: PharmacyDatabase? = null

        fun getInstance(context: Context): PharmacyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PharmacyDatabase::class.java,
                    "premiumrx_local.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}

object DemoSeedData {
    val medicines: List<MedicineEntity> = listOf(
        // Substitute Group 1: Paracetamol 650mg
        MedicineEntity(
            name = "Dolo-650 Tablet",
            composition = "Paracetamol",
            strength = "650 mg",
            dosageForm = "Tablets",
            manufacturer = "Micro Labs Ltd",
            categoryId = "cough_cold",
            packSize = "Strip of 15 tablets",
            mrp = 35,
            sellingPrice = 31,
            requiresRx = false,
            batchNumber = "ML650A",
            expiryDate = "09/2028",
            stockQty = 140,
            substituteGroupId = "sub_para650",
            isReferenceBrand = true,
            accentHex = 0xFFE83E52,
            description = "Trusted analgesic and antipyretic for fever, headache, and mild body pain."
        ),
        MedicineEntity(
            name = "Calpol 650 Plus",
            composition = "Paracetamol",
            strength = "650 mg",
            dosageForm = "Tablets",
            manufacturer = "GSK Pharmaceuticals",
            categoryId = "cough_cold",
            packSize = "Strip of 15 tablets",
            mrp = 35,
            sellingPrice = 24,
            requiresRx = false,
            batchNumber = "GS65B2",
            expiryDate = "11/2028",
            stockQty = 98,
            substituteGroupId = "sub_para650",
            isReferenceBrand = false,
            accentHex = 0xFF0284C7,
            description = "Equivalent 650mg paracetamol formulation from certified manufacturer."
        ),
        MedicineEntity(
            name = "Pacimol 650 Tablet",
            composition = "Paracetamol",
            strength = "650 mg",
            dosageForm = "Tablets",
            manufacturer = "Ipca Laboratories",
            categoryId = "cough_cold",
            packSize = "Strip of 15 tablets",
            mrp = 34,
            sellingPrice = 18,
            requiresRx = false,
            batchNumber = "IP92K1",
            expiryDate = "08/2028",
            stockQty = 210,
            substituteGroupId = "sub_para650",
            isReferenceBrand = false,
            accentHex = 0xFF059669,
            description = "Value branded substitute containing the exact same Paracetamol 650mg salt."
        ),

        // Substitute Group 2: Pantoprazole 40mg
        MedicineEntity(
            name = "Pan-40 Tablet",
            composition = "Pantoprazole",
            strength = "40 mg",
            dosageForm = "Tablets",
            manufacturer = "Alkem Laboratories",
            categoryId = "health_conditions",
            packSize = "Strip of 15 tablets",
            mrp = 165,
            sellingPrice = 148,
            requiresRx = true,
            batchNumber = "AK40P1",
            expiryDate = "04/2028",
            stockQty = 82,
            substituteGroupId = "sub_panto40",
            isReferenceBrand = true,
            accentHex = 0xFF6D28D9,
            description = "Proton pump inhibitor prescribed for acidity, GERD, and gastric ulcers."
        ),
        MedicineEntity(
            name = "Pantocid 40",
            composition = "Pantoprazole",
            strength = "40 mg",
            dosageForm = "Tablets",
            manufacturer = "Sun Pharma",
            categoryId = "health_conditions",
            packSize = "Strip of 15 tablets",
            mrp = 162,
            sellingPrice = 96,
            requiresRx = true,
            batchNumber = "SP40C9",
            expiryDate = "07/2028",
            stockQty = 115,
            substituteGroupId = "sub_panto40",
            isReferenceBrand = false,
            accentHex = 0xFF0284C7,
            description = "WHO-GMP manufactured Pantoprazole 40mg gastro-resistant tablet."
        ),
        MedicineEntity(
            name = "Pantop-40 Value",
            composition = "Pantoprazole",
            strength = "40 mg",
            dosageForm = "Tablets",
            manufacturer = "Aristo Pharma",
            categoryId = "health_conditions",
            packSize = "Strip of 15 tablets",
            mrp = 160,
            sellingPrice = 69,
            requiresRx = true,
            batchNumber = "AR77P4",
            expiryDate = "10/2028",
            stockQty = 165,
            substituteGroupId = "sub_panto40",
            isReferenceBrand = false,
            accentHex = 0xFF059669,
            description = "Save up to 58% with verified equivalent Pantoprazole 40mg after pharmacist review."
        ),

        // Substitute Group 3: Metformin 500mg
        MedicineEntity(
            name = "Glycomet 500 SR",
            composition = "Metformin Hydrochloride",
            strength = "500 mg",
            dosageForm = "Tablets",
            manufacturer = "USV Pvt Ltd",
            categoryId = "diabetes_heart",
            packSize = "Strip of 20 tablets",
            mrp = 100,
            sellingPrice = 92,
            requiresRx = true,
            batchNumber = "US50M2",
            expiryDate = "12/2028",
            stockQty = 74,
            substituteGroupId = "sub_met500",
            isReferenceBrand = true,
            accentHex = 0xFF2D1863,
            description = "Sustained-release blood glucose management tablet prescribed for Type 2 diabetes."
        ),
        MedicineEntity(
            name = "Cetapin XR 500",
            composition = "Metformin Hydrochloride",
            strength = "500 mg",
            dosageForm = "Tablets",
            manufacturer = "Sanofi India",
            categoryId = "diabetes_heart",
            packSize = "Strip of 20 tablets",
            mrp = 100,
            sellingPrice = 60,
            requiresRx = true,
            batchNumber = "SN50X1",
            expiryDate = "06/2028",
            stockQty = 128,
            substituteGroupId = "sub_met500",
            isReferenceBrand = false,
            accentHex = 0xFF0284C7,
            description = "Equivalent Metformin 500mg extended release formulation with doctor approval."
        ),
        MedicineEntity(
            name = "Melmet SR 500",
            composition = "Metformin Hydrochloride",
            strength = "500 mg",
            dosageForm = "Tablets",
            manufacturer = "Cipla Ltd",
            categoryId = "diabetes_heart",
            packSize = "Strip of 20 tablets",
            mrp = 100,
            sellingPrice = 45,
            requiresRx = true,
            batchNumber = "CP50S8",
            expiryDate = "09/2028",
            stockQty = 190,
            substituteGroupId = "sub_met500",
            isReferenceBrand = false,
            accentHex = 0xFF059669,
            description = "Same salt, same strength sustained release alternative saving ₹55 per strip."
        ),

        // Substitute Group 4: Atorvastatin 10mg
        MedicineEntity(
            name = "Atorva 10 Tablet",
            composition = "Atorvastatin",
            strength = "10 mg",
            dosageForm = "Tablets",
            manufacturer = "Zydus Cadila",
            categoryId = "diabetes_heart",
            packSize = "Strip of 15 tablets",
            mrp = 140,
            sellingPrice = 126,
            requiresRx = true,
            batchNumber = "ZY10A4",
            expiryDate = "05/2028",
            stockQty = 65,
            substituteGroupId = "sub_ator10",
            isReferenceBrand = true,
            accentHex = 0xFFE83E52,
            description = "Cholesterol-lowering statin prescribed for cardiovascular health."
        ),
        MedicineEntity(
            name = "Lipikind 10",
            composition = "Atorvastatin",
            strength = "10 mg",
            dosageForm = "Tablets",
            manufacturer = "Mankind Pharma",
            categoryId = "diabetes_heart",
            packSize = "Strip of 15 tablets",
            mrp = 138,
            sellingPrice = 74,
            requiresRx = true,
            batchNumber = "MK10L7",
            expiryDate = "08/2028",
            stockQty = 120,
            substituteGroupId = "sub_ator10",
            isReferenceBrand = false,
            accentHex = 0xFF059669,
            description = "Quality-tested Atorvastatin 10mg substitute at nearly half the MRP."
        ),
        MedicineEntity(
            name = "Storvas 10 Rx",
            composition = "Atorvastatin",
            strength = "10 mg",
            dosageForm = "Tablets",
            manufacturer = "Sun Pharma",
            categoryId = "diabetes_heart",
            packSize = "Strip of 15 tablets",
            mrp = 140,
            sellingPrice = 62,
            requiresRx = true,
            batchNumber = "SP10S2",
            expiryDate = "11/2028",
            stockQty = 152,
            substituteGroupId = "sub_ator10",
            isReferenceBrand = false,
            accentHex = 0xFF059669,
            description = "Verified bioequivalent Atorvastatin 10mg for chronic heart care savings."
        ),

        // Remaining Categories (12 categories fully represented!)
        MedicineEntity(
            name = "AccuCheck Smart Glucometer",
            composition = "Blood Glucose Monitor Kit",
            strength = "Digital + 10 Strips",
            dosageForm = "Device",
            manufacturer = "Roche Diagnostics",
            categoryId = "devices",
            packSize = "1 Kit Box",
            mrp = 1499,
            sellingPrice = 1099,
            requiresRx = false,
            batchNumber = "RD88G1",
            expiryDate = "12/2029",
            stockQty = 34,
            substituteGroupId = null,
            accentHex = 0xFF2D1863,
            description = "Rapid 5-second blood glucose monitoring kit with digital memory log."
        ),
        MedicineEntity(
            name = "Shelcal 500 Calcium + D3",
            composition = "Elemental Calcium + Vit D3",
            strength = "500 mg / 250 IU",
            dosageForm = "Tablets",
            manufacturer = "Torrent Pharma",
            categoryId = "bone_joint",
            packSize = "Strip of 15 tablets",
            mrp = 144,
            sellingPrice = 112,
            requiresRx = false,
            batchNumber = "TR50D3",
            expiryDate = "10/2028",
            stockQty = 180,
            substituteGroupId = null,
            accentHex = 0xFFD97706,
            description = "Daily bone strength and joint support supplement with Vitamin D3."
        ),
        MedicineEntity(
            name = "Volini Pain Relief Gel",
            composition = "Diclofenac + Menthol",
            strength = "1.16% w/w",
            dosageForm = "Cream",
            manufacturer = "Sun Pharma",
            categoryId = "bone_joint",
            packSize = "Tube of 75 g",
            mrp = 265,
            sellingPrice = 219,
            requiresRx = false,
            batchNumber = "SP75V1",
            expiryDate = "03/2028",
            stockQty = 95,
            substituteGroupId = null,
            accentHex = 0xFFE83E52,
            description = "Quick-absorbing topical relief for back pain, sprains, and joint stiffness."
        ),
        MedicineEntity(
            name = "Benadryl Cough Syrup",
            composition = "Diphenhydramine + Ammonium Cl",
            strength = "14 mg / 5 ml",
            dosageForm = "Syrup",
            manufacturer = "JNTL Consumer",
            categoryId = "cough_cold",
            packSize = "Bottle of 150 ml",
            mrp = 152,
            sellingPrice = 129,
            requiresRx = false,
            batchNumber = "JN15B9",
            expiryDate = "07/2028",
            stockQty = 88,
            substituteGroupId = null,
            accentHex = 0xFF0284C7,
            description = "Soothing formula for dry cough, throat irritation, and nighttime relief."
        ),
        MedicineEntity(
            name = "Cetaphil Gentle Skin Cleanser",
            composition = "Niacinamide + Panthenol",
            strength = "Dermatologist Tested",
            dosageForm = "Cream",
            manufacturer = "Galderma India",
            categoryId = "skin_care",
            packSize = "Bottle of 250 ml",
            mrp = 599,
            sellingPrice = 498,
            requiresRx = false,
            batchNumber = "GL25C1",
            expiryDate = "01/2029",
            stockQty = 62,
            substituteGroupId = null,
            accentHex = 0xFF0EA5E9,
            description = "Non-irritating hydrating cleanser formulated for dry and sensitive skin."
        ),
        MedicineEntity(
            name = "Sebamed Baby Lotion",
            composition = "Chamomile + Allantoin",
            strength = "pH 5.5 Gentle",
            dosageForm = "Cream",
            manufacturer = "USV Consumer",
            categoryId = "baby_mom",
            packSize = "Bottle of 200 ml",
            mrp = 640,
            sellingPrice = 539,
            requiresRx = false,
            batchNumber = "SB20L5",
            expiryDate = "04/2029",
            stockQty = 54,
            substituteGroupId = null,
            accentHex = 0xFFEC4899,
            description = "Gentle moisturizing lotion supporting delicate baby skin barrier."
        ),
        MedicineEntity(
            name = "Biotin + Keratin Hair Serum",
            composition = "Redensyl + Biotin + Procapil",
            strength = "3% Active Complex",
            dosageForm = "Drops",
            manufacturer = "Dr. Reddy's Derma",
            categoryId = "hair_care",
            packSize = "Dropper Bottle 50 ml",
            mrp = 899,
            sellingPrice = 679,
            requiresRx = false,
            batchNumber = "DR50H2",
            expiryDate = "08/2028",
            stockQty = 46,
            substituteGroupId = null,
            accentHex = 0xFF6D28D9,
            description = "Lightweight scalp serum formulated to support fuller, healthier hair."
        ),
        MedicineEntity(
            name = "Omega-3 Triple Strength",
            composition = "EPA 540mg + DHA 360mg",
            strength = "1000 mg Softgels",
            dosageForm = "Capsules",
            manufacturer = "HealthKart Care",
            categoryId = "personal_care",
            packSize = "Bottle of 60 softgels",
            mrp = 749,
            sellingPrice = 529,
            requiresRx = false,
            batchNumber = "HK60O3",
            expiryDate = "02/2029",
            stockQty = 110,
            substituteGroupId = null,
            accentHex = 0xFFD97706,
            description = "Purified fish oil capsules supporting heart, brain, and eye wellness."
        ),
        MedicineEntity(
            name = "Nivea Soft Moisturizing Cream",
            composition = "Vitamin E + Jojoba Oil",
            strength = "Light Hydration",
            dosageForm = "Cream",
            manufacturer = "Beiersdorf India",
            categoryId = "body_care",
            packSize = "Jar of 200 ml",
            mrp = 360,
            sellingPrice = 279,
            requiresRx = false,
            batchNumber = "BD20N1",
            expiryDate = "09/2029",
            stockQty = 135,
            substituteGroupId = null,
            accentHex = 0xFF0284C7,
            description = "Refreshing everyday moisturizer for face, body, and hands."
        ),
        MedicineEntity(
            name = "Durex Air Ultra Thin Pack",
            composition = "Ultra-Fine Natural Latex",
            strength = "Dermatologically Tested",
            dosageForm = "Device",
            manufacturer = "Reckitt India",
            categoryId = "sexual_wellness",
            packSize = "Pack of 10",
            mrp = 260,
            sellingPrice = 215,
            requiresRx = false,
            batchNumber = "RK10D8",
            expiryDate = "12/2029",
            stockQty = 75,
            substituteGroupId = null,
            accentHex = 0xFFE83E52,
            description = "Discreetly packed comfort wellness essentials."
        ),
        MedicineEntity(
            name = "Electral ORS Hydration Powder",
            composition = "WHO Oral Rehydration Salts",
            strength = "21.8 g Sachet",
            dosageForm = "Powder",
            manufacturer = "FDC Limited",
            categoryId = "misc",
            packSize = "Pack of 5 sachets",
            mrp = 115,
            sellingPrice = 96,
            requiresRx = false,
            batchNumber = "FD05E3",
            expiryDate = "06/2028",
            stockQty = 240,
            substituteGroupId = null,
            accentHex = 0xFF059669,
            description = "Rapid electrolyte restoration formula for dehydration and fatigue."
        ),
    )

    val coupons: List<CouponEntity> = listOf(
        CouponEntity(
            code = "SAVE15",
            title = "Flat 15% Off",
            description = "Save up to ₹200 on orders above ₹299",
            discountPercent = 15,
            minOrder = 299,
            maxDiscount = 200
        ),
        CouponEntity(
            code = "FIRST20",
            title = "First Order 20% Off",
            description = "Welcome offer on orders above ₹199 (max ₹250)",
            discountPercent = 20,
            minOrder = 199,
            maxDiscount = 250
        ),
        CouponEntity(
            code = "EDGE25",
            title = "Edge Member 25% Off",
            description = "Exclusive healthcare discount up to ₹400",
            discountPercent = 25,
            minOrder = 499,
            maxDiscount = 400
        ),
    )

    val initialPrescriptions: List<PrescriptionEntity> = listOf(
        PrescriptionEntity(
            title = "Diabetes Follow-up Rx",
            patientName = "Rohan Mehta",
            fileUri = "demo://rx_sample_1",
            fileType = "Image",
            status = "Pending Review",
            pharmacistRemarks = "Queued for pharmacist check (demo sample).",
            uploadedAtMillis = System.currentTimeMillis() - 3600_000L * 3
        ),
        PrescriptionEntity(
            title = "Cardiac Routine Prescription",
            patientName = "Ananya Verma",
            fileUri = "demo://rx_sample_2",
            fileType = "PDF",
            status = "Verified",
            pharmacistRemarks = "Matched Atorvastatin 10mg & Pantoprazole 40mg. Ready to order.",
            uploadedAtMillis = System.currentTimeMillis() - 3600_000L * 28
        ),
    )

    val initialOrders: List<OrderEntity> = listOf(
        OrderEntity(
            orderNumber = "PRX-48219",
            itemsSummary = "Melmet SR 500 x2, AccuCheck Smart Glucometer x1",
            itemCount = 3,
            totalMrp = 1699,
            totalSelling = 1189,
            discountAmount = 510,
            deliveryFee = 0,
            finalAmount = 1189,
            paymentMethod = "UPI (Demo)",
            customerName = "Rohan Mehta",
            address = "42, 12th Main, Indiranagar, Bengaluru 560038",
            status = "Out for Delivery",
            deliveryPartner = "Vikram S.",
            createdAtMillis = System.currentTimeMillis() - 3600_000L * 5
        ),
        OrderEntity(
            orderNumber = "PRX-47902",
            itemsSummary = "Pacimol 650 x1, Shelcal 500 x1, Volini Gel x1",
            itemCount = 3,
            totalMrp = 443,
            totalSelling = 349,
            discountAmount = 94,
            deliveryFee = 0,
            finalAmount = 349,
            paymentMethod = "Cash on Delivery",
            customerName = "Rohan Mehta",
            address = "42, 12th Main, Indiranagar, Bengaluru 560038",
            status = "Delivered",
            deliveryPartner = "Arjun K.",
            createdAtMillis = System.currentTimeMillis() - 3600_000L * 96
        ),
    )

    val initialWalletTransactions: List<WalletTransactionEntity> = listOf(
        WalletTransactionEntity(
            title = "Welcome Bonus Credit",
            subtitle = "PremiumRx member reward",
            amount = 150,
            isCredit = true,
            timestampMillis = System.currentTimeMillis() - 3600_000L * 240
        ),
        WalletTransactionEntity(
            title = "Substitute Savings Cashback",
            subtitle = "Order PRX-48219 • 5% bonus",
            amount = 65,
            isCredit = true,
            timestampMillis = System.currentTimeMillis() - 3600_000L * 24
        ),
        WalletTransactionEntity(
            title = "Referral Reward",
            subtitle = "Friend joined using PRXROHAN",
            amount = 100,
            isCredit = true,
            timestampMillis = System.currentTimeMillis() - 3600_000L * 72
        ),
        WalletTransactionEntity(
            title = "Applied on Order PRX-47902",
            subtitle = "Wallet redemption",
            amount = 40,
            isCredit = false,
            timestampMillis = System.currentTimeMillis() - 3600_000L * 96
        ),
    )
}
