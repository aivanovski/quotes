package com.aivanovski.playground.android.presentation.quoteTable.model

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

@Immutable
sealed interface TableCell {

    val row: Int
    val column: Int

    @Immutable
    data class EmptyCell(
        override val row: Int,
        override val column: Int
    ) : TableCell

    @Immutable
    data class TitleCell(
        override val row: Int,
        override val column: Int,
        val title: String,
        val alignment: TextAlignment
    ) : TableCell

    @Immutable
    data class TwoLineCell(
        override val row: Int,
        override val column: Int,
        val topText: String,
        val topColor: Color,
        val bottomText: String,
        val bottomColor: Color
    ) : TableCell

    @Stable
    data class AggregatedTableCell(
        override val row: Int,
        override val column: Int,
        val cells: MutableList<TableCell>,
    ) : TableCell

    // @Immutable
    // data class SingleLineCell(
    //     override val row: Int,
    //     override val column: Int,
    //     val text: String,
    //     val color: Color
    // ) : TableCell
}