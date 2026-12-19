package com.crossah.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.crossah.app.engine.Difficulty

object CrossahColors {
    // Dark UI chrome
    val Background = Color(0xFF0B1220)
    val Surface = Color(0xFF131E32)
    val SurfaceMuted = Color(0xFF1C2B45)
    val Hairline = Color(0xFF24344F)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)

    // Unchanged serene river water
    val WaterTop = Color(0xFF38BDF8)
    val WaterMid = Color(0xFF0EA5E9)
    val WaterDeep = Color(0xFF0284C7)
    val WaterRipple = Color(0x38FFFFFF)

    // Golden beach sand shores
    val SandShore = Color(0xFFE5BA63)
    val SandShoreWarm = Color(0xFFD9A74A)
    val SandShoreActive = Color(0xFFF0CB7B)
    val SandShoreEdge = Color(0xFFC48E33)
    val SandFleckDark = Color(0xFF784512)
    val SandFleckLight = Color(0xFFFFF1C1)
    val SandShoreText = Color(0xFF261706)
    val SandShoreLabel = Color(0xFF6B3E11)

    val IslandSand = Color(0xFFE9C06B)
    val IslandSandActive = Color(0xFFF3D184)
    val IslandEdge = Color(0xFFB87F24)

    // Unchanged warm cedar wooden rowboat
    val BoatWood = Color(0xFF9A3412)
    val BoatWoodInner = Color(0xFFC2410C)
    val BoatWoodDark = Color(0xFF7C2D12)
    val BoatRim = Color(0xFFEA580C)
    val BoatOar = Color(0xFFD97706)
    val BoatOarBlade = Color(0xFFB45309)

    // Dark-mode difficulty badges
    val EasyBg = Color(0xFF064E3B)
    val EasyFg = Color(0xFF34D399)

    val MediumBg = Color(0xFF78350F)
    val MediumFg = Color(0xFFFBBF24)

    val HardBg = Color(0xFF7F1D1D)
    val HardFg = Color(0xFFF87171)

    // Semantic accents
    val Primary = Color(0xFF38BDF8)
    val HintGold = Color(0xFFFACC15)
    val DangerRed = Color(0xFFEF4444)
    val DangerSoft = Color(0xFFFECACA)
    val DropGlow = Color(0xFF10B981)
}

fun Difficulty.badgeColors(): Pair<Color, Color> = when (this) {
    Difficulty.EASY -> CrossahColors.EasyBg to CrossahColors.EasyFg
    Difficulty.MEDIUM -> CrossahColors.MediumBg to CrossahColors.MediumFg
    Difficulty.HARD -> CrossahColors.HardBg to CrossahColors.HardFg
}

private val DarkColorScheme = darkColorScheme(
    primary = CrossahColors.Primary,
    onPrimary = Color(0xFF082F49),
    secondary = CrossahColors.EasyFg,
    onSecondary = Color(0xFF022C22),
    background = CrossahColors.Background,
    onBackground = CrossahColors.TextPrimary,
    surface = CrossahColors.Surface,
    onSurface = CrossahColors.TextPrimary,
    surfaceVariant = CrossahColors.SurfaceMuted,
    onSurfaceVariant = CrossahColors.TextSecondary,
    error = CrossahColors.DangerRed,
    onError = Color.White
)

@Composable
fun CrossahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
