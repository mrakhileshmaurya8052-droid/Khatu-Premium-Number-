package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CountryInfo
import com.example.data.PlatformType
import com.example.data.VirtualNumberEntity
import com.example.data.WorldCountries
import com.example.ui.KhatuUiState
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.AppDownloadSheet
import com.example.ui.components.CountryPickerBottomSheet
import com.example.ui.components.CountrySelectorBar
import com.example.ui.components.GlowSurface
import com.example.ui.components.PlatformTwoSidedSwitcher
import com.example.ui.components.TierBadge
import com.example.ui.components.TopDownloadActionBar
import com.example.ui.theme.BorderHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianField
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppEmerald
import com.example.ui.theme.WhatsAppEmeraldContainer
import kotlinx.coroutines.launch

@Composable
fun CatalogScreen(
    uiState: KhatuUiState,
    onSelectCountry: (CountryInfo?) -> Unit,
    onPlatformPageChanged: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onBuyClick: (VirtualNumberEntity) -> Unit,
    onMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = uiState.activePlatformPage,
        pageCount = { 2 },
    )
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var showCountrySheet by remember { mutableStateOf(false) }
    var showDownloadSheet by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage) {
        onPlatformPageChanged(pagerState.currentPage)
    }

    val activeAccent by animateColorAsState(
        targetValue = if (pagerState.currentPage == 0) WhatsAppEmerald else TelegramCyan,
        label = "catalog_accent",
    )

    val activeCount = if (pagerState.currentPage == 0) {
        uiState.filteredWhatsAppNumbers.size
    } else {
        uiState.filteredTelegramNumbers.size
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        // Top Web + Android APK Download Bar
        TopDownloadActionBar(
            accentColor = activeAccent,
            onDownloadClick = { showDownloadSheet = true },
            onShareClick = {
                val link = uiState.paymentSettings.appDownloadUrl.ifBlank { uiState.paymentSettings.websiteUrl }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Khatu Premium Number — WhatsApp & Telegram Virtual Numbers\n$link"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Khatu Premium Number"))
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        // Premium Brand Header + Hero Card
        BrandHeroBanner(
            activePlatform = if (pagerState.currentPage == 0) PlatformType.WHATSAPP else PlatformType.TELEGRAM,
            totalLiveCount = uiState.numbers.count { it.isAvailable },
            accentColor = activeAccent,
        )
        Spacer(modifier = Modifier.height(12.dp))
        // Top Country Selector (all countries with dial code & flag)
        CountrySelectorBar(
            selectedCountry = uiState.selectedCountry,
            accentColor = activeAccent,
            availableCount = activeCount,
            onClick = { showCountrySheet = true },
        )
        Spacer(modifier = Modifier.height(10.dp))
        // Quick Popular Country Chips Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            item(key = "chip_all") {
                CountryQuickChip(
                    flag = "🌐",
                    label = "All",
                    dialCode = "",
                    selected = uiState.selectedCountry == null,
                    accent = activeAccent,
                    onClick = { onSelectCountry(null) },
                )
            }
            items(WorldCountries.POPULAR, key = { it.isoCode }) { country ->
                CountryQuickChip(
                    flag = country.flag,
                    label = country.isoCode,
                    dialCode = country.dialCode,
                    selected = uiState.selectedCountry?.isoCode == country.isoCode,
                    accent = activeAccent,
                    onClick = { onSelectCountry(country) },
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        // Two-Sided Switcher: Page 1 WhatsApp | Page 2 Telegram
        PlatformTwoSidedSwitcher(
            selectedPage = pagerState.currentPage,
            whatsAppCount = uiState.filteredWhatsAppNumbers.size,
            telegramCount = uiState.filteredTelegramNumbers.size,
            onSelectPage = { target ->
                coroutineScope.launch { pagerState.animateScrollToPage(target) }
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        // Compact search bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    "Search number digits, tier or code...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = activeAccent,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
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
                focusedBorderColor = activeAccent,
                unfocusedBorderColor = BorderSubtle,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = activeAccent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("number_search_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        // Horizontal Two-Sided Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            val platform = if (page == 0) PlatformType.WHATSAPP else PlatformType.TELEGRAM
            val list = if (page == 0) uiState.filteredWhatsAppNumbers else uiState.filteredTelegramNumbers
            val pageAccent = if (page == 0) WhatsAppEmerald else TelegramCyan
            val pageContainer = if (page == 0) WhatsAppEmeraldContainer else TelegramCyanContainer

            if (list.isEmpty()) {
                EmptyCountryNumbersCard(
                    platform = platform,
                    selectedCountry = uiState.selectedCountry,
                    accent = pageAccent,
                    onShowAll = {
                        onSelectCountry(null)
                        onSearchQueryChange("")
                    },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    items(list, key = { it.id }) { number ->
                        VirtualNumberCard(
                            number = number,
                            accent = pageAccent,
                            accentContainer = pageContainer,
                            onBuyClick = { onBuyClick(number) },
                        )
                    }
                }
            }
        }
    }

    if (showCountrySheet) {
        CountryPickerBottomSheet(
            selectedCountry = uiState.selectedCountry,
            availableCountByIso = uiState.availableCountByIso,
            accentColor = activeAccent,
            includeAllOption = true,
            onSelect = onSelectCountry,
            onDismiss = { showCountrySheet = false },
        )
    }

    if (showDownloadSheet) {
        AppDownloadSheet(
            settings = uiState.paymentSettings,
            onMessage = onMessage,
            onDismiss = { showDownloadSheet = false },
        )
    }
}

@Composable
private fun BrandHeroBanner(
    activePlatform: PlatformType,
    totalLiveCount: Int,
    accentColor: Color,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        GoldPrimary.copy(alpha = 0.65f),
                        accentColor.copy(alpha = 0.5f),
                        BorderSubtle,
                    )
                ),
                shape = RoundedCornerShape(22.dp),
            ),
    ) {
        AsyncImage(
            model = R.drawable.img_hero_banner,
            contentDescription = "Khatu Premium Global Network",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            ObsidianBg.copy(alpha = 0.90f),
                            ObsidianBg.copy(alpha = 0.58f),
                            Color.Transparent,
                        )
                    )
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "ULTRA HD • INSTANT VIRTUAL SIM",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column {
                Text(
                    text = "Khatu Premium",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    maxLines = 1,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (activePlatform == PlatformType.WHATSAPP) {
                            "WhatsApp Virtual Numbers"
                        } else {
                            "Telegram Virtual Numbers"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(text = "•", color = TextMuted)
                    Text(
                        text = "$totalLiveCount live",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryQuickChip(
    flag: String,
    label: String,
    dialCode: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) accent.copy(alpha = 0.16f) else ObsidianCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (selected) accent.copy(alpha = 0.8f) else BorderSubtle,
        ),
        modifier = Modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = flag, fontSize = 15.sp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
            if (dialCode.isNotBlank()) {
                Text(
                    text = dialCode,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = if (selected) accent else TextMuted,
                )
            }
        }
    }
}

@Composable
private fun VirtualNumberCard(
    number: VirtualNumberEntity,
    accent: Color,
    accentContainer: Color,
    onBuyClick: () -> Unit,
) {
    val platformIcon = if (number.platformEnum == PlatformType.WHATSAPP) {
        Icons.Rounded.Chat
    } else {
        Icons.Rounded.Send
    }

    GlowSurface(
        glowColor = accent,
        shape = RoundedCornerShape(20.dp),
        borderAlpha = 0.48f,
        contentPadding = PaddingValues(15.dp),
        onClick = onBuyClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("number_card_${number.id}"),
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
                        text = number.countryName,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        color = accentContainer,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.6.dp, accent.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = platformIcon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(11.dp),
                            )
                            Text(
                                text = number.platformEnum.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                TierBadge(tier = number.tierEnum)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = number.phoneNumber,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 0.5.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = number.validityLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onBuyClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianBg,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("buy_button_${number.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Buy ₹${number.priceInr}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCountryNumbersCard(
    platform: PlatformType,
    selectedCountry: CountryInfo?,
    accent: Color,
    onShowAll: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vault_emblem)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlowSurface(
            glowColor = accent,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    model = R.drawable.img_vault_emblem,
                    contentDescription = "No numbers available",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, BorderHighlight, RoundedCornerShape(18.dp)),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (selectedCountry != null) {
                        "No ${platform.label} numbers for ${selectedCountry.name}"
                    } else {
                        "No matching ${platform.label} numbers"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Browse all countries or add fresh stock inside the Admin Panel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onShowAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianBg,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(
                        text = "Show All Countries",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
