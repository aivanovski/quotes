package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

fun QuoteTable.calculateAggregatedColumnWidth(
    aggregatedColumnIndex: Int,
): Dp {
    val startIdx = aggregatedColumnIndex * config.cellCountInAggregatedCell
    val endIdx = min(startIdx + config.cellCountInAggregatedCell - 1, config.columns - 1)
    val cellCount = endIdx - startIdx

    var aggregatedCellWidth = 0.dp
    for (idx in startIdx..endIdx) {
        aggregatedCellWidth += config.columnWidths[idx]
    }

    return aggregatedCellWidth
}

fun QuoteTable.getAggregatedCellCount(): Int {
    return if (config.columns % config.cellCountInAggregatedCell == 0) {
        config.columns / config.cellCountInAggregatedCell
    } else {
        config.columns / config.cellCountInAggregatedCell + 1
    }
}