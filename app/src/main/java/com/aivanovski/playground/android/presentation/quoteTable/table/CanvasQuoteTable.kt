package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.runtime.mutableStateOf
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell

class CanvasQuoteTable(
    override val config: TableConfig
) : QuoteTable {

    val frame = mutableStateOf<Long>(1)
    val items = MutableList<TableCell>(
        size = config.rows * config.columns,
        init = { index ->
            TableCell.EmptyCell(
                row = index / config.columns,
                column = index % config.columns
            )
        }
    )

    override fun patchData(newData: List<TableCell>) {
        for (item in newData) {
            val index = item.row * config.columns + item.column
            if (index in items.indices) {
                items[index] = item
            }
        }

        frame.value += 1
    }

    override fun getData(): List<TableCell> {
        return items
    }

    override fun getCell(
        row: Int,
        column: Int
    ): TableCell? {
        val index = row * config.columns + column
        return items.getOrNull(index)
    }
}