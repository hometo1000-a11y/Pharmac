package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PharmacyDao {
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun observeAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun getMedicineCount(): Int

    @Query("SELECT * FROM medicines WHERE categoryId = :categoryId ORDER BY sellingPrice ASC")
    fun observeMedicinesByCategory(categoryId: String): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    fun observeMedicineById(id: Int): Flow<MedicineEntity?>

    @Query("SELECT * FROM medicines WHERE substituteGroupId IS NOT NULL ORDER BY substituteGroupId ASC, isReferenceBrand DESC, sellingPrice ASC")
    fun observeSubstitutableMedicines(): Flow<List<MedicineEntity>>

    @Query(
        "SELECT * FROM medicines WHERE " +
            "name LIKE '%' || :q || '%' OR " +
            "composition LIKE '%' || :q || '%' OR " +
            "manufacturer LIKE '%' || :q || '%' " +
            "ORDER BY sellingPrice ASC"
    )
    fun searchMedicines(q: String): Flow<List<MedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(list: List<MedicineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity)

    @Update
    suspend fun updateMedicine(medicine: MedicineEntity)

    @Delete
    suspend fun deleteMedicine(medicine: MedicineEntity)

    // Cart
    @Query("SELECT * FROM cart_items")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE medicineId = :medicineId LIMIT 1")
    suspend fun getCartItem(medicineId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE medicineId = :medicineId")
    suspend fun removeCartItem(medicineId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Prescriptions
    @Query("SELECT * FROM prescriptions ORDER BY uploadedAtMillis DESC")
    fun observePrescriptions(): Flow<List<PrescriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescription(prescription: PrescriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescriptions(list: List<PrescriptionEntity>)

    @Query("UPDATE prescriptions SET status = :status, pharmacistRemarks = :remarks WHERE id = :id")
    suspend fun updatePrescriptionStatus(id: Int, status: String, remarks: String)

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(list: List<OrderEntity>)

    @Query("UPDATE orders SET status = :status, deliveryPartner = :partner WHERE id = :id")
    suspend fun updateOrderStatus(id: Int, status: String, partner: String)

    // Wallet
    @Query("SELECT * FROM wallet_transactions ORDER BY timestampMillis DESC")
    fun observeWalletTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalletTransaction(tx: WalletTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalletTransactions(list: List<WalletTransactionEntity>)

    // Coupons
    @Query("SELECT * FROM coupons WHERE isActive = 1")
    fun observeCoupons(): Flow<List<CouponEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupons(list: List<CouponEntity>)
}
