package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage

// Local bundled Google Fonts (Inter + Noto Sans Gujarati + Noto Sans Devanagari)
val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
)

val NotoSansGujaratiFontFamily = FontFamily(
    Font(R.font.noto_sans_gujarati, FontWeight.Normal),
    Font(R.font.noto_sans_gujarati_medium, FontWeight.Medium),
    Font(R.font.noto_sans_gujarati_bold, FontWeight.SemiBold),
    Font(R.font.noto_sans_gujarati_bold, FontWeight.Bold),
)

val NotoSansDevanagariFontFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari_medium, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari_bold, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold),
)

const val TABULAR_NUMS = "tnum"

fun fontFamilyFor(language: AppLanguage): FontFamily = when (language) {
    AppLanguage.EN -> InterFontFamily
    AppLanguage.GU -> NotoSansGujaratiFontFamily
    AppLanguage.HI -> NotoSansDevanagariFontFamily
}

fun agriHawkTypographyFor(language: AppLanguage): Typography {
    val family = fontFamilyFor(language)
    // Slightly looser line heights for Indic ascenders/descenders
    val isIndic = language != AppLanguage.EN
    return Typography(
        displaySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = if (isIndic) 40.sp else 36.sp,
            letterSpacing = if (isIndic) 0.sp else (-0.6).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = if (isIndic) 32.sp else 28.sp,
            letterSpacing = if (isIndic) 0.sp else (-0.4).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = if (isIndic) 28.sp else 24.sp,
            letterSpacing = if (isIndic) 0.sp else (-0.25).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = if (isIndic) 24.sp else 20.sp,
            letterSpacing = if (isIndic) 0.sp else (-0.1).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = if (isIndic) 21.sp else 18.sp,
            letterSpacing = 0.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = if (isIndic) 25.sp else 22.sp,
            letterSpacing = 0.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = if (isIndic) 22.sp else 19.sp,
            letterSpacing = 0.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = if (isIndic) 19.sp else 16.sp,
            letterSpacing = if (isIndic) 0.sp else 0.05.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = if (isIndic) 20.sp else 18.sp,
            letterSpacing = if (isIndic) 0.sp else 0.1.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = if (isIndic) 16.sp else 14.sp,
            letterSpacing = if (isIndic) 0.1.sp else 0.35.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = if (isIndic) 15.sp else 13.sp,
            letterSpacing = if (isIndic) 0.1.sp else 0.4.sp,
        ),
    )
}

/**
 * Keeps Western digits (0-9) aligned with tabular numerals across EN / GU / HI scripts.
 */
fun TextStyle.tabular(): TextStyle = copy(
    fontFamily = InterFontFamily,
    fontFeatureSettings = TABULAR_NUMS,
)
