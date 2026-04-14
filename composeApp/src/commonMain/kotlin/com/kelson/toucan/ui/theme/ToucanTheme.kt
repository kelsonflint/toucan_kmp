package com.kelson.toucan.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.PromptType

// Toucan Bird Color Palette
// Inspired by the majestic Toco Toucan

// Beak colors - the iconic gradient
val ToucanOrange = Color(0xFFFF6D00)       // Vibrant orange beak
val ToucanYellow = Color(0xFFFFAB00)       // Yellow-orange beak
val ToucanRed = Color(0xFFE53935)          // Red beak tip

// Body colors
val ToucanBlack = Color(0xFF1A1A1A)        // Black plumage
val ToucanCharcoal = Color(0xFF2D2D2D)     // Softer black

// Chest/throat colors
val ToucanWhite = Color(0xFFFFFFFF)        // White chest
val ToucanCream = Color(0xFFFFF8E1)        // Warm cream

// Eye ring / tropical accents
val ToucanTeal = Color(0xFF00BFA5)         // Tropical teal (eye ring)
val ToucanBlue = Color(0xFF29B6F6)         // Sky blue accent

// Derived colors
val ToucanOrangeDark = Color(0xFFE65100)
val ToucanYellowLight = Color(0xFFFFE082)

// Prompt type colors - toucan-inspired and vibrant
object PromptColors {
    // Normal - Toucan teal (eye ring color)
    val NormalBackground = Color(0xFF37474F)
    val NormalText = Color(0xFFFFFFFF)

    // Minigame - Neon green on dark (synthwave style)
    val MinigameBackground = Color(0xFFFFAB00)
    val MinigameText = Color(0xFFFFFFFF) // Neon green to match the grid

    // Virus - Toucan red (beak tip)
    val VirusBackground = Color(0xFFE53935)
    val VirusText = Color(0xFFFFFFFF)

    // Virus Cure - Tropical blue (sky)
    val VirusCureBackground = Color(0xFF29B6F6)
    val VirusCureText = Color(0xFF1A1A1A)

    // Spotlight - Bright theatrical spotlight
    val SpotlightBackground = Color(0xFFFFEB3B)  // Bright yellow (label background)
    val SpotlightText = Color(0xFFFFFFFF)         // White text to pop off dark background

    // Challenge - Competitive red
    val ChallengeBackground = Color(0xFFD32F2F)
    val ChallengeText = Color(0xFFFFFFFF)

    // Wild Card - Mystery purple
    val WildCardBackground = Color(0xFF6A1B9A)
    val WildCardText = Color(0xFFFFFFFF)

    // Punishment - Dark orange (warning)
    val PunishmentBackground = Color(0xFF1b1d2c)
    val PunishmentText = Color(0xFFFFFFFF)

    // Spicy - Hot pink
    val SpicyBackground = Color(0xFFD81B60)
    val SpicyText = Color(0xFFFFFFFF)
}

data class PromptTypeColors(
    val background: Color,
    val text: Color,
    val label: String
)

// Charades deck themes - high contrast colors for forehead viewing
data class CharadesTheme(
    val gradientColors: List<Color>,
    val textColor: Color
)

fun getCharadesTheme(deckId: String): CharadesTheme {
    return when (deckId) {
        "movies" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFF8B0000), // Dark red
                Color(0xFFB22222), // Firebrick
                Color(0xFFCD5C5C)  // Indian red
            ),
            textColor = Color(0xFFFFD700) // Gold
        )
        "celebrities" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFF4A0080), // Deep purple
                Color(0xFF7B1FA2), // Purple
                Color(0xFFAB47BC)  // Light purple
            ),
            textColor = Color.White
        )
        "actions" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFFE65100), // Deep orange
                Color(0xFFFF9800), // Orange
                Color(0xFFFFB74D)  // Light orange
            ),
            textColor = Color(0xFF1A1A1A) // Black
        )
        "animals" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFF1B5E20), // Dark green
                Color(0xFF388E3C), // Green
                Color(0xFF66BB6A)  // Light green
            ),
            textColor = Color.White
        )
        "food" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFFFF8F00), // Amber
                Color(0xFFFFCA28), // Yellow
                Color(0xFFFFE082)  // Light yellow
            ),
            textColor = Color(0xFF3E2723) // Dark brown
        )
        "girls_night" -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFFC2185B), // Pink
                Color(0xFFE91E63), // Hot pink
                Color(0xFFF48FB1)  // Light pink
            ),
            textColor = Color.White
        )
        else -> CharadesTheme(
            gradientColors = listOf(
                Color(0xFF1976D2), // Blue (default)
                Color(0xFF2196F3),
                Color(0xFF64B5F6)
            ),
            textColor = Color.White
        )
    }
}

@Composable
fun getPromptTypeColors(type: PromptType, isVirusCure: Boolean = false): PromptTypeColors {
    return when {
        isVirusCure -> PromptTypeColors(
            background = PromptColors.VirusCureBackground,
            text = PromptColors.VirusCureText,
            label = "CURED!"
        )
        type == PromptType.Normal -> PromptTypeColors(
            background = PromptColors.NormalBackground,
            text = PromptColors.NormalText,
            label = "TOUCAN"
        )
        type == PromptType.Minigame -> PromptTypeColors(
            background = PromptColors.MinigameBackground,
            text = PromptColors.MinigameText,
            label = "MINIGAME"
        )
        type == PromptType.Virus -> PromptTypeColors(
            background = PromptColors.VirusBackground,
            text = PromptColors.VirusText,
            label = "VIRUS"
        )
        type == PromptType.Spotlight -> PromptTypeColors(
            background = PromptColors.SpotlightBackground,
            text = PromptColors.SpotlightText,
            label = "SPOTLIGHT"
        )
        type == PromptType.Challenge -> PromptTypeColors(
            background = PromptColors.ChallengeBackground,
            text = PromptColors.ChallengeText,
            label = "CHALLENGE"
        )
        type == PromptType.WildCard -> PromptTypeColors(
            background = PromptColors.WildCardBackground,
            text = PromptColors.WildCardText,
            label = "WILD CARD"
        )
        type == PromptType.Punishment -> PromptTypeColors(
            background = PromptColors.PunishmentBackground,
            text = PromptColors.PunishmentText,
            label = "PUNISHMENT"
        )
        type == PromptType.Spicy -> PromptTypeColors(
            background = PromptColors.SpicyBackground,
            text = PromptColors.SpicyText,
            label = "SPICY"
        )
        else -> PromptTypeColors(
            background = PromptColors.NormalBackground,
            text = PromptColors.NormalText,
            label = "NORMAL"
        )
    }
}

private val ToucanColorScheme = darkColorScheme(
    // Primary - orange beak pops on dark
    primary = ToucanOrange,
    onPrimary = ToucanBlack,
    primaryContainer = ToucanOrangeDark,
    onPrimaryContainer = ToucanYellow,

    // Secondary - teal accent
    secondary = ToucanTeal,
    onSecondary = ToucanBlack,
    secondaryContainer = ToucanTeal.copy(alpha = 0.3f),
    onSecondaryContainer = ToucanTeal,

    // Tertiary - red
    tertiary = ToucanRed,
    onTertiary = ToucanWhite,

    // Background - black plumage
    background = ToucanBlack,
    onBackground = ToucanWhite,

    // Surface - charcoal feathers
    surface = ToucanCharcoal,
    onSurface = ToucanWhite,
    surfaceVariant = Color(0xFF3D3D3D),
    onSurfaceVariant = ToucanYellowLight,

    // Outline
    outline = ToucanOrange,
    outlineVariant = ToucanCharcoal,

    // Error
    error = ToucanRed,
    onError = ToucanWhite
)

val ToucanShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun ToucanTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ToucanColorScheme,
        shapes = ToucanShapes,
        content = content
    )
}
