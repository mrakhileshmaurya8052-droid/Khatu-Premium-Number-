package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.KhatuViewModel
import com.example.ui.components.ObsidianAmbientBackground
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.BuyCheckoutSheet
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.KhatuPremiumTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WhatsAppEmerald

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KhatuPremiumTheme {
                KhatuPremiumApp()
            }
        }
    }
}

@Composable
fun KhatuPremiumApp(
    viewModel: KhatuViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val showToast: (String) -> Unit = { msg ->
        coroutineScope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back handler returns secondary tabs to Numbers store cleanly
    BackHandler(enabled = uiState.activeTab != AppTab.NUMBERS) {
        viewModel.selectTab(AppTab.NUMBERS)
    }

    val ambientAccent = when (uiState.activeTab) {
        AppTab.NUMBERS -> if (uiState.activePlatformPage == 0) WhatsAppEmerald else TelegramCyan
        AppTab.ORDERS -> TelegramCyan
        AppTab.ADMIN -> GoldPrimary
    }

    ObsidianAmbientBackground(accentColor = ambientAccent) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCard,
                        contentColor = TextPrimary,
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = ambientAccent.copy(alpha = 0.5f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        ),
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = ObsidianSurface.copy(alpha = 0.96f),
                    contentColor = TextPrimary,
                    tonalElevation = 0.dp,
                    modifier = Modifier.background(ObsidianSurface),
                ) {
                    NavigationBarItem(
                        selected = uiState.activeTab == AppTab.NUMBERS,
                        onClick = { viewModel.selectTab(AppTab.NUMBERS) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeTab == AppTab.NUMBERS) {
                                    Icons.Rounded.SimCard
                                } else {
                                    Icons.Outlined.SimCard
                                },
                                contentDescription = "Virtual Numbers",
                            )
                        },
                        label = {
                            Text(
                                text = "Numbers",
                                fontWeight = if (uiState.activeTab == AppTab.NUMBERS) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = navItemColors(
                            if (uiState.activePlatformPage == 0) WhatsAppEmerald else TelegramCyan
                        ),
                        modifier = Modifier.testTag("nav_numbers"),
                    )
                    NavigationBarItem(
                        selected = uiState.activeTab == AppTab.ORDERS,
                        onClick = { viewModel.selectTab(AppTab.ORDERS) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.orders.isNotEmpty()) {
                                        Badge(
                                            containerColor = if (uiState.pendingOrderCount > 0) {
                                                PendingAmber
                                            } else {
                                                WhatsAppEmerald
                                            },
                                            contentColor = ObsidianBg,
                                        ) {
                                            Text(
                                                text = "${uiState.orders.size}",
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (uiState.activeTab == AppTab.ORDERS) {
                                        Icons.Rounded.ReceiptLong
                                    } else {
                                        Icons.Outlined.ReceiptLong
                                    },
                                    contentDescription = "Orders",
                                )
                            }
                        },
                        label = {
                            Text(
                                text = "Orders",
                                fontWeight = if (uiState.activeTab == AppTab.ORDERS) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = navItemColors(TelegramCyan),
                        modifier = Modifier.testTag("nav_orders"),
                    )
                    NavigationBarItem(
                        selected = uiState.activeTab == AppTab.ADMIN,
                        onClick = { viewModel.selectTab(AppTab.ADMIN) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.pendingOrderCount > 0) {
                                        Badge(
                                            containerColor = GoldPrimary,
                                            contentColor = ObsidianBg,
                                        ) {
                                            Text(
                                                text = "${uiState.pendingOrderCount}",
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (uiState.activeTab == AppTab.ADMIN) {
                                        Icons.Rounded.AdminPanelSettings
                                    } else {
                                        Icons.Outlined.AdminPanelSettings
                                    },
                                    contentDescription = "Admin Panel",
                                )
                            }
                        },
                        label = {
                            Text(
                                text = "Admin",
                                fontWeight = if (uiState.activeTab == AppTab.ADMIN) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = navItemColors(GoldLight),
                        modifier = Modifier.testTag("nav_admin"),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (uiState.activeTab) {
                    AppTab.NUMBERS -> CatalogScreen(
                        uiState = uiState,
                        onSelectCountry = viewModel::selectCountry,
                        onPlatformPageChanged = viewModel::setPlatformPage,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onBuyClick = viewModel::openCheckout,
                        onMessage = showToast,
                    )
                    AppTab.ORDERS -> OrdersScreen(
                        orders = uiState.orders,
                        onBrowseNumbers = { viewModel.selectTab(AppTab.NUMBERS) },
                        onCopiedMessage = showToast,
                    )
                    AppTab.ADMIN -> AdminPanelScreen(
                        uiState = uiState,
                        onUnlock = viewModel::unlockAdmin,
                        onLock = viewModel::lockAdmin,
                        onApproveOrder = viewModel::approveOrder,
                        onRejectOrder = viewModel::rejectOrder,
                        onDeleteOrder = viewModel::deleteOrder,
                        onAddNumber = viewModel::addVirtualNumber,
                        onToggleNumber = viewModel::toggleNumberAvailability,
                        onDeleteNumber = viewModel::deleteNumber,
                        onSaveSettings = viewModel::savePaymentSettings,
                        onUploadQrUri = viewModel::uploadCustomQr,
                        onClearCustomQr = viewModel::clearCustomQr,
                        onCopiedUpi = { showToast("Copied UPI ID: ${uiState.paymentSettings.upiId}") },
                    )
                }
            }
        }

        uiState.checkoutNumber?.let { selectedNumber ->
            BuyCheckoutSheet(
                number = selectedNumber,
                settings = uiState.paymentSettings,
                submittedOrder = uiState.latestSubmittedOrder,
                onSubmitOrder = { tg, phone, utr ->
                    viewModel.submitOrder(selectedNumber, tg, phone, utr)
                },
                onViewOrders = {
                    viewModel.closeCheckout()
                    viewModel.selectTab(AppTab.ORDERS)
                },
                onCopiedUpi = { showToast("Copied UPI ID: ${uiState.paymentSettings.upiId}") },
                onDismiss = viewModel::closeCheckout,
            )
        }
    }
}

@Composable
private fun navItemColors(activeColor: Color) = NavigationBarItemDefaults.colors(
    selectedIconColor = activeColor,
    selectedTextColor = activeColor,
    indicatorColor = activeColor.copy(alpha = 0.16f),
    unselectedIconColor = TextMuted,
    unselectedTextColor = TextMuted,
)
