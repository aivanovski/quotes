package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell.AggregatedTableCell

@Stable
class ComposeQuoteTable(
    override val config: TableConfig
) : QuoteTable {

    private val aggregatedColumns = this.getAggregatedCellCount()

    val items = MutableList<MutableState<AggregatedTableCell>>(
        size = config.rows * aggregatedColumns,
        init = { aggregatedIndex ->
            val aggRow = aggregatedIndex / aggregatedColumns
            val aggCol = aggregatedIndex % aggregatedColumns

            val fromCol = aggCol * config.cellCountInAggregatedCell
            val toCol = (fromCol + config.cellCountInAggregatedCell).coerceIn(0, config.columns - 1)

            mutableStateOf(
                AggregatedTableCell(
                    row = aggRow,
                    column = aggCol,
                    cells = (fromCol..toCol)
                        .map { column ->
                            TableCell.EmptyCell(
                                row = aggRow,
                                column = column
                            )
                        }
                        .toMutableList()
                )
            )
        }
    )

    override fun patchData(newData: List<TableCell>) {
        val aggIndexToCellsMap = HashMap<Int, MutableList<TableCell>>()

        for (item in newData) {
            val aggRow = item.row
            val aggCol = item.column / config.cellCountInAggregatedCell
            val aggIndex = aggRow * aggregatedColumns + aggCol

            val aggCellItems = if (aggIndexToCellsMap.containsKey(aggIndex)) {
                aggIndexToCellsMap[aggIndex] as MutableList<TableCell>
            } else {
                mutableListOf<TableCell>()
                    .apply {
                        aggIndexToCellsMap[aggIndex] = this
                    }
            }

            aggCellItems.add(item)
        }

        for (cells in aggIndexToCellsMap.values) {
            val aggRow = cells.first().row
            val aggCol = cells.first().column / config.cellCountInAggregatedCell
            val aggIndex = aggRow * aggregatedColumns + aggCol
            if (aggIndex !in items.indices) continue

            val aggCell = items[aggIndex].value
            val newCells: MutableList<TableCell> = ArrayList(aggCell.cells)

            for (cell in cells) {
                val aggCellIndex = cell.column % config.cellCountInAggregatedCell
                if (aggCellIndex !in newCells.indices) continue

                newCells[aggCellIndex] = cell
            }

            items[aggIndex].value = aggCell.copy(
                cells = newCells
            )
        }

        // for (item in newData) {
        //     val aggRow = item.row
        //     val aggCol = item.column / ITEMS_IN_AGGREGATED_CELL
        //     val aggCellIndex = item.column % ITEMS_IN_AGGREGATED_CELL
        //
        //     val aggIndex = aggRow * aggregatedColumns + aggCol
        //
        //     if (aggIndex in items.indices) {
        //         val aggCell = items[aggIndex].value
        //         aggCell.cells
        //         items[aggIndex].value.cells[aggCellIndex] = item
        //     }
        // }
    }

    override fun getData(): List<TableCell> {
        return items
            .map { it.value.cells }
            .flatten()
    }

    override fun getCell(
        row: Int,
        column: Int
    ): TableCell? {
        val aggRow = row
        val aggCol = column / config.cellCountInAggregatedCell
        val aggIndex = aggRow * aggregatedColumns + aggCol
        if (aggIndex !in items.indices) return null

        val aggCell = items[aggIndex].value
        val aggCellIndex = column % config.cellCountInAggregatedCell
        if (aggCellIndex !in aggCell.cells.indices) return null

        return aggCell.cells[aggCellIndex]
    }
}