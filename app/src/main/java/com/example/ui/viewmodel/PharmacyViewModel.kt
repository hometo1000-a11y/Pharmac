package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CouponEntity
import com.example.data.local.MedicineEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PharmacyDatabase
import com.example.data.local.PharmacyRepository
import com.example.data.local.PrescriptionEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.model.AppRole
import com.example.ui.model.BottomTab
import com.example.ui.model.CartLineItem
import com.example.ui.model.CartSummary
import com.example.ui.model.DeliveryLocation
import com.example.ui.model.NotificationItem
import com.example.ui.model.ScreenRoute
import com.example.ui.model.savedLocations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PharmacyViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PharmacyRepository(PharmacyDatabase.getInstance(application).pharmacyDao())

    private val _backStack = MutableStateFlow<List<ScreenRoute>>(listOf(ScreenRoute.Home))
    val currentRoute: StateFlow<ScreenRoute> = _backStack
        .combine(_backStack) { stack, _ -> stack.lastOrNull() ?: ScreenRoute.Home }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScreenRoute.Home)

    private val _role = MutableStateFlow(AppRole.CUSTOMER)
    val role: StateFlow<AppRole> = _role.asStateFlow()

    private val _activeTab = MutableStateFlow(BottomTab.HOME)
    val activeTab: StateFlow<BottomTab> = _activeTab.asStateFlow()

    private val _location = MutableStateFlow(savedLocations.first())
    val location: StateFlow<DeliveryLocation> = _location.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    private val _isEdgeMember = MutableStateFlow(false)
    val isEdgeMember: StateFlow<Boolean> = _isEdgeMember.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _notifications = MutableStateFlow(
        listOf(
            NotificationItem(1, "Save up to 58% on Substitutes", "Compare Melmet SR 500 & Pantop-40 with your current prescription.", "2h ago"),
            NotificationItem(2, "Order PRX-48219 Out for Delivery", "Vikram S. is arriving soon in Indiranagar.", "4h ago"),
            NotificationItem(3, "Wallet Cashback Credited", "₹65 cashback added from your recent medicine order.", "Yesterday"),
        )
    )
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    val medicines: StateFlow<List<MedicineEntity>> = repo.medicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prescriptions: StateFlow<List<PrescriptionEntity>> = repo.prescriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repo.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val walletTransactions: StateFlow<List<WalletTransactionEntity>> = repo.walletTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val walletBalance: StateFlow<Int> = repo.walletBalance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val coupons: StateFlow<List<CouponEntity>> = repo.coupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartQuantities: StateFlow<Map<Int, Int>> = repo.cartItems
        .combine(_searchQuery) { items, _ -> items.associate { it.medicineId to it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val cartSummary: StateFlow<CartSummary> = combine(
        repo.medicines,
        repo.cartItems,
        _appliedCoupon,
        _isEdgeMember
    ) { meds, items, coupon, edge ->
        val medMap = meds.associateBy { it.id }
        val lines = items.mapNotNull { item ->
            medMap[item.medicineId]?.let { CartLineItem(it, item.quantity) }
        }
        CartSummary(lines = lines, appliedCoupon = coupon, isEdgeMember = edge)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

    val canNavigateBack: StateFlow<Boolean> = _backStack
        .combine(_activeTab) { stack, _ -> stack.size > 1 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    fun navigateTo(route: ScreenRoute) {
        _backStack.update { stack ->
            if (stack.lastOrNull() == route) stack else stack + route
        }
    }

    fun selectTab(tab: BottomTab) {
        _role.value = AppRole.CUSTOMER
        _activeTab.value = tab
        val route = when (tab) {
            BottomTab.HOME -> ScreenRoute.Home
            BottomTab.WALLET -> ScreenRoute.Wallet
            BottomTab.ORDERS -> ScreenRoute.Orders
            BottomTab.REFER -> ScreenRoute.Refer
            BottomTab.EDGE -> ScreenRoute.Edge
        }
        _backStack.value = listOf(route)
    }

    fun switchRole(newRole: AppRole) {
        _role.value = newRole
        when (newRole) {
            AppRole.CUSTOMER -> {
                _activeTab.value = BottomTab.HOME
                _backStack.value = listOf(ScreenRoute.Home)
            }
            AppRole.ADMIN -> _backStack.value = listOf(ScreenRoute.AdminDashboard)
            AppRole.PHARMACIST -> _backStack.value = listOf(ScreenRoute.PharmacistDashboard)
            AppRole.DELIVERY -> _backStack.value = listOf(ScreenRoute.DeliveryDashboard)
        }
    }

    fun navigateBack() {
        _backStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else stack
        }
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun selectLocation(loc: DeliveryLocation) {
        _location.value = loc
        emitMessage("Delivering to ${loc.area} • ${loc.pinCode}")
    }

    fun addToCart(medicine: MedicineEntity) {
        viewModelScope.launch {
            repo.incrementCart(medicine.id)
            emitMessage("${medicine.name} added to cart")
        }
    }

    fun decrementCart(medicineId: Int) {
        viewModelScope.launch {
            repo.decrementCart(medicineId)
        }
    }

    fun removeFromCart(medicineId: Int) {
        viewModelScope.launch {
            repo.removeFromCart(medicineId)
        }
    }

    fun swapToSubstitute(oldMed: MedicineEntity, substitute: MedicineEntity) {
        viewModelScope.launch {
            repo.swapCartItem(oldMed.id, substitute.id)
            emitMessage("Switched to ${substitute.name} • Review with pharmacist")
        }
    }

    fun applyCoupon(code: String) {
        val clean = code.trim().uppercase()
        val match = coupons.value.firstOrNull { it.code.equals(clean, ignoreCase = true) }
        when {
            match == null -> emitMessage("Coupon '$clean' not found")
            cartSummary.value.totalSelling < match.minOrder -> emitMessage("Add ₹${match.minOrder - cartSummary.value.totalSelling} more to apply ${match.code}")
            else -> {
                _appliedCoupon.value = match
                emitMessage("${match.code} applied! Save ${match.discountPercent}%")
            }
        }
    }

    fun clearCoupon() {
        _appliedCoupon.value = null
    }

    fun toggleEdgeMembership() {
        val next = !_isEdgeMember.value
        _isEdgeMember.value = next
        emitMessage(
            if (next) "PremiumRx Edge (Demo) activated — Free delivery unlocked!"
            else "Edge membership preview turned off"
        )
    }

    fun uploadPrescription(title: String, patientName: String, uri: String, fileType: String) {
        viewModelScope.launch {
            repo.savePrescription(title, patientName, uri, fileType)
            emitMessage("Prescription saved locally for demo review")
        }
    }

    fun placeDemoOrder(customerName: String, address: String, paymentMethod: String) {
        val summary = cartSummary.value
        if (summary.lines.isEmpty()) return
        val orderNum = "PRX-${(50000..99999).random()}"
        val itemsText = summary.lines.joinToString(", ") { "${it.medicine.name} x${it.quantity}" }
        val cashback = if (_isEdgeMember.value) (summary.finalPayable * 0.05).toInt() else (summary.finalPayable * 0.02).toInt()
        viewModelScope.launch {
            repo.placeOrder(
                orderNumber = orderNum,
                itemsSummary = itemsText,
                itemCount = summary.itemCount,
                totalMrp = summary.totalMrp,
                totalSelling = summary.totalSelling,
                discountAmount = summary.medicineSavings + summary.couponDiscount,
                deliveryFee = summary.deliveryFee,
                finalAmount = summary.finalPayable,
                paymentMethod = paymentMethod,
                customerName = customerName.ifBlank { "Rohan Mehta" },
                address = address.ifBlank { "${_location.value.area} ${_location.value.pinCode}" },
                hasRxItem = summary.hasRxItems,
                cashbackEarned = cashback,
            )
            _appliedCoupon.value = null
            _backStack.value = listOf(
                ScreenRoute.Home,
                ScreenRoute.OrderSuccess(orderNum, summary.finalPayable, summary.totalSavings)
            )
        }
    }

    // Pharmacist & Admin & Delivery Actions
    fun reviewPrescription(id: Int, status: String, remarks: String) {
        viewModelScope.launch {
            repo.updatePrescriptionReview(id, status, remarks)
            emitMessage("Prescription marked as $status")
        }
    }

    fun updateOrderStatus(id: Int, status: String, partner: String) {
        viewModelScope.launch {
            repo.updateOrderStatus(id, status, partner)
            emitMessage("Order updated to $status")
        }
    }

    fun saveMedicineAdmin(medicine: MedicineEntity) {
        viewModelScope.launch {
            repo.saveMedicine(medicine)
            emitMessage(if (medicine.id == 0) "${medicine.name} added to catalog" else "${medicine.name} updated")
        }
    }

    fun deleteMedicineAdmin(medicine: MedicineEntity) {
        viewModelScope.launch {
            repo.deleteMedicine(medicine)
            emitMessage("${medicine.name} removed")
        }
    }

    fun claimDemoReferralBonus() {
        viewModelScope.launch {
            repo.addReferralBonus(100, "Demo invite bonus credited")
            emitMessage("₹100 referral bonus added to Wallet (Demo)")
        }
    }

    fun emitMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
    }
}
