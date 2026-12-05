package com.example.android.popularmovies2.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.android.popularmovies2.core.designsystem.R

// Downloadable font via Google Play services, as the XML `@font/amaranth` provider font was.
// Falls back to the default family while it downloads or when Play services are absent.
private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val amaranth = GoogleFont("Amaranth")

internal val AmaranthFontFamily = FontFamily(
    Font(googleFont = amaranth, fontProvider = fontProvider),
    Font(googleFont = amaranth, fontProvider = fontProvider, weight = FontWeight.Bold),
)

// Detail-screen text styles mirror the old detail_text_{large,medium,small} styles
// (AppCompat Large/Medium/Small = 22/18/14sp, Amaranth). App-bar and menu styles keep the
// Material 3 defaults (Roboto), as the action bar did.
internal val PopularMoviesTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = AmaranthFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AmaranthFontFamily,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AmaranthFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
)
