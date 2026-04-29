package com.aivanovski.playground.android.presentation.quoteTable.model

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

@Stable
data class TableCellData(
    val row: Int,
    val col: Int,
    val top: String,
    val topColor: Color,
    var bottom: String,
    val bottomColor: Color
)