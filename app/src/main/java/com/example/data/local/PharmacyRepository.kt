package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PharmacyRepository(private val dao: PharmacyDao) {

    val medicines: Flow<List<MedicineEntity>> = dao.observeAllMedicines()
    val substitutables: Flow<List<MedicineEntity>> = dao.observeSubstitutableMedicines()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val prescriptions: Flow<List<PrescriptionEntity>> = dao.observePrescriptions()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val walletTransactions: Flow<List<WalletTransactionEntity>> = dao.observeWalletTransactions()
    val coupons: Flow<List<CouponEntity>> = dao.observeCoupons()

    val walletBalance: Flow<Int> = walletTransactions.map { list ->
        list.sumOf { if (it.isCredit) it.amount else -it.amount }.coerceAtLeast(0)
    }

    suspend fun ensureSeeded() {
        if (dao.getMedicineCount() == 0) {
            dao.insertMedicines(DemoSeedData.medicines)
            dao.insertCoupons(DemoSeedData.coupons)
            dao.insertPrescriptions(DemoSeedData.initialPrescriptions)
            dao.insertOrders(DemoSeedData.initialOrders)
            dao.insertWalletTransactions(DemoSeedData.initialWalletTransactions)
        }
    }

    suspend fun incrementCart(medicineId: Int) {
        val current = dao.getCartItem(medicineId)
        val nextQty = (current?.quantity ?: 0) + 1
        dao.upsertCartItem(CartItemEntity(medicineId = medicineId, quantity = nextQty))
    }

    suspend fun decrementCart(medicineId: Int) {
        val current = dao.getCartItem(medicineId) ?: return
        if (current.quantity <= 1) {
            dao.removeCartItem(medicineId)
        } else {
            dao.upsertCartItem(CartItemEntity(medicineId = medicineId, quantity = current.quantity - 1))
        }
    }

    suspend fun removeFromCart(medicineId: Int) {
        dao.removeCartItem(medicineId)
    }

    suspend fun swapCartItem(oldMedicineId: Int, newMedicineId: Int) {
        val existing = dao.getCartItem(oldMedicineId)
        val qty = existing?.quantity ?: 1
        dao.removeCartItem(oldMedicineId)
        val target = dao.getCartItem(newMedicineId)
        dao.upsertCartItem(CartItemEntity(newMedicineId, (target?.quantity ?: 0) + qty))
    }

    suspend fun clearCart() = dao.clearCart()

    suspend fun savePrescription(
        title: String,
        patientName: String,
        fileUri: String,
        fileType: String,
    ) {
        dao.insertPrescription(
            PrescriptionEntity(
                title = title.ifBlank { "Uploaded Prescription" },
                patientName = patientName.ifBlank { "Self" },
                fileUri = fileUri,
                fileType = fileType,
                status = "Pending Review",
                pharmacistRemarks = "Saved locally in demo mode. Open Pharmacist Desk to review."
            )
        )
    }

    suspend fun updatePrescriptionReview(id: Int, status: String, remarks: String) {
        dao.updatePrescriptionStatus(id, status, remarks)
    }

    suspend fun placeOrder(
        orderNumber: String,
        itemsSummary: String,
        itemCount: Int,
        totalMrp: Int,
        totalSelling: Int,
        discountAmount: Int,
        deliveryFee: Int,
        finalAmount: Int,
        paymentMethod: String,
        customerName: String,
        address: String,
        hasRxItem: Boolean,
        cashbackEarned: Int,
    ) {
        dao.insertOrder(
            OrderEntity(
                orderNumber = orderNumber,
                itemsSummary = itemsSummary,
                itemCount = itemCount,
                totalMrp = totalMrp,
                totalSelling = totalSelling,
                discountAmount = discountAmount,
                deliveryFee = deliveryFee,
                finalAmount = finalAmount,
                paymentMethod = paymentMethod,
                customerName = customerName,
                address = address,
                status = if (hasRxItem) "Rx Review" else "Placed",
                deliveryPartner = "Assigning soon"
            )
        )
        if (cashbackEarned > 0) {
            dao.insertWalletTransaction(
                WalletTransactionEntity(
                    title = "Cashback Earned • $orderNumber",
                    subtitle = "Demo pharmacy order reward",
                    amount = cashbackEarned,
                    isCredit = true
                )
            )
        }
        dao.clearCart()
    }

    suspend fun updateOrderStatus(id: Int, status: String, partner: String) {
        dao.updateOrderStatus(id, status, partner)
    }

    suspend fun saveMedicine(medicine: MedicineEntity) {
        if (medicine.id == 0) dao.insertMedicine(medicine) else dao.updateMedicine(medicine)
    }

    suspend fun deleteMedicine(medicine: MedicineEntity) {
        dao.deleteMedicine(medicine)
    }

    suspend fun addReferralBonus(amount: Int, subtitle: String) {
        dao.insertWalletTransaction(
            WalletTransactionEntity(
                title = "Referral Reward",
                subtitle = subtitle,
                amount = amount,
                isCredit = true
            )
        )
    }
}
