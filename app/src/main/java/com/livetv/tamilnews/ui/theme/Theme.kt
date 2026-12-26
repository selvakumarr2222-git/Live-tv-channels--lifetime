package com.livetv.tamilnews.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TvColors {
    val Obsidian = Color(0xFF070A0F)
    val Surface = Color(0xFF101622)
    val SurfaceElevated = Color(0xFF182234)
    val SurfaceTranslucent = Color(0xD90B1018)
    val BorderSubtle = Color(0x33FFFFFF)
    val FocusCyan = Color(0xFF00E5FF)
    val FocusHighContrast = Color(0xFFFFEA00)
    val LiveRed = Color(0xFFFF3D57)
    val LiveGreen = Color(0xFF00E676)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB6C2D4)
    val TextMuted = Color(0xFF7D8DA3)
    val FavoriteGold = Color(0xFFFFCA28)
}

private val DarkTvColorScheme = darkColorScheme(
    primary = TvColors.FocusCyan,
    onPrimary = TvColors.Obsidian,
    secondary = TvColors.LiveRed,
    onSecondary = Color.White,
    background = TvColors.Obsidian,
    onBackground = TvColors.TextPrimary,
    surface = TvColors.Surface,
    onSurface = TvColors.TextPrimary,
    surfaceVariant = TvColors.SurfaceElevated,
    onSurfaceVariant = TvColors.TextSecondary,
    error = TvColors.LiveRed,
    onError = Color.White
)

private val TvTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = TvColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        color = TvColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = TvColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = TvColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = TvColors.TextPrimary
    )
)

@Composable
fun TamilNewsLiveTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkTvColorScheme,
        typography = TvTypography,
        content = content
    )
}

/**
 * Shared TV remote D-pad focus highlight combining optional gentle scale and
 * high-visibility border ring. Supports High-Contrast Focus & Reduce Motion settings.
 */
@Composable
fun Modifier.tvFocusRing(
    isFocused: Boolean,
    highContrast: Boolean,
    reduceMotion: Boolean,
    shape: Shape = RoundedCornerShape(12.dp),
    unfocusedBorder: Color = Color.Transparent
): Modifier {
    val targetScale = if (isFocused && !reduceMotion) 1.05f else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 120),
        label = "tvFocusScale"
    )
    val borderColor = when {
        isFocused && highContrast -> TvColors.FocusHighContrast
        isFocused -> TvColors.FocusCyan
        else -> unfocusedBorder
    }
    val borderWidth = when {
        isFocused && highContrast -> 3.5.dp
        isFocused -> 2.5.dp
        unfocusedBorder != Color.Transparent -> 1.dp
        else -> 0.dp
    }

    return this
        .scale(scale)
        .then(
            if (borderWidth > 0.dp) {
                Modifier.border(width = borderWidth, color = borderColor, shape = shape)
            } else {
                Modifier
            }
        )
}
