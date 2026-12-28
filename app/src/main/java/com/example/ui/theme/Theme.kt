package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.ThemeProfileEntity

@Composable
fun PrismLauncherTheme(
    themeProfile: ThemeProfileEntity?,
    content: @Composable () -> Unit
) {
    val primary = Color(themeProfile?.primaryHex ?: 0xFF00E5FF)
    val secondary = Color(themeProfile?.secondaryHex ?: 0xFF7C4DFF)
    val tertiary = Color(themeProfile?.tertiaryHex ?: 0xFFFF4081)
    val background = Color(themeProfile?.backgroundHex ?: 0xFF0B0E17)
    val surface = Color(themeProfile?.surfaceHex ?: 0xFF161B2C)
    val cornerDp = (themeProfile?.globalCornerRadiusDp ?: 22).coerceIn(0, 36)
    val fontKey = themeProfile?.fontFamilyKey ?: "SPACE_GROTESK"

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF050811),
        primaryContainer = primary.copy(alpha = 0.22f),
        onPrimaryContainer = Color.White,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = secondary.copy(alpha = 0.24f),
        onSecondaryContainer = Color.White,
        tertiary = tertiary,
        onTertiary = Color.White,
        background = background,
        onBackground = Color(0xFFF3F6FF),
        surface = surface,
        onSurface = Color(0xFFF3F6FF),
        surfaceVariant = surface.copy(alpha = 0.85f),
        onSurfaceVariant = Color(0xFFB4C0DC),
        outline = primary.copy(alpha = 0.38f)
    )

    val shapes = Shapes(
        extraSmall = RoundedCornerShape((cornerDp / 3).dp),
        small = RoundedCornerShape((cornerDp / 2).dp),
        medium = RoundedCornerShape(cornerDp.dp),
        large = RoundedCornerShape((cornerDp + 4).dp),
        extraLarge = RoundedCornerShape((cornerDp + 8).dp)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildLauncherTypography(fontKey),
        shapes = shapes,
        content = content
    )
}
