package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val NotoSansDevanagariFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold),
)

val KalamHandwrittenFamily = FontFamily(
    Font(R.font.kalam, FontWeight.Normal),
    Font(R.font.kalam, FontWeight.Bold),
)

val CopyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        color = BrandInk,
    ),
    headlineLarge = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        color = BrandInk,
    ),
    headlineMedium = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = BrandInk,
    ),
    titleLarge = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        color = BrandInk,
    ),
    titleMedium = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        color = QuestionInk,
    ),
    titleSmall = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = BrandInk,
    ),
    bodyLarge = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp,
        color = QuestionInk,
    ),
    bodyMedium = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = QuestionInk,
    ),
    bodySmall = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = MutedInk,
    ),
    labelLarge = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = NotoSansDevanagariFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

val HandwrittenQuestionStyle = TextStyle(
    fontFamily = KalamHandwrittenFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 17.sp,
    lineHeight = 28.sp,
    color = QuestionInk,
)

val HandwrittenAnswerStyle = TextStyle(
    fontFamily = KalamHandwrittenFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 28.sp,
    color = AnswerInk,
)

val HandwrittenBodyStyle = TextStyle(
    fontFamily = KalamHandwrittenFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 26.sp,
    color = AnswerInk,
)
