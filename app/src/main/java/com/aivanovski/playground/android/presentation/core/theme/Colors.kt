package com.aivanovski.playground.android.presentation.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val Purple40 = Color(0xFF_6650a4)
val PurpleGrey40 = Color(0xFF_625b71)
val Pink40 = Color(0xFF_7D5260)
val White = Color(0xFF_ffffff)

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

@Immutable
data class AppColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val green: Color,
    val red: Color,
    val primaryIcon: Color,
    val primaryText: Color
)

val LightAppColors = AppColors(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = White,
    green = Color(0xFF_2c9066),
    red = Color(0xFF_f2473b),
    primaryIcon = Color.Black,
    primaryText = Color.Black
)