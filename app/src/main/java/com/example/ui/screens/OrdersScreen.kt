package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.PlatformType
import com.example.ui.components.GlowSurface
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedEmerald
import com.example.ui.theme.BorderHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianField
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.RejectedContainer
import com.example.ui.theme.RejectedRose
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    orders: List<OrderEntity>,
    onBrowseNumbers: () -> Unit,
    onCopiedMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    val filtered = remember(orders, statusFilter) {
        if (statusFilter == null) orders else orders.filter { it.statusEnum == statusFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "My Orders",
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
        )
        Text(
            text = "Live status synced with Admin Panel approvals",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                OrderFilterChip(
                    label = "All (${orders.size})",
                    selected = statusFilter == null,
                    accent = GoldPrimary,
                    onClick = { statusFilter = null },
                )
            }
            item {
                OrderFilterChip(
                    label = "Pending (${orders.count { it.statusEnum == OrderStatus.PENDING }})",
                    selected = statusFilter == OrderStatus.PENDING,
                    accent = PendingAmber,
                    onClick = { statusFilter = OrderStatus.PENDING },
                )
            }
            item {
                OrderFilterChip(
                    label = "Approved (${orders.count { it.statusEnum == OrderStatus.APPROVED }})",
                    selected = statusFilter == OrderStatus.APPROVED,
                    accent = ApprovedEmerald,
                    onClick = { statusFilter = OrderStatus.APPROVED },
                )
            }
            item {
                OrderFilterChip(
                    label = "Rejected (${orders.count { it.statusEnum == OrderStatus.REJECTED }})",
                    selected = statusFilter == OrderStatus.REJECTED,
                    accent = RejectedRose,
                    onClick = { statusFilter = OrderStatus.REJECTED },
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (filtered.isEmpty()) {
            EmptyOrdersView(
                hasAnyOrders = orders.isNotEmpty(),
                onBrowseNumbers = onBrowseNumbers,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { order ->
                    OrderHistoryCard(
                        order = order,
                        onCopiedMessage = onCopiedMessage,
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) accent.copy(alpha = 0.16f) else ObsidianCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.78f) else BorderSubtle),
        modifier = Modifier.height(48.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accent else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderEntity,
    onCopiedMessage: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val (statusColor, statusBg, statusIcon) = when (order.statusEnum) {
        OrderStatus.PENDING -> Triple(PendingAmber, PendingContainer, Icons.Rounded.HourglassTop)
        OrderStatus.APPROVED -> Triple(ApprovedEmerald, ApprovedContainer, Icons.Rounded.CheckCircle)
        OrderStatus.REJECTED -> Triple(RejectedRose, RejectedContainer, Icons.Rounded.Cancel)
    }
    val platformAccent = if (order.platformEnum == PlatformType.WHATSAPP) WhatsAppEmerald else TelegramCyan
    val dateLabel = remember(order.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(order.createdAt))
    }

    GlowSurface(
        glowColor = statusColor,
        borderAlpha = 0.55f,
        contentPadding = PaddingValues(15.dp),
        modifier = Modifier.fillMaxWidth(),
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
                    Text(
                        text = order.orderCode,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                    )
                    Text("•", color = TextMuted)
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.65f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = order.statusEnum.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = order.flagEmoji, fontSize = 20.sp)
                    Column {
                        Text(
                            text = order.phoneNumber,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${order.platformEnum.label} • ${order.countryName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = platformAccent,
                        )
                    }
                }
                Text(
                    text = "₹${order.priceInr}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AlternateEmail,
                        contentDescription = null,
                        tint = TelegramCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = order.buyerTelegramId,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = WhatsAppEmerald,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = order.buyerContactNumber,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                }
            }
            if (order.paymentUtr.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "UTR: ${order.paymentUtr}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                }
            }
            if (order.adminNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(9.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusBg.copy(alpha = 0.65f))
                        .border(0.7.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                ) {
                    Text(
                        text = "Admin: ${order.adminNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
            }
            if (order.statusEnum == OrderStatus.APPROVED) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianField)
                        .border(1.dp, ApprovedEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(order.phoneNumber))
                            onCopiedMessage("Copied ${order.phoneNumber}")
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy number",
                        tint = ApprovedEmerald,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Copy Activated Number",
                        style = MaterialTheme.typography.labelLarge,
                        color = ApprovedEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyOrdersView(
    hasAnyOrders: Boolean,
    onBrowseNumbers: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vault_emblem)
    } else {
        null
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        GlowSurface(
            glowColor = GoldPrimary,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    model = R.drawable.img_vault_emblem,
                    contentDescription = "No orders yet",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, BorderHighlight, RoundedCornerShape(20.dp)),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (hasAnyOrders) "No orders in this filter" else "No orders submitted yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pick a country & number, scan the QR code, and submit your Telegram ID to see live approvals here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onBrowseNumbers,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppEmerald,
                        contentColor = ObsidianBg,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(
                        text = "Browse Virtual Numbers",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
