package com.example.assistant.presentation.design

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val ColorExcellentContainer = Color(0xFF2F4D34)
val ColorExcellentText = Color(0xFFC8ECC9)
val ColorGoodContainer = Color(0xFF2F3C4D)
val ColorGoodText = Color(0xFFC8D7EC)
val ColorAverageContainer = Color(0xFF4D4D2F)
val ColorAverageText = Color(0xFFEBECC8)
val ColorFailingContainer = Color(0xFF4D2F4C)
val ColorFailingText = Color(0xFFECC8EB)
val ColorNeutralContainer = Color(0xFF3E3E3E)
val ColorNeutralText = Color(0xFFDADADA)

@Immutable
data class GradeColors(
    val colorExcellentContainer: Color,
    val colorOnExcellentContainer: Color,
    val colorGoodContainer: Color,
    val colorOnGoodContainer: Color,
    val colorAverageContainer: Color,
    val colorOnAverageContainer: Color,
    val colorFailingContainer: Color,
    val colorOnFailingContainer: Color,
    val colorPointsContainer: Color,
    val colorOnPointsContainer: Color,
)

val LightGradeColors = GradeColors(
    colorExcellentContainer = ColorExcellentContainer,
    colorOnExcellentContainer = ColorExcellentText,
    colorGoodContainer = ColorGoodContainer,
    colorOnGoodContainer = ColorGoodText,
    colorAverageContainer = ColorAverageContainer,
    colorOnAverageContainer = ColorAverageText,
    colorFailingContainer = ColorFailingContainer,
    colorOnFailingContainer = ColorFailingText,
    colorPointsContainer = ColorNeutralContainer,
    colorOnPointsContainer = ColorNeutralText,
)

val LocalGradeColors = staticCompositionLocalOf {
    LightGradeColors
}
