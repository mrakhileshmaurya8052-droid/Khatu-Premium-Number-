package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.data.PaymentSettingsEntity
import com.example.data.PlatformType
import com.example.data.VirtualNumberEntity
import com.example.ui.components.GlowSurface
import com.example.ui.components.PaymentQrCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedEmerald
import com.example.ui.theme.BorderHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianField
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.RejectedRose
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyCheckoutSheet(
    number: VirtualNumberEntity,
    settings: PaymentSettingsEntity,
    submittedOrder: OrderEntity?,
    onSubmitOrder: (telegramId: String, contactNumber: String, utr: String) -> Unit,
    onViewOrders: () -> Unit,
    onCopiedUpi: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = if (number.platformEnum == PlatformType.WHATSAPP) WhatsAppEmerald else TelegramCyan

    var telegramId by remember(number.id) { mutableStateOf("") }
    var contactNumber by remember(number.id) { mutableStateOf("") }
    var utrRef by remember(number.id) { mutableStateOf("") }
    var errorText by remember(number.id) { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
        ) {
            if (submittedOrder != null) {
                OrderSuccessView(
                    order = submittedOrder,
                    accent = accent,
                    onViewOrders = onViewOrders,
                    onClose = onDismiss,
                )
            } else {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Complete QR Payment",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Pay, enter Telegram ID & number to submit",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close checkout",
                            tint = TextSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Selected Number Summary
                GlowSurface(
                    glowColor = accent,
                    containerColor = ObsidianCardElevated,
                    borderAlpha = 0.7f,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(text = number.flagEmoji, fontSize = 20.sp)
                                Text(
                                    text = "${number.countryName} (${number.dialCode})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                )
                            }
                            TierBadge(tier = number.tierEnum)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = number.phoneNumber,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "₹${number.priceInr}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${number.platformEnum.label} Virtual Number • ${number.validityLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                // QR Payment Card (uses admin uploaded custom QR OR live ZXing UPI QR)
                PaymentQrCard(
                    settings = settings,
                    amountInr = number.priceInr,
                    orderNote = "${number.platformEnum.label} ${number.countryIso} ${number.phoneNumber}",
                    accentColor = accent,
                    onCopiedUpi = onCopiedUpi,
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Buyer Verification Form
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Submit Details After Payment",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = telegramId,
                    onValueChange = {
                        telegramId = it
                        errorText = null
                    },
                    label = { Text("Your Telegram ID / Username *") },
                    placeholder = { Text("@your_username", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AlternateEmail,
                            contentDescription = null,
                            tint = TelegramCyan,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = checkoutFieldColors(TelegramCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_telegram_input"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = {
                        contactNumber = it
                        errorText = null
                    },
                    label = { Text("Your Phone / WhatsApp Number *") },
                    placeholder = { Text("+91 98765 43210", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = WhatsAppEmerald,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = checkoutFieldColors(WhatsAppEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_phone_input"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = utrRef,
                    onValueChange = {
                        utrRef = it
                        errorText = null
                    },
                    label = { Text("UTR / Transaction ID (Optional)") },
                    placeholder = { Text("12-digit UPI Ref for fast approval", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = GoldLight,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = checkoutFieldColors(GoldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_utr_input"),
                )
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = RejectedRose,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val tg = telegramId.trim()
                        val ph = contactNumber.trim()
                        val digits = ph.filter { it.isDigit() }
                        when {
                            tg.length < 3 -> errorText = "Please enter a valid Telegram ID (e.g. @username)."
                            digits.length < 7 -> errorText = "Please enter your valid contact number."
                            else -> onSubmitOrder(tg, ph, utrRef.trim())
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianBg,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_order_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Submit Payment & Order",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderSuccessView(
    order: OrderEntity,
    accent: Color,
    onViewOrders: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ApprovedContainer)
                .border(2.dp, ApprovedEmerald, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Order Submitted",
                tint = ApprovedEmerald,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Order Submitted!",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your order is awaiting Admin Panel approval.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        GlowSurface(
            glowColor = GoldPrimary,
            containerColor = ObsidianCardElevated,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Order ID", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(
                        text = order.orderCode,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Virtual Number", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(
                        text = order.phoneNumber,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Telegram ID", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(
                        text = order.buyerTelegramId,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TelegramCyan,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Contact Number", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(
                        text = order.buyerContactNumber,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        color = TextPrimary,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Status", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Surface(
                        color = PendingContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, PendingAmber.copy(alpha = 0.7f)),
                    ) {
                        Text(
                            text = "PENDING APPROVAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = PendingAmber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onViewOrders,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = ObsidianBg,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("go_to_orders_button"),
        ) {
            Text(
                text = "Track in Orders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onClose,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderHighlight),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Back to Numbers", color = TextPrimary)
        }
    }
}

@Composable
private fun checkoutFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ObsidianField,
    unfocusedContainerColor = ObsidianField,
    focusedBorderColor = accent,
    unfocusedBorderColor = BorderSubtle,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextSecondary,
    cursorColor = accent,
)
