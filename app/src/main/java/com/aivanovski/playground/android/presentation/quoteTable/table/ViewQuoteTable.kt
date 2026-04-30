package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.runtime.Stable
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell

@Stable
class ViewQuoteTable(
    override val config: TableConfig
) : QuoteTable {

    private val items = MutableList(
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

    private val listeners = LinkedHashSet<Listener>()

    override fun patchData(newData: List<TableCell>) {
        if (newData.isEmpty()) return

        val changedRows = linkedMapOf<Int, MutableList<TableCell>>()
        for (item in newData) {
            val rowItems = items.getOrNull(item.row) ?: continue
            if (item.column !in rowItems.indices) continue

            rowItems[item.column] = item
            changedRows.getOrPut(item.row) { mutableListOf() }
                .add(item)
        }

        if (changedRows.isNotEmpty()) {
            val snapshot = changedRows.mapValues { (_, cells) -> cells.toList() }
            listeners.forEach { listener ->
                listener.onCellsChanged(snapshot)
            }
        }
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

    fun getRow(row: Int): List<TableCell> {
        return items.getOrNull(row) ?: emptyList()
    }

    fun addListener(listener: Listener) {
        listeners.add(listener)
    }

    fun removeListener(listener: Listener) {
        listeners.remove(listener)
    }

    fun interface Listener {
        fun onCellsChanged(changesByRow: Map<Int, List<TableCell>>)
    }
}
