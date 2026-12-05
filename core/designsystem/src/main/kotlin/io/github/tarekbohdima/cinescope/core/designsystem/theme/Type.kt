package io.github.tarekbohdima.cinescope.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import io.github.tarekbohdima.cinescope.core.designsystem.R

// Downloadable font via Google Play services. Falls back to the default family while it
// downloads or when Play services are absent.
private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val outfit = GoogleFont("Outfit")

/** Outfit: a geometric display face for titles and headings; body text keeps the platform font. */
internal val OutfitFontFamily = FontFamily(
    Font(googleFont = outfit, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = outfit, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = outfit, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = outfit, fontProvider = fontProvider, weight = FontWeight.Bold),
)

private val defaults = Typography()

private fun TextStyle.outfit(weight: FontWeight) =
    copy(fontFamily = OutfitFontFamily, fontWeight = weight)

internal val CineScopeTypography = Typography(
    displayLarge = defaults.displayLarge.outfit(FontWeight.Bold),
    displayMedium = defaults.displayMedium.outfit(FontWeight.Bold),
    displaySmall = defaults.displaySmall.outfit(FontWeight.Bold),
    headlineLarge = defaults.headlineLarge.outfit(FontWeight.SemiBold),
    headlineMedium = defaults.headlineMedium.outfit(FontWeight.SemiBold),
    headlineSmall = defaults.headlineSmall.outfit(FontWeight.SemiBold),
    titleLarge = defaults.titleLarge.outfit(FontWeight.SemiBold),
    titleMedium = defaults.titleMedium.outfit(FontWeight.Medium),
    titleSmall = defaults.titleSmall.outfit(FontWeight.Medium),
    bodyLarge = defaults.bodyLarge,
    bodyMedium = defaults.bodyMedium,
    bodySmall = defaults.bodySmall,
    labelLarge = defaults.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = defaults.labelMedium,
    labelSmall = defaults.labelSmall,
)
