package com.dulceespera.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.dulceespera.app.R
import androidx.compose.ui.text.googlefonts.Font

// ─────────────────────────────────────────────
//  GOOGLE FONTS PROVIDER
//  Requiere la dependencia:
//  implementation("androidx.compose.ui:ui-text-google-fonts:1.7.3")
//
//  Y el archivo de certificados en:
//  res/values/font_certs.xml  (ver FONT_SETUP.md)
// ─────────────────────────────────────────────

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage   = "com.google.android.gms",
    certificates      = R.array.com_google_android_gms_fonts_certs
)

// ── Inter — Tipografía principal ─────────────
private val interGoogleFont = GoogleFont("Inter")

val InterFontFamily = FontFamily(
    Font(googleFont = interGoogleFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = interGoogleFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = interGoogleFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = interGoogleFont, fontProvider = provider, weight = FontWeight.Bold),
)

// ── Roboto — Tipografía secundaria (metadata clínica) ──
private val robotoGoogleFont = GoogleFont("Roboto")

val RobotoFontFamily = FontFamily(
    Font(googleFont = robotoGoogleFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = robotoGoogleFont, fontProvider = provider, weight = FontWeight.Medium),
)

// ─────────────────────────────────────────────
//  TIPOGRAFÍA — DulceEspera Style Guide
//
//  H1  → Inter Bold   24sp  → Títulos principales
//  H2  → Inter Medium 20sp  → Subtítulos
//  Body→ Inter Regular16sp  → Texto general
//  Btn → Inter Medium 16sp  → Botones
//  Label → Roboto Regular 12sp → Metadata clínica
// ─────────────────────────────────────────────

val DulceEsperaTypography = Typography(

    displayLarge = TextStyle(
        fontFamily    = InterFontFamily,
        fontWeight    = FontWeight.Bold,
        fontSize      = 24.sp,
        lineHeight    = 32.sp,
        letterSpacing = (-0.5).sp
    ),

    displayMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize   = 20.sp,
        lineHeight = 28.sp
    ),

    displaySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize   = 18.sp,
        lineHeight = 24.sp
    ),

    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize   = 16.sp,
        lineHeight = 24.sp
    ),

    bodyLarge = TextStyle(
        fontFamily    = InterFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 16.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.15.sp
    ),

    bodyMedium = TextStyle(
        fontFamily    = InterFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.25.sp
    ),

    bodySmall = TextStyle(
        fontFamily    = InterFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 13.sp,
        lineHeight    = 18.sp,
        letterSpacing = 0.4.sp
    ),

    labelLarge = TextStyle(
        fontFamily    = InterFontFamily,
        fontWeight    = FontWeight.Medium,
        fontSize      = 16.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.1.sp
    ),

    labelMedium = TextStyle(
        fontFamily    = RobotoFontFamily,
        fontWeight    = FontWeight.Medium,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.5.sp
    ),

    labelSmall = TextStyle(
        fontFamily    = RobotoFontFamily,
        fontWeight    = FontWeight.Normal,
        fontSize      = 12.sp,
        lineHeight    = 16.sp,
        letterSpacing = 0.5.sp
    )
)
