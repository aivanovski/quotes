package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell

@Stable
class SimpleComposeQuoteTable(
    override val config: TableConfig
) : QuoteTable {

    val frame = mutableStateOf<Long>(1)
    val items = MutableList(
        size = config.rows,
        init = { rowIndex ->
            MutableList<TableCell>(
                size = config.columns,
                init = { colIndex ->
                    TableCell.EmptyCell(
                        row = rowIndex,
                        column = colIndex
                    )
                }
            )
        }
    )

    override fun patchData(newData: List<TableCell>) {
        for (item in newData) {
            items[item.row][item.column] = item
        }

        frame.value += 1
    }

    override fun getData(): List<TableCell> {
        return items.flatten()
    }

    override fun getCell(
        row: Int,
        column: Int
    ): TableCell? {
        return items.getOrNull(row)?.getOrNull(column)
    }
}