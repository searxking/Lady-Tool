package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PinkoraLightColorScheme = lightColorScheme(
    primary = PinkoraPrimary,
    onPrimary = PinkoraWhite,
    primaryContainer = PinkoraRoseTint,
    onPrimaryContainer = PinkoraDarkText,
    secondary = PinkoraLavender,
    onSecondary = PinkoraWhite,
    secondaryContainer = PinkoraLavenderSoft,
    onSecondaryContainer = PinkoraDarkText,
    tertiary = PinkoraPrimaryDeep,
    onTertiary = PinkoraWhite,
    background = PinkoraLightPink,
    onBackground = PinkoraDarkText,
    surface = PinkoraWhite,
    onSurface = PinkoraDarkText,
    surfaceVariant = PinkoraBlushSurface,
    onSurfaceVariant = PinkoraMutedText,
    outline = PinkoraBorder,
    outlineVariant = PinkoraRoseTint,
    error = PinkoraDanger,
    onError = PinkoraWhite,
    errorContainer = PinkoraDangerBg,
    onErrorContainer = PinkoraDanger
)

val PinkoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PinkoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PinkoraLightColorScheme,
        typography = PinkoraTypography,
        shapes = PinkoraShapes,
        content = content
    )
}
