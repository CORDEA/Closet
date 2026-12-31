package jp.cordea.closet.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import jp.cordea.closet.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)
private val fontName = GoogleFont("M PLUS 1p")
private val fontFamily = FontFamily(
    Font(googleFont = fontName, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = fontName, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = fontName, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = fontName, fontProvider = provider, weight = FontWeight.ExtraBold),
)

private fun style(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = fontFamily,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight
)

val Typography = Typography(
    // Screen title, e.g. "Closet"
    headlineLarge = style(28, 36, FontWeight.ExtraBold).copy(letterSpacing = (-0.01).em),
    // Item details title
    headlineMedium = style(26, 34, FontWeight.ExtraBold),
    // Type select title
    headlineSmall = style(24, 32, FontWeight.ExtraBold),
    // Measurement values
    titleLarge = style(20, 28, FontWeight.ExtraBold),
    // Top app bar title
    titleMedium = style(17, 24, FontWeight.ExtraBold),
    // Card headers
    titleSmall = style(15, 20, FontWeight.ExtraBold),
    bodyLarge = style(16, 22, FontWeight.Normal),
    bodyMedium = style(15, 22, FontWeight.Normal),
    bodySmall = style(13, 18, FontWeight.Normal),
    labelLarge = style(16, 22, FontWeight.Bold),
    labelMedium = style(14, 20, FontWeight.Medium),
    labelSmall = style(12, 16, FontWeight.Normal),
)
