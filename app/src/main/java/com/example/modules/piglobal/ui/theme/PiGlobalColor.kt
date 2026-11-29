package com.example.modules.piglobal.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LocalHubDarkTheme

val BrandNavy = Color(0xFF1546B5)
val BrandBlue = Color(0xFF1546B5)
val BrandBlueDark = Color(0xFF0F358E)
val BrandSky = Color(0xFF2563EB)
val BrandTeal = Color(0xFF1546B5)

val BrandBlueAccent: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF60A5FA) else BrandBlue

val SlateCardBg: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF111827) else Color(0xFFFFFFFF)

val StatusGreen: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF34D399) else Color(0xFF059669)

val StatusAmber: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFFBBF24) else Color(0xFFD97706)

val StatusRed: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFF87171) else Color(0xFFDC2626)

val StatusPurple = Color(0xFF1546B5)

val Slate50: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF0B1120) else Color(0xFFF4F6FB)

val Slate100: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF1A2334) else Color(0xFFF1F5F9)

val Slate200: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF263348) else Color(0xFFE2E8F0)

val Slate300: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF334155) else Color(0xFFCBD5E1)

val Slate400: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF64748B)

val Slate500: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF475569)

val Slate600: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF475569)

val Slate700: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFCBD5E1) else Color(0xFF334155)

val Slate800: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFE2E8F0) else Color(0xFF1E293B)

val Slate900: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalHubDarkTheme.current) Color(0xFFF1F5F9) else Color(0xFF0F172A)
