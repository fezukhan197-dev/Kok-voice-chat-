package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Nocturnal Neon Studio Palette for KOK VOICE CHAT
val KokObsidian = Color(0xFF070A18)
val KokDeepNavy = Color(0xFF0C1126)
val KokSurfaceCard = Color(0xFF131A38)
val KokSurfaceElevated = Color(0xFF1B244B)
val KokSurfaceBorder = Color(0xFF2B386D)

val KokRoyalBlue = Color(0xFF4F7CFF)
val KokElectricViolet = Color(0xFF8B5CF6)
val KokNeonCyan = Color(0xFF00E5FF)
val KokVividMagenta = Color(0xFFD946EF)

val KokTextPrimary = Color(0xFFF4F7FF)
val KokTextSecondary = Color(0xFF9FB0D9)
val KokTextMuted = Color(0xFF6B7BA8)

val KokSuccessEmerald = Color(0xFF10B981)
val KokWarningAmber = Color(0xFFF59E0B)
val KokErrorCoral = Color(0xFFF43F5E)

object KokGradients {
    val background = Brush.verticalGradient(
        colors = listOf(KokObsidian, KokDeepNavy, Color(0xFF111030))
    )
    val primaryBrand = Brush.horizontalGradient(
        colors = listOf(KokRoyalBlue, KokElectricViolet)
    )
    val accentCyanPurple = Brush.linearGradient(
        colors = listOf(KokNeonCyan, KokRoyalBlue, KokElectricViolet)
    )
    val cardGlow = Brush.linearGradient(
        colors = listOf(Color(0xFF1A2452), Color(0xFF1D1744))
    )
    val spotlightCard = Brush.linearGradient(
        colors = listOf(Color(0xFF23337A), Color(0xFF3E1E78))
    )
}
