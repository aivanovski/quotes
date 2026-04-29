package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

@Immutable
data class TableConfig(
    val rows: Int,
    val columns: Int,
    val columnWidths: List<Dp>,
    val rowHeight: Dp,
    val hasAggregatedCells: Boolean,
    val cellCountInAggregatedCell: Int
)