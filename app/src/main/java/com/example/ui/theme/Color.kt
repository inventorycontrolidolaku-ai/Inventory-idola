package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// Inventory Hub v4.0 Unified Brand Palette - Idolmart Royal Blue & Soft Cool Slate
val HubRoyalBlue = Color(0xFF1546B5)         // Primary Brand Royal Blue (Buttons, TopAppBar, Highlights)
val HubRoyalBlueDark = Color(0xFF0F358E)     // Deep Royal Blue (Gradient / Pressed)

// Adaptive light/dark surface & ink tokens backed by LocalHubDarkTheme
val HubSurfaceColor: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF111827) else Color(0xFFFFFFFF)

val HubSubtleBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF1A2334) else Color(0xFFF8FAFE)

val HubAccent: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF60A5FA) else HubRoyalBlue

val HubBlueSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF172554) else Color(0xFFEEF4FF)

val HubBlueContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF1E3A8A) else Color(0xFFE0EAFF)

val HubCanvasBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF0B1120) else Color(0xFFF4F6FB)

val HubCardBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF263348) else Color(0xFFD8E0EC)

val HubInkPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFF1F5F9) else Color(0xFF0F172A)

val HubInkMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF475569)

// Semantic Status Colors (adaptive for contrast in both Light and Dark)
val HubStatusSuccess: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF34D399) else Color(0xFF047857)

val HubStatusSuccessBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF064E3B) else Color(0xFFECFDF5)

val HubStatusWarning: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFFBBF24) else Color(0xFFB45309)

val HubStatusWarningBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF78350F) else Color(0xFFFEF3C7)

val HubStatusError: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFF87171) else Color(0xFFDC2626)

val HubStatusErrorBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF7F1D1D) else Color(0xFFFEF2F2)

// Legacy aliases mapped to unified Royal Blue palette for full compatibility
val HubGreenPrimary = HubRoyalBlue
val HubGreenAccent = HubRoyalBlueDark
val HubGreenLight = Color(0xFF3B82F6)
val HubGreenContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = HubBlueContainer
val HubNavyDark = Color(0xFF0F172A)
val HubGold = Color(0xFFD97706)
val HubGoldLight = Color(0xFFFEF3C7)

val PrimaryLight = HubRoyalBlue
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFE0EAFF)
val OnPrimaryContainerLight = HubRoyalBlueDark

val SecondaryLight = Color(0xFF334155)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFEEF4FF)
val OnSecondaryContainerLight = HubRoyalBlueDark

val TertiaryLight = Color(0xFF0284C7)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFE0F2FE)
val OnTertiaryContainerLight = Color(0xFF0369A1)

val BackgroundLight = Color(0xFFF4F6FB)
val OnBackgroundLight = Color(0xFF0F172A)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF0F172A)
val SurfaceVariantLight = Color(0xFFEEF4FF)
val OnSurfaceVariantLight = Color(0xFF475569)
val OutlineLight = Color(0xFF64748B)
val OutlineVariantLight = Color(0xFFD8E0EC)

val PrimaryDark = Color(0xFF93C5FD)
val OnPrimaryDark = Color(0xFF0F2557)
val PrimaryContainerDark = HubRoyalBlueDark
val OnPrimaryContainerDark = Color(0xFFE0EAFF)

val SecondaryDark = Color(0xFFCBD5E1)
val OnSecondaryDark = Color(0xFF1E293B)
val SecondaryContainerDark = Color(0xFF1E293B)
val OnSecondaryContainerDark = Color(0xFFE2E8F0)

val TertiaryDark = Color(0xFF7DD3FC)
val OnTertiaryDark = Color(0xFF0C4A6E)
val TertiaryContainerDark = Color(0xFF0369A1)
val OnTertiaryContainerDark = Color(0xFFE0F2FE)
