package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = Color.White,
    primaryContainer = NavySoft,
    onPrimaryContainer = OnNavySoft,
    secondary = GoldMuted,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = CrispSurface,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = BorderHairline,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = NavyLight,
    onPrimary = NavyDeep,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavySoft,
    secondary = GoldLight,
    onSecondary = OnGoldContainer,
    secondaryContainer = Color(0xFF473110),
    onSecondaryContainer = GoldContainer,
    tertiary = EmeraldLight,
    onTertiary = OnEmeraldContainer,
    tertiaryContainer = Color(0xFF0E432F),
    onTertiaryContainer = EmeraldContainer,
    background = DarkBackground,
    onBackground = Color(0xFFE5EAF2),
    surface = DarkSurface,
    onSurface = Color(0xFFE5EAF2),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF9FB0C7),
    outline = DarkBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

val AssemblyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun AssemblyManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AssemblyTypography,
        shapes = AssemblyShapes,
        content = content,
    )
}
