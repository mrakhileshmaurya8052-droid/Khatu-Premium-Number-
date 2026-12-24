package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CountryInfo
import com.example.data.NumberTier
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.PaymentSettingsEntity
import com.example.data.PlatformType
import com.example.data.VirtualNumberEntity
import com.example.data.WorldCountries
import com.example.ui.KhatuUiState
import com.example.ui.components.CountryPickerBottomSheet
import com.example.ui.components.GlowSurface
import com.example.ui.components.PaymentQrCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedEmerald
import com.example.ui.theme.BorderHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianField
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.RejectedContainer
import com.example.ui.theme.RejectedRose
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppEmerald

@Composable
fun AdminPanelScreen(
    uiState: KhatuUiState,
    onUnlock: (String) -> Boolean,
    onLock: () -> Unit,
    onApproveOrder: (OrderEntity, String) -> Unit,
    onRejectOrder: (OrderEntity, String) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    onAddNumber: (CountryInfo, String, PlatformType, Int, NumberTier, String) -> Unit,
    onToggleNumber: (VirtualNumberEntity) -> Unit,
    onDeleteNumber: (VirtualNumberEntity) -> Unit,
    onSaveSettings: (upiId: String, merchantName: String, note: String, supportTg: String, newPin: String, websiteUrl: String, appDownloadUrl: String) -> Unit,
    onUploadQrUri: (Uri) -> Unit,
    onClearCustomQr: () -> Unit,
    onCopiedUpi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!uiState.isAdminUnlocked) {
        AdminPinGate(
            onUnlock = onUnlock,
            modifier = modifier,
        )
        return
    }

    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Approvals, 1 = QR & UPI, 2 = Numbers
    var orderForDecision by remember { mutableStateOf<Pair<OrderEntity, Boolean>?>(null) } // pair(order, isApprove)

    val approvedRevenue = remember(uiState.orders) {
        uiState.orders.filter { it.statusEnum == OrderStatus.APPROVED }.sumOf { it.priceInr }
    }
    val liveStock = remember(uiState.numbers) {
        uiState.numbers.count { it.isAvailable }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Admin Control",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                }
                Text(
                    text = "Approve orders, set QR & manage stock",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            OutlinedButton(
                onClick = onLock,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("Lock", color = GoldLight, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        // Metrics Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AdminStatTile(
                label = "Pending",
                value = "${uiState.pendingOrderCount}",
                accent = PendingAmber,
                modifier = Modifier.weight(1f),
            )
            AdminStatTile(
                label = "Live Stock",
                value = "$liveStock",
                accent = WhatsAppEmerald,
                modifier = Modifier.weight(1f),
            )
            AdminStatTile(
                label = "Revenue",
                value = "₹$approvedRevenue",
                accent = GoldLight,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        // Admin Sub-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(ObsidianSurface)
                .border(1.dp, BorderSubtle, RoundedCornerShape(15.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AdminSubTabButton(
                title = "Approvals",
                icon = Icons.Rounded.CheckCircle,
                selected = selectedSubTab == 0,
                accent = GoldPrimary,
                badgeCount = uiState.pendingOrderCount,
                onClick = { selectedSubTab = 0 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_tab_approvals"),
            )
            AdminSubTabButton(
                title = "QR & UPI",
                icon = Icons.Rounded.QrCode2,
                selected = selectedSubTab == 1,
                accent = TelegramCyan,
                onClick = { selectedSubTab = 1 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_tab_qr"),
            )
            AdminSubTabButton(
                title = "Numbers",
                icon = Icons.Rounded.Numbers,
                selected = selectedSubTab == 2,
                accent = WhatsAppEmerald,
                onClick = { selectedSubTab = 2 },
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_tab_numbers"),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        when (selectedSubTab) {
            0 -> AdminApprovalsSection(
                orders = uiState.orders,
                onApproveClick = { orderForDecision = it to true },
                onRejectClick = { orderForDecision = it to false },
                onDeleteOrder = onDeleteOrder,
                modifier = Modifier.weight(1f),
            )
            1 -> AdminQrSettingsSection(
                settings = uiState.paymentSettings,
                onSaveSettings = onSaveSettings,
                onUploadQrUri = onUploadQrUri,
                onClearCustomQr = onClearCustomQr,
                onCopiedUpi = onCopiedUpi,
                modifier = Modifier.weight(1f),
            )
            2 -> AdminInventorySection(
                numbers = uiState.numbers,
                onAddNumber = onAddNumber,
                onToggleNumber = onToggleNumber,
                onDeleteNumber = onDeleteNumber,
                modifier = Modifier.weight(1f),
            )
        }
    }

    orderForDecision?.let { (order, isApprove) ->
        var noteText by remember(order.id, isApprove) {
            mutableStateOf(
                if (isApprove) {
                    "Verified! OTP & activation sent to ${order.buyerTelegramId}."
                } else {
                    "Payment not found. Please verify UTR and re-submit."
                }
            )
        }
        AlertDialog(
            onDismissRequest = { orderForDecision = null },
            containerColor = ObsidianCardElevated,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = if (isApprove) "Approve ${order.orderCode}?" else "Reject ${order.orderCode}?",
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${order.phoneNumber} • ${order.buyerTelegramId} • ₹${order.priceInr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note visible to buyer") },
                        shape = RoundedCornerShape(12.dp),
                        colors = adminFieldColors(if (isApprove) ApprovedEmerald else RejectedRose),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isApprove) {
                            onApproveOrder(order, noteText)
                        } else {
                            onRejectOrder(order, noteText)
                        }
                        orderForDecision = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isApprove) ApprovedEmerald else RejectedRose,
                        contentColor = ObsidianBg,
                    ),
                ) {
                    Text(
                        text = if (isApprove) "Approve Order" else "Reject Order",
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { orderForDecision = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun AdminPinGate(
    onUnlock: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var pin by remember { mutableStateOf("") }
    var wrongPin by remember { mutableStateOf(false) }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vault_emblem)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlowSurface(
            glowColor = GoldPrimary,
            borderAlpha = 0.7f,
            contentPadding = PaddingValues(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    model = R.drawable.img_vault_emblem,
                    contentDescription = "Admin Vault Lock",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(22.dp)),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Admin Panel Access",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter your Admin PIN to approve orders, upload payment QR, and add virtual numbers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 8) {
                            pin = it
                            wrongPin = false
                        }
                    },
                    label = { Text("Admin PIN") },
                    placeholder = { Text("Default PIN: 1234", color = TextMuted) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = wrongPin,
                    shape = RoundedCornerShape(14.dp),
                    colors = adminFieldColors(GoldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input"),
                )
                if (wrongPin) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Incorrect PIN. Try again (default is 1234).",
                        style = MaterialTheme.typography.bodySmall,
                        color = RejectedRose,
                    )
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Default PIN: 1234 (changeable in QR & UPI tab)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val ok = onUnlock(pin)
                        if (!ok) wrongPin = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = ObsidianBg,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("admin_unlock_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unlock Admin Panel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    GlowSurface(
        glowColor = accent,
        shape = RoundedCornerShape(14.dp),
        borderAlpha = 0.5f,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AdminSubTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Color.Transparent)
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.65f) else Color.Transparent,
                RoundedCornerShape(11.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accent else TextMuted,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (badgeCount > 0) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PendingAmber)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "$badgeCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = ObsidianBg,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun AdminApprovalsSection(
    orders: List<OrderEntity>,
    onApproveClick: (OrderEntity) -> Unit,
    onRejectClick: (OrderEntity) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (orders.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            GlowSurface(glowColor = GoldPrimary, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(38.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No payment requests yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "When buyers submit Telegram ID & phone after QR payment, approve or reject them right here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        return
    }

    val sorted = remember(orders) {
        orders.sortedWith(
            compareBy<OrderEntity> { if (it.statusEnum == OrderStatus.PENDING) 0 else 1 }
                .thenByDescending { it.createdAt }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        items(sorted, key = { it.id }) { order ->
            val statusColor = when (order.statusEnum) {
                OrderStatus.PENDING -> PendingAmber
                OrderStatus.APPROVED -> ApprovedEmerald
                OrderStatus.REJECTED -> RejectedRose
            }
            val statusBg = when (order.statusEnum) {
                OrderStatus.PENDING -> PendingContainer
                OrderStatus.APPROVED -> ApprovedContainer
                OrderStatus.REJECTED -> RejectedContainer
            }
            GlowSurface(
                glowColor = statusColor,
                borderAlpha = 0.55f,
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = order.orderCode,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                                fontSize = 13.sp,
                            )
                            Surface(
                                color = statusBg,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = order.statusEnum.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteOrder(order.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete order",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = "${order.flagEmoji} ${order.phoneNumber}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${order.platformEnum.label} • ₹${order.priceInr} • TG: ${order.buyerTelegramId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TelegramCyan,
                    )
                    Text(
                        text = "Phone: ${order.buyerContactNumber}" +
                            if (order.paymentUtr.isNotBlank()) " • UTR: ${order.paymentUtr}" else "",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = TextSecondary,
                    )
                    if (order.adminNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Note: ${order.adminNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                    if (order.statusEnum == OrderStatus.PENDING) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onRejectClick(order) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RejectedRose.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_reject_${order.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = RejectedRose,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reject", color = RejectedRose, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onApproveClick(order) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ApprovedEmerald,
                                    contentColor = ObsidianBg,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_approve_${order.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminQrSettingsSection(
    settings: PaymentSettingsEntity,
    onSaveSettings: (String, String, String, String, String, String, String) -> Unit,
    onUploadQrUri: (Uri) -> Unit,
    onClearCustomQr: () -> Unit,
    onCopiedUpi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var upiId by remember(settings.upiId) { mutableStateOf(settings.upiId) }
    var merchantName by remember(settings.merchantName) { mutableStateOf(settings.merchantName) }
    var note by remember(settings.paymentNote) { mutableStateOf(settings.paymentNote) }
    var supportTg by remember(settings.supportTelegram) { mutableStateOf(settings.supportTelegram) }
    var newPin by remember(settings.adminPin) { mutableStateOf(settings.adminPin) }
    var websiteUrl by remember(settings.websiteUrl) { mutableStateOf(settings.websiteUrl) }
    var appDownloadUrl by remember(settings.appDownloadUrl) { mutableStateOf(settings.appDownloadUrl) }

    val qrPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onUploadQrUri(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PaymentQrCard(
            settings = settings,
            amountInr = 0,
            orderNote = "Preview",
            accentColor = GoldLight,
            qrSize = 176.dp,
            onCopiedUpi = onCopiedUpi,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = {
                    qrPhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TelegramCyan,
                    contentColor = ObsidianBg,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("upload_qr_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Upload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload QR Image", fontWeight = FontWeight.Bold)
            }
            if (settings.customQrPath.isNotBlank()) {
                OutlinedButton(
                    onClick = onClearCustomQr,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHighlight),
                    modifier = Modifier.height(50.dp),
                ) {
                    Text("Auto QR", color = TextSecondary)
                }
            }
        }
        GlowSurface(glowColor = TelegramCyan, borderAlpha = 0.4f) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "UPI & Admin Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("UPI ID (for auto QR & copy)") },
                    leadingIcon = {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = GoldLight)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(GoldPrimary),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = merchantName,
                    onValueChange = { merchantName = it },
                    label = { Text("Display / Merchant Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(TelegramCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = supportTg,
                    onValueChange = { supportTg = it },
                    label = { Text("Support Telegram ID") },
                    leadingIcon = {
                        Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = TelegramCyan)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(TelegramCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Payment Instructions Note") },
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(WhatsAppEmerald),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = appDownloadUrl,
                    onValueChange = { appDownloadUrl = it },
                    label = { Text("Android APK Download URL") },
                    placeholder = { Text("https://.../khatu-premium.apk", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(WhatsAppEmerald),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = websiteUrl,
                    onValueChange = { websiteUrl = it },
                    label = { Text("Website Portal URL") },
                    placeholder = { Text("https://khatupremium.com", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(TelegramCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 8) newPin = it },
                    label = { Text("Admin PIN (min 4 digits)") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldPrimary)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = adminFieldColors(GoldPrimary),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onSaveSettings(upiId, merchantName, note, supportTg, newPin, websiteUrl, appDownloadUrl)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = ObsidianBg,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_admin_settings_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Settings", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminInventorySection(
    numbers: List<VirtualNumberEntity>,
    onAddNumber: (CountryInfo, String, PlatformType, Int, NumberTier, String) -> Unit,
    onToggleNumber: (VirtualNumberEntity) -> Unit,
    onDeleteNumber: (VirtualNumberEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCountry by remember { mutableStateOf(WorldCountries.POPULAR.first()) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var platform by remember { mutableStateOf(PlatformType.WHATSAPP) }
    var phoneDigits by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("249") }
    var tier by remember { mutableStateOf(NumberTier.VIP) }
    var validity by remember { mutableStateOf("30 Days • Instant OTP") }
    var formError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "add_number_form") {
            GlowSurface(glowColor = WhatsAppEmerald, borderAlpha = 0.5f) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Add New Virtual Number",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    // Country chooser
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianField)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            .clickable { showCountryPicker = true }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(selectedCountry.flag, fontSize = 20.sp)
                            Text(
                                text = "${selectedCountry.name} (${selectedCountry.dialCode})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                            )
                        }
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLight,
                        )
                    }
                    // Platform selector
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlatformType.entries.forEach { p ->
                            val isSelected = platform == p
                            val accent = if (p == PlatformType.WHATSAPP) WhatsAppEmerald else TelegramCyan
                            Surface(
                                onClick = { platform = p },
                                color = if (isSelected) accent.copy(alpha = 0.16f) else ObsidianField,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isSelected) accent else BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = p.label,
                                        color = if (isSelected) accent else TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = phoneDigits,
                        onValueChange = {
                            phoneDigits = it
                            formError = null
                        },
                        label = { Text("Phone Number (e.g. 98765 43210)") },
                        prefix = {
                            Text(
                                text = "${selectedCountry.dialCode} ",
                                fontFamily = JetBrainsMonoFamily,
                                color = GoldLight,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = adminFieldColors(WhatsAppEmerald),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(GoldPrimary),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = validity,
                            onValueChange = { validity = it },
                            label = { Text("Tag / Validity") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = adminFieldColors(TelegramCyan),
                            modifier = Modifier.weight(1.4f),
                        )
                    }
                    // Tier chips
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NumberTier.entries.forEach { t ->
                            val isSelected = tier == t
                            Surface(
                                onClick = { tier = t },
                                color = if (isSelected) GoldContainer else ObsidianField,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) GoldPrimary else BorderSubtle,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = t.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) GoldLight else TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                    if (formError != null) {
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = RejectedRose,
                        )
                    }
                    Button(
                        onClick = {
                            val parsedPrice = priceText.toIntOrNull() ?: 0
                            when {
                                phoneDigits.filter { it.isDigit() }.length < 6 ->
                                    formError = "Enter a valid phone number."
                                parsedPrice <= 0 ->
                                    formError = "Enter a valid price greater than ₹0."
                                else -> {
                                    onAddNumber(selectedCountry, phoneDigits, platform, parsedPrice, tier, validity)
                                    phoneDigits = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppEmerald,
                            contentColor = ObsidianBg,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_add_number_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Number to Store", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item(key = "inventory_header") {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Current Inventory (${numbers.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
        }
        items(numbers, key = { it.id }) { item ->
            val accent = if (item.platformEnum == PlatformType.WHATSAPP) WhatsAppEmerald else TelegramCyan
            GlowSurface(
                glowColor = if (item.isAvailable) accent else TextMuted,
                borderAlpha = if (item.isAvailable) 0.45f else 0.25f,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(item.flagEmoji, fontSize = 16.sp)
                            Text(
                                text = item.phoneNumber,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isAvailable) TextPrimary else TextMuted,
                                fontSize = 14.sp,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${item.platformEnum.label} • ₹${item.priceInr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                            TierBadge(tier = item.tierEnum)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = item.isAvailable,
                            onCheckedChange = { onToggleNumber(item) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = accent,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = ObsidianField,
                            ),
                        )
                        IconButton(onClick = { onDeleteNumber(item) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete number",
                                tint = RejectedRose.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCountryPicker) {
        CountryPickerBottomSheet(
            selectedCountry = selectedCountry,
            availableCountByIso = emptyMap(),
            accentColor = GoldPrimary,
            includeAllOption = false,
            onSelect = { if (it != null) selectedCountry = it },
            onDismiss = { showCountryPicker = false },
        )
    }
}

@Composable
private fun adminFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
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
