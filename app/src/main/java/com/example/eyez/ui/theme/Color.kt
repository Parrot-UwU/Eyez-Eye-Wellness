package com.example.eyez.ui.theme

import androidx.compose.ui.graphics.Color

// Sophisticated Neon Dark Palette
val NeonDarkBackground = Color(0xFF150214)
val NeonDarkText = Color(0xFFFEDFB8)
val NeonDarkCard = Color(0xFF40043D)
val NeonPink = Color(0xFFFC6FCF)
val NeonAccent = Color(0xFF4E1E2A)

// Light Theme Palette (Keep for fallback/secondary)
val Almond = Color(0xFFEED9C4)
val SoftBlue = Color(0xFFCBEEFE)
val Peach = Color(0xFFFED4AC)

val OnAlmond = Color(0xFF4A3F35)
val OnSoftBlue = Color(0xFF003545)
val OnPeach = Color(0xFF452B00)

val SoftBlueContainer = Color(0xFFB3E5FC)
val PeachContainer = Color(0xFFFFE0B2)

// Map to existing names for minimal refactoring where possible, 
// but primarily used in the new Theme definition.
val DarkBackground = NeonDarkBackground
val DarkFont = NeonDarkText
val DarkSurface = NeonDarkCard
val OnDarkSurface = NeonDarkText

val DarkPrimary = NeonPink
val OnDarkPrimary = Color.Black
val DarkPrimaryContainer = NeonAccent
val OnDarkPrimaryContainer = NeonDarkText
