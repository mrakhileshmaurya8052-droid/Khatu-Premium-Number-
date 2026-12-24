package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CountryInfo
import com.example.data.NumberTier
import com.example.data.PaymentSettingsEntity
import com.example.data.WorldCountries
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
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppEmerald
import com.example.ui.theme.WhatsAppEmeraldContainer
import java.io.File

@Composable
fun ObsidianAmbientBackground(
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ambient_accent",
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                // Top-right soft platform glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(animatedAccent.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = size.width * 0.78f,
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                )
                // Top-left gold prestige aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GoldPrimary.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.2f),
                        radius = size.width * 0.55f,
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.12f, size.height * 0.2f),
                )
            },
    ) {
        content()
    }
}

@Composable
fun GlowSurface(
    glowColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = ObsidianCard,
    borderAlpha: Float = 0.42f,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glowColor.copy(alpha = borderAlpha),
            BorderSubtle.copy(alpha = 0.85f),
            GoldPrimary.copy(alpha = borderAlpha * 0.45f),
        )
    )
    val baseModifier = modifier
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    containerColor.copy(alpha = 0.98f),
                    ObsidianSurface.copy(alpha = 0.98f),
                )
            )
        )
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .let { m ->
            if (onClick != null) m.clickable(onClick = onClick) else m
        }
        .padding(contentPadding)

    Box(modifier = baseModifier) {
        content()
    }
}

@Composable
fun TierBadge(
    tier: NumberTier,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, icon) = when (tier) {
        NumberTier.DIAMOND -> Triple(
            Brush.horizontalGradient(listOf(GoldContainer, TelegramCyanContainer)),
            GoldLight,
            Icons.Rounded.Diamond,
        )
        NumberTier.VIP -> Triple(
            Brush.horizontalGradient(listOf(GoldContainer, GoldContainer)),
            GoldPrimary,
            Icons.Rounded.AutoAwesome,
        )
        NumberTier.STANDARD -> Triple(
            Brush.horizontalGradient(listOf(ObsidianCardElevated, ObsidianCardElevated)),
            TextSecondary,
            null,
        )
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                width = 0.75.dp,
                color = when (tier) {
                    NumberTier.DIAMOND -> GoldPrimary.copy(alpha = 0.65f)
                    NumberTier.VIP -> GoldPrimary.copy(alpha = 0.4f)
                    NumberTier.STANDARD -> BorderSubtle
                },
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp),
            )
        }
        Text(
            text = tier.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun CountrySelectorBar(
    selectedCountry: CountryInfo?,
    accentColor: Color,
    availableCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlowSurface(
        glowColor = accentColor,
        shape = RoundedCornerShape(18.dp),
        containerColor = ObsidianCardElevated,
        borderAlpha = 0.65f,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("country_selector_button"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selectedCountry != null) {
                        Text(text = selectedCountry.flag, fontSize = 20.sp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "All countries",
                            tint = accentColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedCountry == null) "ALL COUNTRIES" else "SELECTED COUNTRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = selectedCountry?.name ?: "Worldwide (190+ Codes)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (selectedCountry != null) {
                            Text(
                                text = selectedCountry.dialCode,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "$availableCount live",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose country",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun PlatformTwoSidedSwitcher(
    selectedPage: Int,
    whatsAppCount: Int,
    telegramCount: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurface)
            .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PlatformTabPill(
            title = "WhatsApp",
            subtitle = "$whatsAppCount ready",
            icon = Icons.Rounded.Chat,
            accent = WhatsAppEmerald,
            container = WhatsAppEmeraldContainer,
            selected = selectedPage == 0,
            onClick = { onSelectPage(0) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_whatsapp_page"),
        )
        PlatformTabPill(
            title = "Telegram",
            subtitle = "$telegramCount ready",
            icon = Icons.Rounded.Send,
            accent = TelegramCyan,
            container = TelegramCyanContainer,
            selected = selectedPage == 1,
            onClick = { onSelectPage(1) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_telegram_page"),
        )
    }
}

@Composable
private fun PlatformTabPill(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    container: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) container else Color.Transparent,
        label = "pill_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.78f) else Color.Transparent,
        label = "pill_border",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accent else TextMuted,
        label = "pill_fg",
    )

    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimary else TextSecondary,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryPickerBottomSheet(
    selectedCountry: CountryInfo?,
    availableCountByIso: Map<String, Int>,
    accentColor: Color,
    includeAllOption: Boolean = true,
    onSelect: (CountryInfo?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            WorldCountries.ALL
        } else {
            WorldCountries.ALL.filter {
                it.name.lowercase().contains(q) ||
                    it.dialCode.lowercase().contains(q) ||
                    it.isoCode.lowercase().contains(q)
            }
        }
    }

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
                .heightIn(max = 560.dp)
                .padding(horizontal = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Choose Country & Code",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${WorldCountries.ALL.size} countries supported worldwide",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close country picker",
                        tint = TextSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("Search country name or +code (e.g. +91, USA)", color = TextMuted)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = accentColor,
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = TextMuted,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianField,
                    unfocusedContainerColor = ObsidianField,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = accentColor,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("country_search_input"),
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (includeAllOption && query.isBlank()) {
                    item(key = "all_countries") {
                        val isAllSelected = selectedCountry == null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isAllSelected) accentColor.copy(alpha = 0.14f) else ObsidianCard)
                                .border(
                                    1.dp,
                                    if (isAllSelected) accentColor.copy(alpha = 0.7f) else BorderSubtle,
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable {
                                    onSelect(null)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "All Countries (Global)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Show every available virtual number",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                            if (isAllSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = accentColor,
                                )
                            }
                        }
                    }
                }
                items(items = filtered, key = { "${it.isoCode}_${it.dialCode}" }) { country ->
                    val isSelected = selectedCountry?.isoCode == country.isoCode
                    val count = availableCountByIso[country.isoCode] ?: 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) accentColor.copy(alpha = 0.14f) else ObsidianCard)
                            .border(
                                1.dp,
                                if (isSelected) accentColor.copy(alpha = 0.7f) else BorderSubtle.copy(alpha = 0.7f),
                                RoundedCornerShape(14.dp),
                            )
                            .clickable {
                                onSelect(country)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = country.flag, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = country.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (count > 0) "$count available now" else country.isoCode,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (count > 0) accentColor else TextMuted,
                            )
                        }
                        Surface(
                            color = ObsidianCardElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.5.dp, BorderHighlight),
                        ) {
                            Text(
                                text = country.dialCode,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentQrCard(
    settings: PaymentSettingsEntity,
    amountInr: Int,
    orderNote: String,
    accentColor: Color,
    qrSize: Dp = 196.dp,
    onCopiedUpi: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val hasCustomQr = settings.customQrPath.isNotBlank() && remember(settings.customQrPath) {
        File(settings.customQrPath).exists()
    }
    val generatedQr = remember(settings.upiId, settings.merchantName, amountInr, orderNote) {
        val uri = QrCodeGenerator.buildUpiUri(
            upiId = settings.upiId,
            merchantName = settings.merchantName,
            amountInr = amountInr,
            note = orderNote,
        )
        QrCodeGenerator.generateQrBitmap(uri, 640)
    }

    GlowSurface(
        glowColor = GoldPrimary,
        shape = RoundedCornerShape(22.dp),
        containerColor = ObsidianCardElevated,
        borderAlpha = 0.65f,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (hasCustomQr) "OFFICIAL ADMIN QR" else "SCAN & PAY VIA UPI",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = settings.merchantName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                }
                if (amountInr > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "₹$amountInr",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = accentColor,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            // High-contrast crisp QR frame
            Box(
                modifier = Modifier
                    .size(qrSize + 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(2.dp, GoldPrimary.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (hasCustomQr) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(settings.customQrPath))
                            .crossfade(true)
                            .build(),
                        contentDescription = "Admin Payment QR Code",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else if (generatedQr != null) {
                    Image(
                        bitmap = generatedQr,
                        contentDescription = "Generated UPI Payment QR Code",
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianField)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(settings.upiId))
                        onCopiedUpi()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UPI ID",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Text(
                        text = settings.upiId,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy UPI ID",
                    tint = GoldLight,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (settings.paymentNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = settings.paymentNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
