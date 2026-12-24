package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorElevatedSurface = androidx.compose.ui.graphics.Color(0xFF1F2B44)

private val KhatuDarkColorScheme = darkColorScheme(
    primary = WhatsAppEmerald,
    onPrimary = ObsidianBg,
    primaryContainer = WhatsAppEmeraldContainer,
    onPrimaryContainer = WhatsAppEmerald,
    secondary = TelegramCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = TelegramCyanContainer,
    onSecondaryContainer = TelegramCyan,
    tertiary = GoldPrimary,
    onTertiary = ObsidianBg,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = GoldLight,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = ColorElevatedSurface,
    outline = BorderHighlight,
    outlineVariant = BorderSubtle,
    error = RejectedRose,
    onError = ObsidianBg,
    errorContainer = RejectedContainer,
    onErrorContainer = RejectedRose,
)

val KhatuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KhatuPremiumTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = KhatuDarkColorScheme,
        typography = KhatuTypography,
        shapes = KhatuShapes,
        content = content,
    )
}
