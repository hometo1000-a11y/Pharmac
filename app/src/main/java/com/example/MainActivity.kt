package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.PremiumBottomNavBar
import com.example.ui.model.AppRole
import com.example.ui.model.BottomTab
import com.example.ui.model.ScreenRoute
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.DeliveryDashboardScreen
import com.example.ui.screens.EdgeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderSuccessScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PharmacistDashboardScreen
import com.example.ui.screens.PrescriptionScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductListScreen
import com.example.ui.screens.ReferScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SubstituteScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.PremiumRxTheme
import com.example.ui.viewmodel.PharmacyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PremiumRxApp()
        }
    }
}

@Composable
fun PremiumRxApp(vm: PharmacyViewModel = viewModel()) {
    val role by vm.role.collectAsStateWithLifecycle()
    val route by vm.currentRoute.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val location by vm.location.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val medicines by vm.medicines.collectAsStateWithLifecycle()
    val prescriptions by vm.prescriptions.collectAsStateWithLifecycle()
    val orders by vm.orders.collectAsStateWithLifecycle()
    val walletTransactions by vm.walletTransactions.collectAsStateWithLifecycle()
    val walletBalance by vm.walletBalance.collectAsStateWithLifecycle()
    val coupons by vm.coupons.collectAsStateWithLifecycle()
    val cartQuantities by vm.cartQuantities.collectAsStateWithLifecycle()
    val cartSummary by vm.cartSummary.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val isEdgeMember by vm.isEdgeMember.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.consumeMessage()
    }

    val isDarkPortal = role != AppRole.CUSTOMER
    val showBottomBar = role == AppRole.CUSTOMER && route in listOf(
        ScreenRoute.Home, ScreenRoute.Wallet, ScreenRoute.Orders, ScreenRoute.Refer, ScreenRoute.Edge
    )

    PremiumRxTheme(darkTheme = isDarkPortal) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomBar) {
                    PremiumBottomNavBar(
                        activeTab = activeTab,
                        onTabSelected = vm::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(
                        if (!isDarkPortal) Modifier.windowInsetsPadding(WindowInsets.statusBars)
                        else Modifier
                    )
            ) {
                when (val r = route) {
                    ScreenRoute.Home -> HomeScreen(
                        location = location,
                        medicines = medicines,
                        cartQuantities = cartQuantities,
                        cartSummary = cartSummary,
                        notifications = notifications,
                        onSelectLocation = vm::selectLocation,
                        onOpenSearch = { q ->
                            if (q.isNotBlank()) vm.updateSearchQuery(q)
                            vm.navigateTo(ScreenRoute.Search)
                        },
                        onOpenPrescription = { vm.navigateTo(ScreenRoute.Prescription) },
                        onOpenSubstitute = { vm.navigateTo(ScreenRoute.Substitute) },
                        onOpenCategories = { vm.navigateTo(ScreenRoute.Categories) },
                        onOpenCategory = { id, title ->
                            vm.navigateTo(ScreenRoute.ProductList(id.ifBlank { null }, title))
                        },
                        onOpenProductDetail = { id -> vm.navigateTo(ScreenRoute.ProductDetail(id)) },
                        onOpenCart = { vm.navigateTo(ScreenRoute.Cart) },
                        onAddToCart = vm::addToCart,
                        onDecrementCart = vm::decrementCart,
                        onSwitchRole = vm::switchRole,
                        onVoiceResultError = vm::emitMessage
                    )

                    ScreenRoute.Categories -> CategoriesScreen(
                        medicines = medicines,
                        onBack = vm::navigateBack,
                        onSelectCategory = { id, title -> vm.navigateTo(ScreenRoute.ProductList(id, title)) }
                    )

                    ScreenRoute.Search -> SearchScreen(
                        query = searchQuery,
                        medicines = medicines,
                        cartQuantities = cartQuantities,
                        onQueryChange = vm::updateSearchQuery,
                        onBack = vm::navigateBack,
                        onOpenProductDetail = { id -> vm.navigateTo(ScreenRoute.ProductDetail(id)) },
                        onAddToCart = vm::addToCart,
                        onDecrementCart = vm::decrementCart
                    )

                    ScreenRoute.Substitute -> SubstituteScreen(
                        medicines = medicines,
                        cartQuantities = cartQuantities,
                        onBack = vm::navigateBack,
                        onOpenProductDetail = { id -> vm.navigateTo(ScreenRoute.ProductDetail(id)) },
                        onAddToCart = vm::addToCart,
                        onDecrementCart = vm::decrementCart
                    )

                    ScreenRoute.Prescription -> PrescriptionScreen(
                        prescriptions = prescriptions,
                        onBack = vm::navigateBack,
                        onUploadPrescription = vm::uploadPrescription,
                        onOpenPharmacistDesk = { vm.switchRole(AppRole.PHARMACIST) }
                    )

                    is ScreenRoute.ProductList -> ProductListScreen(
                        title = r.title,
                        categoryId = r.categoryId,
                        medicines = medicines,
                        cartQuantities = cartQuantities,
                        cartCount = cartSummary.itemCount,
                        onBack = vm::navigateBack,
                        onOpenCart = { vm.navigateTo(ScreenRoute.Cart) },
                        onOpenProductDetail = { id -> vm.navigateTo(ScreenRoute.ProductDetail(id)) },
                        onAddToCart = vm::addToCart,
                        onDecrementCart = vm::decrementCart
                    )

                    is ScreenRoute.ProductDetail -> ProductDetailScreen(
                        medicine = medicines.firstOrNull { it.id == r.medicineId },
                        allMedicines = medicines,
                        cartQuantity = cartQuantities[r.medicineId] ?: 0,
                        onBack = vm::navigateBack,
                        onAddToCart = vm::addToCart,
                        onDecrementCart = vm::decrementCart,
                        onOpenCart = { vm.navigateTo(ScreenRoute.Cart) },
                        onOpenProductDetail = { id -> vm.navigateTo(ScreenRoute.ProductDetail(id)) }
                    )

                    ScreenRoute.Cart -> CartScreen(
                        cartSummary = cartSummary,
                        coupons = coupons,
                        onBack = vm::navigateBack,
                        onAdd = vm::addToCart,
                        onDecrement = vm::decrementCart,
                        onRemove = vm::removeFromCart,
                        onApplyCoupon = vm::applyCoupon,
                        onClearCoupon = vm::clearCoupon,
                        onProceedCheckout = { vm.navigateTo(ScreenRoute.Checkout) },
                        onBrowseMedicines = { vm.selectTab(BottomTab.HOME) }
                    )

                    ScreenRoute.Checkout -> CheckoutScreen(
                        cartSummary = cartSummary,
                        location = location,
                        onBack = vm::navigateBack,
                        onOpenPrescription = { vm.navigateTo(ScreenRoute.Prescription) },
                        onPlaceOrder = vm::placeDemoOrder
                    )

                    is ScreenRoute.OrderSuccess -> OrderSuccessScreen(
                        orderNumber = r.orderNumber,
                        amount = r.amount,
                        savings = r.savings,
                        onViewOrders = { vm.selectTab(BottomTab.ORDERS) },
                        onGoHome = { vm.selectTab(BottomTab.HOME) }
                    )

                    ScreenRoute.Wallet -> WalletScreen(
                        balance = walletBalance,
                        transactions = walletTransactions
                    )

                    ScreenRoute.Orders -> OrdersScreen(
                        orders = orders,
                        onReorder = { vm.selectTab(BottomTab.HOME) }
                    )

                    ScreenRoute.Refer -> ReferScreen(
                        onCopyMessage = vm::emitMessage,
                        onClaimDemoBonus = vm::claimDemoReferralBonus
                    )

                    ScreenRoute.Edge -> EdgeScreen(
                        isEdgeMember = isEdgeMember,
                        onToggleMembership = vm::toggleEdgeMembership,
                        onApplyEdgeCoupon = {
                            vm.applyCoupon("EDGE25")
                            vm.navigateTo(ScreenRoute.Cart)
                        }
                    )

                    ScreenRoute.AdminDashboard -> AdminDashboardScreen(
                        medicines = medicines,
                        orders = orders,
                        prescriptions = prescriptions,
                        coupons = coupons,
                        onSwitchRole = vm::switchRole,
                        onSaveMedicine = vm::saveMedicineAdmin,
                        onDeleteMedicine = vm::deleteMedicineAdmin,
                        onUpdateOrderStatus = vm::updateOrderStatus,
                        onReviewPrescription = vm::reviewPrescription
                    )

                    ScreenRoute.PharmacistDashboard -> PharmacistDashboardScreen(
                        prescriptions = prescriptions,
                        onReview = vm::reviewPrescription,
                        onExitToCustomer = { vm.switchRole(AppRole.CUSTOMER) }
                    )

                    ScreenRoute.DeliveryDashboard -> DeliveryDashboardScreen(
                        orders = orders,
                        onUpdateStatus = vm::updateOrderStatus,
                        onExitToCustomer = { vm.switchRole(AppRole.CUSTOMER) }
                    )
                }
            }
        }
    }
}
