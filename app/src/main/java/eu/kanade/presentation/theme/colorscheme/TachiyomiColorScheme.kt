package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for Shingen (Default) theme, extracted from the official Shingen emblem:
 * Crimson Red #D91E36, Warm Ivory #F4F1EA, Obsidian #0B0B0E, AMOLED #000000
 */
internal object TachiyomiColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFFFF5A6E),
        onPrimary = Color(0xFF3E000C),
        primaryContainer = Color(0xFF7A0D20),
        onPrimaryContainer = Color(0xFFFFDADB),
        inversePrimary = Color(0xFFC81E37),
        secondary = Color(0xFFE6DFD3), // Unread badge (warm ivory)
        onSecondary = Color(0xFF1F1C18), // Unread badge text
        secondaryContainer = Color(0xFF3B3530), // Navigation bar selector pill & progress
        onSecondaryContainer = Color(0xFFF4F1EA), // Navigation bar selector icon
        tertiary = Color(0xFF34D399), // Downloaded badge
        onTertiary = Color(0xFF003824), // Downloaded badge text
        tertiaryContainer = Color(0xFF065F46),
        onTertiaryContainer = Color(0xFFA7F3D0),
        background = Color(0xFF0B0B0E),
        onBackground = Color(0xFFF2EFE9),
        surface = Color(0xFF0B0B0E),
        onSurface = Color(0xFFF2EFE9),
        surfaceVariant = Color(0xFF161519),
        onSurfaceVariant = Color(0xFFC9C4BC),
        surfaceTint = Color(0xFFD91E36),
        inverseSurface = Color(0xFFF2EFE9),
        inverseOnSurface = Color(0xFF0B0B0E),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF918B84),
        outlineVariant = Color(0xFF423E3A),
        surfaceContainerLowest = Color(0xFF070709),
        surfaceContainerLow = Color(0xFF111014),
        surfaceContainer = Color(0xFF161519),
        surfaceContainerHigh = Color(0xFF201E24),
        surfaceContainerHighest = Color(0xFF2A272E),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFFC81E37),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDADB),
        onPrimaryContainer = Color(0xFF40000D),
        inversePrimary = Color(0xFFFF8894),
        secondary = Color(0xFF5C554B), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFEAE4D9), // Navigation bar selector pill & progress
        onSecondaryContainer = Color(0xFF1F1C18), // Navigation bar selector icon
        tertiary = Color(0xFF059669), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFD1FAE5),
        onTertiaryContainer = Color(0xFF022C22),
        background = Color(0xFFFAF8F5),
        onBackground = Color(0xFF191716),
        surface = Color(0xFFFAF8F5),
        onSurface = Color(0xFF191716),
        surfaceVariant = Color(0xFFEFECE6),
        onSurfaceVariant = Color(0xFF4A453F),
        surfaceTint = Color(0xFFC81E37),
        inverseSurface = Color(0xFF2E2B29),
        inverseOnSurface = Color(0xFFF6F3EE),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF7B756E),
        outlineVariant = Color(0xFFCEC8BF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF5F2EC),
        surfaceContainer = Color(0xFFEFECE6),
        surfaceContainerHigh = Color(0xFFE8E4DC),
        surfaceContainerHighest = Color(0xFFE0DBD2),
    )
}
