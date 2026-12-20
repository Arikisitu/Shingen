package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for Yomiko Purple (Default) theme
 *
 * Key colors:
 * Primary #8B5CF6
 * Secondary #6366F1
 * Dark background #101014
 * Light background #F8F7FC
 */
internal object TachiyomiColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFFA78BFA),
        onPrimary = Color(0xFF210A52),
        primaryContainer = Color(0xFF4C1D95),
        onPrimaryContainer = Color(0xFFEDE9FE),
        inversePrimary = Color(0xFF6D28D9),
        secondary = Color(0xFF818CF8), // Unread badge
        onSecondary = Color(0xFF1A1B4B), // Unread badge text
        secondaryContainer = Color(0xFF3730A3), // Navigation bar selector pill & progress
        onSecondaryContainer = Color(0xFFE0E7FF), // Navigation bar selector icon
        tertiary = Color(0xFF34D399), // Downloaded badge
        onTertiary = Color(0xFF003824), // Downloaded badge text
        tertiaryContainer = Color(0xFF065F46),
        onTertiaryContainer = Color(0xFFA7F3D0),
        background = Color(0xFF101014),
        onBackground = Color(0xFFE8E6F0),
        surface = Color(0xFF101014),
        onSurface = Color(0xFFE8E6F0),
        surfaceVariant = Color(0xFF1A1922), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFFC7C4D4),
        surfaceTint = Color(0xFF8B5CF6),
        inverseSurface = Color(0xFFE8E6F0),
        inverseOnSurface = Color(0xFF101014),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF8F8C9D),
        outlineVariant = Color(0xFF454352),
        surfaceContainerLowest = Color(0xFF0D0D11),
        surfaceContainerLow = Color(0xFF14131A),
        surfaceContainer = Color(0xFF1A1922), // Navigation bar background
        surfaceContainerHigh = Color(0xFF23212D),
        surfaceContainerHighest = Color(0xFF2C2A38),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF7C3AED),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF2E1065),
        inversePrimary = Color(0xFFC4B5FD),
        secondary = Color(0xFF4F46E5), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFE0E7FF), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFF1E1B4B), // Navigation bar selector icon
        tertiary = Color(0xFF059669), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFD1FAE5),
        onTertiaryContainer = Color(0xFF022C22),
        background = Color(0xFFF8F7FC),
        onBackground = Color(0xFF18171F),
        surface = Color(0xFFF8F7FC),
        onSurface = Color(0xFF18171F),
        surfaceVariant = Color(0xFFEEEAF8), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFF464454),
        surfaceTint = Color(0xFF8B5CF6),
        inverseSurface = Color(0xFF2D2B36),
        inverseOnSurface = Color(0xFFF4F2FA),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        outline = Color(0xFF777485),
        outlineVariant = Color(0xFFC8C5D4),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F0FA),
        surfaceContainer = Color(0xFFEEEAF8), // Navigation bar background
        surfaceContainerHigh = Color(0xFFE7E2F4),
        surfaceContainerHighest = Color(0xFFE0DAF0),
    )
}
