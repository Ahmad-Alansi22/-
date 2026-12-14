package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.BscPerspective

val TealPrimary = Color(0xFF0D5C63)
val OnTealPrimary = Color(0xFFFFFFFF)
val TealPrimaryContainer = Color(0xFFCBEFF1)
val OnTealPrimaryContainer = Color(0xFF043236)

val MintSecondary = Color(0xFF148F77)
val OnMintSecondary = Color(0xFFFFFFFF)
val MintSecondaryContainer = Color(0xFFD0F2E8)
val OnMintSecondaryContainer = Color(0xFF06382D)

val CrimsonTertiary = Color(0xFFA62639)
val OnCrimsonTertiary = Color(0xFFFFFFFF)
val CrimsonTertiaryContainer = Color(0xFFFCE4E7)
val OnCrimsonTertiaryContainer = Color(0xFF5B0E1A)

val LightCanvasBackground = Color(0xFFF5F9F9)
val LightCardSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE7F0F0)
val DarkTextPrimary = Color(0xFF122326)
val DarkTextSecondary = Color(0xFF475E61)
val SubtleBorder = Color(0xFFDCE7E7)
val SubtleOutlineVariant = Color(0xFFC3D5D5)

// Dark Theme variants
val DarkTealPrimary = Color(0xFF66D1D8)
val DarkOnTealPrimary = Color(0xFF00363B)
val DarkTealContainer = Color(0xFF064B52)
val DarkOnTealContainer = Color(0xFFCBEFF1)

val DarkMintSecondary = Color(0xFF6CE0C4)
val DarkOnMintSecondary = Color(0xFF00382D)
val DarkMintContainer = Color(0xFF0B5243)
val DarkOnMintContainer = Color(0xFFD0F2E8)

val DarkCrimsonTertiary = Color(0xFFF59AA7)
val DarkOnCrimsonTertiary = Color(0xFF5D111E)
val DarkCrimsonContainer = Color(0xFF7D1B2A)
val DarkOnCrimsonContainer = Color(0xFFFCE4E7)

val DarkCanvasBackground = Color(0xFF0D1719)
val DarkCardSurface = Color(0xFF132225)
val DarkSurfaceVariant = Color(0xFF1C3034)
val LightTextPrimary = Color(0xFFE3EFEF)
val LightTextSecondary = Color(0xFFA7C0C2)
val DarkOutline = Color(0xFF2B4347)

// Perspective accent colors
val FinancialBg = Color(0xFFE8F5E9)
val FinancialFg = Color(0xFF1B5E20)

val PatientBg = Color(0xFFE0F7FA)
val PatientFg = Color(0xFF006064)

val InternalBg = Color(0xFFFFF3E0)
val InternalFg = Color(0xFFE65100)

val LearningBg = Color(0xFFEDE7F6)
val LearningFg = Color(0xFF4527A0)

data class PerspectiveColors(
    val container: Color,
    val content: Color
)

fun BscPerspective.badgeColors(isDark: Boolean): PerspectiveColors = when (this) {
    BscPerspective.FINANCIAL -> if (isDark) PerspectiveColors(Color(0xFF1B3A23), Color(0xFF81C784)) else PerspectiveColors(FinancialBg, FinancialFg)
    BscPerspective.PATIENT -> if (isDark) PerspectiveColors(Color(0xFF0D3840), Color(0xFF4DD0E1)) else PerspectiveColors(PatientBg, PatientFg)
    BscPerspective.INTERNAL -> if (isDark) PerspectiveColors(Color(0xFF3E2610), Color(0xFFFFB74D)) else PerspectiveColors(InternalBg, InternalFg)
    BscPerspective.LEARNING -> if (isDark) PerspectiveColors(Color(0xFF281D45), Color(0xFFB39DDB)) else PerspectiveColors(LearningBg, LearningFg)
}
