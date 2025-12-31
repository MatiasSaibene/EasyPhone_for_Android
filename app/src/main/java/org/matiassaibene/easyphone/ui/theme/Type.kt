package org.matiassaibene.easyphone.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.matiassaibene.easyphone.R

val MichromaFont = FontFamily(
    Font(R.font.michroma_normal, FontWeight.Normal)
)

val AlegreyaSansFont = FontFamily(
    Font(R.font.alegreyasans_bold, FontWeight.Bold)
)

val EasyPhoneTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = MichromaFont,
        fontWeight = FontWeight.Normal,
        fontSize = 50.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AlegreyaSansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AlegreyaSansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )
)


// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)