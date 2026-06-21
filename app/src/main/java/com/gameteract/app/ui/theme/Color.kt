package com.gameteract.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * GAMETERACT Premium Purple palette.
 * Deep void backgrounds with iridescent glossy purple accents.
 */

// ── Core Premium Palette ──
val GtBackground     = Color(0xFF0D0B14)   // Deep void purple-black
val GtSurface        = Color(0xFF161222)   // Elevated card surface
val GtSurfaceHigh    = Color(0xFF1E1832)   // Raised containers
val GtPrimary        = Color(0xFFBB86FC)   // Glossy light purple
val GtSecondary      = Color(0xFF9B59FF)   // Electric purple
val GtAccent         = Color(0xFFD4A5FF)   // Soft highlight purple
val GtTextPrimary    = Color(0xFFF0ECFF)   // Off-white lavender
val GtTextSecondary  = Color(0xFFB0A6C9)   // Muted purple-grey
val GtTextMuted      = Color(0xFF6B6182)   // Dimmed text

// ── Functional Colors ──
val GtError          = Color(0xFFFF6B7A)
val GtSuccess        = Color(0xFF4ADE80)
val GtWarning        = Color(0xFFFBBF24)

// ── Swipe Feedback ──
val SwipeRightGreen  = Color(0xFF4ADE80)
val SwipeLeftRed     = Color(0xFFFF6B7A)

// ── Card / Border ──
val GtBorder         = Color(0xFF2A2240)
val GtBorderGlow     = Color(0x30BB86FC)   // Faint purple glow
val GtShadow         = Color(0x60000000)
val OnlineIndicator  = Color(0xFF4ADE80)

// ══════════════════════════════════════════════════════
//  Legacy aliases — keeps the rest of the app compiling
// ══════════════════════════════════════════════════════
val DeepVoid         = GtBackground
val MidnightSlate    = GtSurface
val SurfaceElevated  = GtSurfaceHigh
val ElectricViolet   = GtPrimary
val NeonPurple       = GtSecondary
val PureWhite        = GtTextPrimary
val PaperWhite       = GtTextPrimary
val TextMuted        = GtTextSecondary
val Obsidian         = GtBackground
val SlateDark        = GtSurface
val SignalRed        = GtPrimary
val CardBorder       = GtBorder
val CardShadow       = GtShadow
val ErrorRed         = GtError
val SuccessGreen     = GtSuccess

// Discord shim
val DiscordBackground  = GtBackground
val DiscordSurface     = GtSurface
val DiscordBlurple     = GtPrimary
val DiscordTextPrimary = GtTextPrimary
val DiscordTextMuted   = GtTextSecondary

// Premium shim (previous revision)
val PremiumBackground  = GtBackground
val PremiumSurface     = GtSurface
val PremiumPrimary     = GtPrimary
val PremiumSecondary   = GtSecondary
val PremiumTextPrimary = GtTextPrimary
val PremiumTextMuted   = GtTextSecondary
