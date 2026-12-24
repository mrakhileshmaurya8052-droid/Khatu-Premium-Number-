package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlatformType(val label: String) {
    WHATSAPP("WhatsApp"),
    TELEGRAM("Telegram"),
}

enum class OrderStatus(val label: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
}

enum class NumberTier(val label: String) {
    STANDARD("Standard"),
    VIP("VIP Glow"),
    DIAMOND("Diamond"),
}

@Entity(tableName = "virtual_numbers")
data class VirtualNumberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val countryIso: String,
    val countryName: String,
    val dialCode: String,
    val flagEmoji: String,
    val phoneNumber: String,
    val platform: String, // WHATSAPP or TELEGRAM
    val priceInr: Int,
    val tier: String = NumberTier.STANDARD.name,
    val validityLabel: String = "30 Days • Instant OTP",
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val platformEnum: PlatformType
        get() = runCatching { PlatformType.valueOf(platform) }.getOrDefault(PlatformType.WHATSAPP)

    val tierEnum: NumberTier
        get() = runCatching { NumberTier.valueOf(tier) }.getOrDefault(NumberTier.STANDARD)
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val numberId: Long,
    val phoneNumber: String,
    val countryIso: String,
    val countryName: String,
    val dialCode: String,
    val flagEmoji: String,
    val platform: String,
    val priceInr: Int,
    val buyerTelegramId: String,
    val buyerContactNumber: String,
    val paymentUtr: String = "",
    val status: String = OrderStatus.PENDING.name,
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val platformEnum: PlatformType
        get() = runCatching { PlatformType.valueOf(platform) }.getOrDefault(PlatformType.WHATSAPP)

    val statusEnum: OrderStatus
        get() = runCatching { OrderStatus.valueOf(status) }.getOrDefault(OrderStatus.PENDING)
}

@Entity(tableName = "payment_settings")
data class PaymentSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val upiId: String = "khatupremium@upi",
    val merchantName: String = "Khatu Premium Number",
    val paymentNote: String = "Scan QR using PhonePe, GPay or Paytm. Enter your Telegram ID & number after paying.",
    val supportTelegram: String = "@khatupremium_support",
    val customQrPath: String = "",
    val adminPin: String = "1234",
    val websiteUrl: String = "https://ais-pre-etpz32nt4ssbydf54j4fm2-141797511176.asia-east1.run.app",
    val appDownloadUrl: String = "",
)
