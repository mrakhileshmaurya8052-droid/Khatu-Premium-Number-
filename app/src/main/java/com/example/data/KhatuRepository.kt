package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

class KhatuRepository(
    private val context: Context,
    private val dao: AppDao,
) {
    val allNumbers: Flow<List<VirtualNumberEntity>> = dao.observeAllNumbers()
    val allOrders: Flow<List<OrderEntity>> = dao.observeAllOrders()
    val paymentSettings: Flow<PaymentSettingsEntity> = dao.observePaymentSettings().map {
        it ?: PaymentSettingsEntity()
    }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.getPaymentSettingsOnce() == null) {
                dao.savePaymentSettings(PaymentSettingsEntity())
            }
            if (dao.getNumberCount() == 0) {
                dao.insertNumbers(buildInitialCatalog())
            }
        }
    }

    suspend fun addNumber(number: VirtualNumberEntity) = dao.insertNumber(number)

    suspend fun toggleNumberAvailability(id: Long, available: Boolean) =
        dao.setNumberAvailability(id, available)

    suspend fun deleteNumber(id: Long) = dao.deleteNumberById(id)

    suspend fun submitOrder(
        number: VirtualNumberEntity,
        buyerTelegramId: String,
        buyerContactNumber: String,
        paymentUtr: String,
    ): OrderEntity {
        val codeSuffix = Random.nextInt(100000, 999999)
        val cleanTg = buyerTelegramId.trim().let { if (it.startsWith("@")) it else "@$it" }
        val order = OrderEntity(
            orderCode = "KPN-$codeSuffix",
            numberId = number.id,
            phoneNumber = number.phoneNumber,
            countryIso = number.countryIso,
            countryName = number.countryName,
            dialCode = number.dialCode,
            flagEmoji = number.flagEmoji,
            platform = number.platform,
            priceInr = number.priceInr,
            buyerTelegramId = cleanTg,
            buyerContactNumber = buyerContactNumber.trim(),
            paymentUtr = paymentUtr.trim(),
            status = OrderStatus.PENDING.name,
        )
        val id = dao.insertOrder(order)
        return order.copy(id = id)
    }

    suspend fun approveOrder(order: OrderEntity, note: String) {
        val finalNote = note.trim().ifBlank {
            "Verified & activated! OTP will be delivered to ${order.buyerTelegramId}."
        }
        dao.updateOrderStatus(order.id, OrderStatus.APPROVED.name, finalNote)
        dao.setNumberAvailability(order.numberId, false)
    }

    suspend fun rejectOrder(order: OrderEntity, note: String) {
        val finalNote = note.trim().ifBlank {
            "Payment verification failed. Please check UTR or contact support."
        }
        dao.updateOrderStatus(order.id, OrderStatus.REJECTED.name, finalNote)
    }

    suspend fun deleteOrder(orderId: Long) = dao.deleteOrderById(orderId)

    suspend fun saveSettings(settings: PaymentSettingsEntity) {
        dao.savePaymentSettings(settings.copy(id = 1))
    }

    suspend fun copyQrImageToInternalStorage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = File(context.filesDir, "qr_assets").apply { mkdirs() }
            // Use timestamped filename so Coil immediately reloads updated image
            targetDir.listFiles()?.forEach { it.delete() }
            val destFile = File(targetDir, "admin_qr_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected image")
            destFile.absolutePath
        }
    }

    suspend fun clearCustomQr() {
        val current = dao.getPaymentSettingsOnce() ?: PaymentSettingsEntity()
        withContext(Dispatchers.IO) {
            if (current.customQrPath.isNotBlank()) {
                runCatching { File(current.customQrPath).delete() }
            }
        }
        dao.savePaymentSettings(current.copy(id = 1, customQrPath = ""))
    }

    private fun buildInitialCatalog(): List<VirtualNumberEntity> = listOf(
        // India WhatsApp & Telegram
        VirtualNumberEntity(
            countryIso = "IN", countryName = "India", dialCode = "+91", flagEmoji = "\uD83C\uDDEE\uD83C\uDDF3",
            phoneNumber = "+91 98290 77880", platform = PlatformType.WHATSAPP.name, priceInr = 299,
            tier = NumberTier.DIAMOND.name, validityLabel = "Lifetime Fresh • Instant OTP",
        ),
        VirtualNumberEntity(
            countryIso = "IN", countryName = "India", dialCode = "+91", flagEmoji = "\uD83C\uDDEE\uD83C\uDDF3",
            phoneNumber = "+91 97845 55412", platform = PlatformType.WHATSAPP.name, priceInr = 199,
            tier = NumberTier.VIP.name, validityLabel = "90 Days • Clean History",
        ),
        VirtualNumberEntity(
            countryIso = "IN", countryName = "India", dialCode = "+91", flagEmoji = "\uD83C\uDDEE\uD83C\uDDF3",
            phoneNumber = "+91 80054 22190", platform = PlatformType.WHATSAPP.name, priceInr = 129,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Instant OTP",
        ),
        VirtualNumberEntity(
            countryIso = "IN", countryName = "India", dialCode = "+91", flagEmoji = "\uD83C\uDDEE\uD83C\uDDF3",
            phoneNumber = "+91 99100 44009", platform = PlatformType.TELEGRAM.name, priceInr = 249,
            tier = NumberTier.DIAMOND.name, validityLabel = "Lifetime Fresh • Login Fast",
        ),
        VirtualNumberEntity(
            countryIso = "IN", countryName = "India", dialCode = "+91", flagEmoji = "\uD83C\uDDEE\uD83C\uDDF3",
            phoneNumber = "+91 96362 11904", platform = PlatformType.TELEGRAM.name, priceInr = 149,
            tier = NumberTier.VIP.name, validityLabel = "60 Days • Private Line",
        ),
        // USA WhatsApp & Telegram
        VirtualNumberEntity(
            countryIso = "US", countryName = "United States", dialCode = "+1", flagEmoji = "\uD83C\uDDFA\uD83C\uDDF8",
            phoneNumber = "+1 (415) 790-8800", platform = PlatformType.WHATSAPP.name, priceInr = 349,
            tier = NumberTier.DIAMOND.name, validityLabel = "US Non-VoIP • Verified",
        ),
        VirtualNumberEntity(
            countryIso = "US", countryName = "United States", dialCode = "+1", flagEmoji = "\uD83C\uDDFA\uD83C\uDDF8",
            phoneNumber = "+1 (305) 614-2984", platform = PlatformType.WHATSAPP.name, priceInr = 249,
            tier = NumberTier.VIP.name, validityLabel = "90 Days • Fresh SIM",
        ),
        VirtualNumberEntity(
            countryIso = "US", countryName = "United States", dialCode = "+1", flagEmoji = "\uD83C\uDDFA\uD83C\uDDF8",
            phoneNumber = "+1 (212) 488-9021", platform = PlatformType.WHATSAPP.name, priceInr = 179,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Instant OTP",
        ),
        VirtualNumberEntity(
            countryIso = "US", countryName = "United States", dialCode = "+1", flagEmoji = "\uD83C\uDDFA\uD83C\uDDF8",
            phoneNumber = "+1 (646) 901-7707", platform = PlatformType.TELEGRAM.name, priceInr = 279,
            tier = NumberTier.DIAMOND.name, validityLabel = "US Non-VoIP • No Ban",
        ),
        VirtualNumberEntity(
            countryIso = "US", countryName = "United States", dialCode = "+1", flagEmoji = "\uD83C\uDDFA\uD83C\uDDF8",
            phoneNumber = "+1 (310) 442-1865", platform = PlatformType.TELEGRAM.name, priceInr = 169,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Fast Login",
        ),
        // UK
        VirtualNumberEntity(
            countryIso = "GB", countryName = "United Kingdom", dialCode = "+44", flagEmoji = "\uD83C\uDDEC\uD83C\uDDE7",
            phoneNumber = "+44 7458 190 442", platform = PlatformType.WHATSAPP.name, priceInr = 329,
            tier = NumberTier.VIP.name, validityLabel = "UK Real SIM • Fresh",
        ),
        VirtualNumberEntity(
            countryIso = "GB", countryName = "United Kingdom", dialCode = "+44", flagEmoji = "\uD83C\uDDEC\uD83C\uDDE7",
            phoneNumber = "+44 7700 900 318", platform = PlatformType.WHATSAPP.name, priceInr = 199,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Instant OTP",
        ),
        VirtualNumberEntity(
            countryIso = "GB", countryName = "United Kingdom", dialCode = "+44", flagEmoji = "\uD83C\uDDEC\uD83C\uDDE7",
            phoneNumber = "+44 7911 882 007", platform = PlatformType.TELEGRAM.name, priceInr = 289,
            tier = NumberTier.DIAMOND.name, validityLabel = "UK Private • High Trust",
        ),
        // UAE
        VirtualNumberEntity(
            countryIso = "AE", countryName = "United Arab Emirates", dialCode = "+971", flagEmoji = "\uD83C\uDDE6\uD83C\uDDEA",
            phoneNumber = "+971 50 881 4402", platform = PlatformType.WHATSAPP.name, priceInr = 499,
            tier = NumberTier.DIAMOND.name, validityLabel = "Dubai VIP • Fresh Line",
        ),
        VirtualNumberEntity(
            countryIso = "AE", countryName = "United Arab Emirates", dialCode = "+971", flagEmoji = "\uD83C\uDDE6\uD83C\uDDEA",
            phoneNumber = "+971 56 302 9187", platform = PlatformType.TELEGRAM.name, priceInr = 399,
            tier = NumberTier.VIP.name, validityLabel = "UAE Verified • Instant",
        ),
        // Canada
        VirtualNumberEntity(
            countryIso = "CA", countryName = "Canada", dialCode = "+1", flagEmoji = "\uD83C\uDDE8\uD83C\uDDE6",
            phoneNumber = "+1 (416) 809-3341", platform = PlatformType.WHATSAPP.name, priceInr = 229,
            tier = NumberTier.VIP.name, validityLabel = "Toronto Line • Fresh",
        ),
        VirtualNumberEntity(
            countryIso = "CA", countryName = "Canada", dialCode = "+1", flagEmoji = "\uD83C\uDDE8\uD83C\uDDE6",
            phoneNumber = "+1 (604) 551-9920", platform = PlatformType.TELEGRAM.name, priceInr = 189,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Fast OTP",
        ),
        // Germany
        VirtualNumberEntity(
            countryIso = "DE", countryName = "Germany", dialCode = "+49", flagEmoji = "\uD83C\uDDE9\uD83C\uDDEA",
            phoneNumber = "+49 1521 894 2210", platform = PlatformType.WHATSAPP.name, priceInr = 269,
            tier = NumberTier.VIP.name, validityLabel = "EU Verified • Clean",
        ),
        VirtualNumberEntity(
            countryIso = "DE", countryName = "Germany", dialCode = "+49", flagEmoji = "\uD83C\uDDE9\uD83C\uDDEA",
            phoneNumber = "+49 176 4401 7788", platform = PlatformType.TELEGRAM.name, priceInr = 219,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Instant OTP",
        ),
        // Russia
        VirtualNumberEntity(
            countryIso = "RU", countryName = "Russia", dialCode = "+7", flagEmoji = "\uD83C\uDDF7\uD83C\uDDFA",
            phoneNumber = "+7 916 482 1190", platform = PlatformType.WHATSAPP.name, priceInr = 159,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Instant OTP",
        ),
        VirtualNumberEntity(
            countryIso = "RU", countryName = "Russia", dialCode = "+7", flagEmoji = "\uD83C\uDDF7\uD83C\uDDFA",
            phoneNumber = "+7 926 704 8855", platform = PlatformType.TELEGRAM.name, priceInr = 199,
            tier = NumberTier.VIP.name, validityLabel = "90 Days • Clean History",
        ),
        // Indonesia
        VirtualNumberEntity(
            countryIso = "ID", countryName = "Indonesia", dialCode = "+62", flagEmoji = "\uD83C\uDDEE\uD83C\uDDE9",
            phoneNumber = "+62 812 9044 7711", platform = PlatformType.WHATSAPP.name, priceInr = 99,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Fast OTP",
        ),
        VirtualNumberEntity(
            countryIso = "ID", countryName = "Indonesia", dialCode = "+62", flagEmoji = "\uD83C\uDDEE\uD83C\uDDE9",
            phoneNumber = "+62 857 3118 4400", platform = PlatformType.TELEGRAM.name, priceInr = 119,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Private",
        ),
        // Singapore
        VirtualNumberEntity(
            countryIso = "SG", countryName = "Singapore", dialCode = "+65", flagEmoji = "\uD83C\uDDF8\uD83C\uDDEC",
            phoneNumber = "+65 8821 4409", platform = PlatformType.WHATSAPP.name, priceInr = 379,
            tier = NumberTier.DIAMOND.name, validityLabel = "Premium APAC • Fresh",
        ),
        VirtualNumberEntity(
            countryIso = "SG", countryName = "Singapore", dialCode = "+65", flagEmoji = "\uD83C\uDDF8\uD83C\uDDEC",
            phoneNumber = "+65 9140 7722", platform = PlatformType.TELEGRAM.name, priceInr = 299,
            tier = NumberTier.VIP.name, validityLabel = "60 Days • Instant OTP",
        ),
        // Australia
        VirtualNumberEntity(
            countryIso = "AU", countryName = "Australia", dialCode = "+61", flagEmoji = "\uD83C\uDDE6\uD83C\uDDFA",
            phoneNumber = "+61 488 201 994", platform = PlatformType.WHATSAPP.name, priceInr = 289,
            tier = NumberTier.VIP.name, validityLabel = "Sydney Fresh • Verified",
        ),
        VirtualNumberEntity(
            countryIso = "AU", countryName = "Australia", dialCode = "+61", flagEmoji = "\uD83C\uDDE6\uD83C\uDDFA",
            phoneNumber = "+61 412 908 331", platform = PlatformType.TELEGRAM.name, priceInr = 239,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Instant OTP",
        ),
        // France
        VirtualNumberEntity(
            countryIso = "FR", countryName = "France", dialCode = "+33", flagEmoji = "\uD83C\uDDEB\uD83C\uDDF7",
            phoneNumber = "+33 6 44 82 19 04", platform = PlatformType.WHATSAPP.name, priceInr = 249,
            tier = NumberTier.VIP.name, validityLabel = "Paris Line • Fresh",
        ),
        VirtualNumberEntity(
            countryIso = "FR", countryName = "France", dialCode = "+33", flagEmoji = "\uD83C\uDDEB\uD83C\uDDF7",
            phoneNumber = "+33 7 80 11 45 99", platform = PlatformType.TELEGRAM.name, priceInr = 209,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Fast OTP",
        ),
        // Brazil
        VirtualNumberEntity(
            countryIso = "BR", countryName = "Brazil", dialCode = "+55", flagEmoji = "\uD83C\uDDE7\uD83C\uDDF7",
            phoneNumber = "+55 11 98422-3310", platform = PlatformType.WHATSAPP.name, priceInr = 149,
            tier = NumberTier.STANDARD.name, validityLabel = "30 Days • Fresh SIM",
        ),
        VirtualNumberEntity(
            countryIso = "BR", countryName = "Brazil", dialCode = "+55", flagEmoji = "\uD83C\uDDE7\uD83C\uDDF7",
            phoneNumber = "+55 21 97100-4488", platform = PlatformType.TELEGRAM.name, priceInr = 169,
            tier = NumberTier.VIP.name, validityLabel = "60 Days • Instant OTP",
        ),
    )
}
