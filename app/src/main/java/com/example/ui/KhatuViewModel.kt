package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CountryInfo
import com.example.data.KhatuRepository
import com.example.data.NumberTier
import com.example.data.OrderEntity
import com.example.data.PaymentSettingsEntity
import com.example.data.PlatformType
import com.example.data.VirtualNumberEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab { NUMBERS, ORDERS, ADMIN }

data class KhatuUiState(
    val numbers: List<VirtualNumberEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val paymentSettings: PaymentSettingsEntity = PaymentSettingsEntity(),
    val selectedCountry: CountryInfo? = null, // null = All Countries
    val activePlatformPage: Int = 0, // 0 = WhatsApp, 1 = Telegram
    val searchQuery: String = "",
    val activeTab: AppTab = AppTab.NUMBERS,
    val checkoutNumber: VirtualNumberEntity? = null,
    val latestSubmittedOrder: OrderEntity? = null,
    val isAdminUnlocked: Boolean = false,
    val snackbarMessage: String? = null,
    val isLoading: Boolean = true,
) {
    val activePlatform: PlatformType
        get() = if (activePlatformPage == 0) PlatformType.WHATSAPP else PlatformType.TELEGRAM

    val pendingOrderCount: Int
        get() = orders.count { it.status == "PENDING" }

    val availableCountByIso: Map<String, Int>
        get() = numbers.filter { it.isAvailable && it.platformEnum == activePlatform }
            .groupingBy { it.countryIso }
            .eachCount()

    val filteredWhatsAppNumbers: List<VirtualNumberEntity>
        get() = filterNumbers(PlatformType.WHATSAPP)

    val filteredTelegramNumbers: List<VirtualNumberEntity>
        get() = filterNumbers(PlatformType.TELEGRAM)

    private fun filterNumbers(platform: PlatformType): List<VirtualNumberEntity> {
        val q = searchQuery.trim().lowercase()
        return numbers.filter { item ->
            item.platformEnum == platform &&
                item.isAvailable &&
                (selectedCountry == null || item.countryIso.equals(selectedCountry.isoCode, ignoreCase = true)) &&
                (q.isEmpty() ||
                    item.phoneNumber.lowercase().contains(q) ||
                    item.countryName.lowercase().contains(q) ||
                    item.dialCode.lowercase().contains(q) ||
                    item.tierEnum.label.lowercase().contains(q))
        }
    }
}

private data class LocalSelectionState(
    val selectedCountry: CountryInfo? = null,
    val activePlatformPage: Int = 0,
    val searchQuery: String = "",
    val activeTab: AppTab = AppTab.NUMBERS,
    val checkoutNumber: VirtualNumberEntity? = null,
    val latestSubmittedOrder: OrderEntity? = null,
    val isAdminUnlocked: Boolean = false,
    val snackbarMessage: String? = null,
)

class KhatuViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KhatuRepository(
        context = application.applicationContext,
        dao = AppDatabase.getInstance(application).appDao(),
    )

    private val localState = MutableStateFlow(LocalSelectionState())

    val uiState: StateFlow<KhatuUiState> = combine(
        repository.allNumbers,
        repository.allOrders,
        repository.paymentSettings,
        localState,
    ) { numbers, orders, settings, local ->
        KhatuUiState(
            numbers = numbers,
            orders = orders,
            paymentSettings = settings,
            selectedCountry = local.selectedCountry,
            activePlatformPage = local.activePlatformPage,
            searchQuery = local.searchQuery,
            activeTab = local.activeTab,
            checkoutNumber = local.checkoutNumber,
            latestSubmittedOrder = local.latestSubmittedOrder,
            isAdminUnlocked = local.isAdminUnlocked,
            snackbarMessage = local.snackbarMessage,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KhatuUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        localState.update { it.copy(activeTab = tab) }
    }

    fun selectCountry(country: CountryInfo?) {
        localState.update { it.copy(selectedCountry = country) }
    }

    fun setPlatformPage(page: Int) {
        val clamped = page.coerceIn(0, 1)
        localState.update { it.copy(activePlatformPage = clamped) }
    }

    fun setSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun openCheckout(number: VirtualNumberEntity) {
        localState.update { it.copy(checkoutNumber = number, latestSubmittedOrder = null) }
    }

    fun closeCheckout() {
        localState.update { it.copy(checkoutNumber = null, latestSubmittedOrder = null) }
    }

    fun clearSnackbar() {
        localState.update { it.copy(snackbarMessage = null) }
    }

    fun submitOrder(
        number: VirtualNumberEntity,
        telegramId: String,
        contactNumber: String,
        paymentUtr: String,
    ) {
        viewModelScope.launch {
            runCatching {
                repository.submitOrder(
                    number = number,
                    buyerTelegramId = telegramId,
                    buyerContactNumber = contactNumber,
                    paymentUtr = paymentUtr,
                )
            }.onSuccess { order ->
                localState.update {
                    it.copy(
                        latestSubmittedOrder = order,
                        snackbarMessage = "Order ${order.orderCode} submitted for admin approval!",
                    )
                }
            }.onFailure { err ->
                localState.update {
                    it.copy(snackbarMessage = err.message ?: "Failed to submit order")
                }
            }
        }
    }

    fun unlockAdmin(pin: String): Boolean {
        val expected = uiState.value.paymentSettings.adminPin.ifBlank { "1234" }
        return if (pin.trim() == expected) {
            localState.update { it.copy(isAdminUnlocked = true) }
            true
        } else {
            false
        }
    }

    fun lockAdmin() {
        localState.update { it.copy(isAdminUnlocked = false) }
    }

    fun approveOrder(order: OrderEntity, note: String) {
        viewModelScope.launch {
            repository.approveOrder(order, note)
            localState.update { it.copy(snackbarMessage = "Approved ${order.orderCode} (${order.buyerTelegramId})") }
        }
    }

    fun rejectOrder(order: OrderEntity, note: String) {
        viewModelScope.launch {
            repository.rejectOrder(order, note)
            localState.update { it.copy(snackbarMessage = "Rejected ${order.orderCode}") }
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            localState.update { it.copy(snackbarMessage = "Order removed") }
        }
    }

    fun addVirtualNumber(
        country: CountryInfo,
        phoneNumber: String,
        platform: PlatformType,
        priceInr: Int,
        tier: NumberTier,
        validityLabel: String,
    ) {
        val formattedNumber = phoneNumber.trim().let {
            if (it.startsWith("+")) it else "${country.dialCode} $it"
        }
        viewModelScope.launch {
            repository.addNumber(
                VirtualNumberEntity(
                    countryIso = country.isoCode,
                    countryName = country.name,
                    dialCode = country.dialCode,
                    flagEmoji = country.flag,
                    phoneNumber = formattedNumber,
                    platform = platform.name,
                    priceInr = priceInr,
                    tier = tier.name,
                    validityLabel = validityLabel.trim().ifBlank { "30 Days • Instant OTP" },
                    isAvailable = true,
                )
            )
            localState.update {
                it.copy(snackbarMessage = "Added $formattedNumber (${platform.label})")
            }
        }
    }

    fun toggleNumberAvailability(number: VirtualNumberEntity) {
        viewModelScope.launch {
            repository.toggleNumberAvailability(number.id, !number.isAvailable)
            val status = if (!number.isAvailable) "marked available" else "marked sold out"
            localState.update { it.copy(snackbarMessage = "${number.phoneNumber} $status") }
        }
    }

    fun deleteNumber(number: VirtualNumberEntity) {
        viewModelScope.launch {
            repository.deleteNumber(number.id)
            localState.update { it.copy(snackbarMessage = "Deleted ${number.phoneNumber}") }
        }
    }

    fun savePaymentSettings(
        upiId: String,
        merchantName: String,
        paymentNote: String,
        supportTelegram: String,
        newAdminPin: String,
        websiteUrl: String = uiState.value.paymentSettings.websiteUrl,
        appDownloadUrl: String = uiState.value.paymentSettings.appDownloadUrl,
    ) {
        val current = uiState.value.paymentSettings
        val updated = current.copy(
            id = 1,
            upiId = upiId.trim().ifBlank { current.upiId },
            merchantName = merchantName.trim().ifBlank { "Khatu Premium Number" },
            paymentNote = paymentNote.trim().ifBlank { current.paymentNote },
            supportTelegram = supportTelegram.trim().ifBlank { "@khatupremium_support" },
            adminPin = newAdminPin.trim().takeIf { it.length >= 4 } ?: current.adminPin,
            websiteUrl = websiteUrl.trim(),
            appDownloadUrl = appDownloadUrl.trim(),
        )
        viewModelScope.launch {
            repository.saveSettings(updated)
            localState.update { it.copy(snackbarMessage = "Payment, Web & App Download settings saved!") }
        }
    }

    fun uploadCustomQr(uri: Uri) {
        viewModelScope.launch {
            repository.copyQrImageToInternalStorage(uri)
                .onSuccess { savedPath ->
                    val current = uiState.value.paymentSettings
                    repository.saveSettings(current.copy(id = 1, customQrPath = savedPath))
                    localState.update { it.copy(snackbarMessage = "Custom payment QR updated!") }
                }
                .onFailure {
                    localState.update { it.copy(snackbarMessage = "Could not load selected QR image") }
                }
        }
    }

    fun clearCustomQr() {
        viewModelScope.launch {
            repository.clearCustomQr()
            localState.update { it.copy(snackbarMessage = "Reverted to auto-generated UPI QR") }
        }
    }
}
