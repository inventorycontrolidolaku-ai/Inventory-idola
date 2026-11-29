package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Otomatis"),
    LIGHT("light", "Terang"),
    DARK("dark", "Gelap");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

val LocalHubDarkTheme = compositionLocalOf { false }

@Immutable
data class HubAdaptivePalette(
    val isDark: Boolean,
    val canvasBg: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val drawerBg: Color,
    val drawerItemSelectedBg: Color,
    val drawerIconBox: Color,
    val drawerIconBoxSelected: Color,
    val border: Color,
    val inkPrimary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentButton: Color,
    val accentSoftBg: Color,
    val accentContainer: Color,
    val barActiveLight: Color,
    val barEmpty: Color,
    val scrim: Color,
    val statusSuccessBg: Color,
    val statusSuccessText: Color,
    val statusWarningBg: Color,
    val statusWarningText: Color,
    val statusErrorBg: Color,
    val statusErrorText: Color
)

private val LightAdaptivePalette = HubAdaptivePalette(
    isDark = false,
    canvasBg = Color(0xFFF4F6FB),
    surface = Color.White,
    surfaceSubtle = Color(0xFFF8FAFE),
    drawerBg = Color.White,
    drawerItemSelectedBg = Color(0xFFEEF4FF),
    drawerIconBox = Color(0xFFF1F5F9),
    drawerIconBoxSelected = Color(0xFFE0EAFF),
    border = Color(0xFFD8E0EC),
    inkPrimary = Color(0xFF0F172A),
    inkMuted = Color(0xFF475569),
    accent = HubRoyalBlue,
    accentButton = HubRoyalBlue,
    accentSoftBg = Color(0xFFEEF4FF),
    accentContainer = Color(0xFFE0EAFF),
    barActiveLight = Color(0xFFD6E4FF),
    barEmpty = Color(0xFFEBF0F7),
    scrim = Color(0xFF0F172A).copy(alpha = 0.24f),
    statusSuccessBg = Color(0xFFECFDF5),
    statusSuccessText = Color(0xFF047857),
    statusWarningBg = Color(0xFFFEF3C7),
    statusWarningText = Color(0xFFB45309),
    statusErrorBg = Color(0xFFFEF2F2),
    statusErrorText = Color(0xFFDC2626)
)

private val DarkAdaptivePalette = HubAdaptivePalette(
    isDark = true,
    canvasBg = Color(0xFF0B1120),
    surface = Color(0xFF111827),
    surfaceSubtle = Color(0xFF1A2334),
    drawerBg = Color(0xFF0F172A),
    drawerItemSelectedBg = Color(0xFF1E3A8A).copy(alpha = 0.48f),
    drawerIconBox = Color(0xFF1E293B),
    drawerIconBoxSelected = Color(0xFF2563EB),
    border = Color(0xFF263348),
    inkPrimary = Color(0xFFF1F5F9),
    inkMuted = Color(0xFF94A3B8),
    accent = Color(0xFF60A5FA),
    accentButton = Color(0xFF2563EB),
    accentSoftBg = Color(0xFF172554),
    accentContainer = Color(0xFF1E3A8A),
    barActiveLight = Color(0xFF1D4ED8).copy(alpha = 0.55f),
    barEmpty = Color(0xFF1E293B),
    scrim = Color.Black.copy(alpha = 0.58f),
    statusSuccessBg = Color(0xFF064E3B),
    statusSuccessText = Color(0xFF6EE7B7),
    statusWarningBg = Color(0xFF78350F),
    statusWarningText = Color(0xFFFCD34D),
    statusErrorBg = Color(0xFF7F1D1D),
    statusErrorText = Color(0xFFFCA5A5)
)

@Composable
fun hubAdaptivePalette(): HubAdaptivePalette =
    if (LocalHubDarkTheme.current) DarkAdaptivePalette else LightAdaptivePalette

private val UnifiedLightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = BackgroundLight,
    surfaceContainerHighest = PrimaryContainerLight,
    surfaceBright = SurfaceLight,
    surfaceDim = BackgroundLight,
    scrim = OnBackgroundLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val UnifiedDarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1E47),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF0B1120),
    surfaceContainerLow = Color(0xFF0F172A),
    surfaceContainer = Color(0xFF111827),
    surfaceContainerHigh = Color(0xFF1E293B),
    surfaceContainerHighest = Color(0xFF283548),
    surfaceBright = Color(0xFF1E293B),
    surfaceDim = Color(0xFF0B1120),
    scrim = Color.Black,
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF263348)
)

@Composable
fun InventoryHubTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) UnifiedDarkColorScheme else UnifiedLightColorScheme
    CompositionLocalProvider(LocalHubDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Alias for backwards compatibility
@Composable
fun IdolmartTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = InventoryHubTheme(darkTheme, dynamicColor, content)
