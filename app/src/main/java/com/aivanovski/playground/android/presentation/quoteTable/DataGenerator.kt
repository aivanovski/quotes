package com.aivanovski.playground.android.presentation.quoteTable

import com.aivanovski.playground.android.presentation.core.theme.LightAppColors
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell
import com.aivanovski.playground.android.presentation.quoteTable.model.TextAlignment
import com.aivanovski.playground.android.presentation.quoteTable.table.QuoteTable
import kotlin.random.Random

class DataGenerator(
    private val table: QuoteTable,
    private val isUseTheSameValues: Boolean = false
) {

    private val random = Random(System.currentTimeMillis())

    fun generateStockTitleCells(): List<TableCell> {
        return (0 until table.config.rows).map { index ->
            val symbol = if (index < STOCK_SYMBOLS.size) {
                STOCK_SYMBOLS[index]
            } else {
                val baseSymbol = STOCK_SYMBOLS[index % STOCK_SYMBOLS.size]
                val suffix = index / STOCK_SYMBOLS.size
                "$baseSymbol$suffix"
            }

            TableCell.TitleCell(
                row = index,
                column = 0,
                title = symbol,
                alignment = TextAlignment.START
            )
        }
    }

    fun generateColumnTitleCells(): List<TableCell> {
        return (0 until table.config.columns).map { index ->
            val title = when (index) {
                0 -> "Symbol"
                else -> "Column $index"
            }

            TableCell.TitleCell(
                row = 0,
                column = index,
                title = title,
                alignment = TextAlignment.CENTER
            )
        }
    }

    fun generateInitialData(): List<TableCell> {
        val items = mutableListOf<TableCell>()

        for (row in 1 until table.config.rows) {
            for (col in 1 until table.config.columns) {
                items.add(
                    generateNewValue(
                        row = row,
                        column = col
                    )
                )
            }
        }

        return items
    }

    fun generateNewData(
        maxNumberOfCells: Int
    ): List<TableCell> {
        val count = random.nextInt(maxNumberOfCells)

        val items = mutableListOf<TableCell>()
        for (i in 0 until count) {
            if (table.config.rows <= 1 || table.config.columns <= 1) continue

            val row = 1 + random.nextInt(table.config.rows - 1)
            val column = 1 + random.nextInt(table.config.columns - 1)

            val isUsePreviousValue = (random.nextInt(2) == 1 && isUseTheSameValues)

            if (isUsePreviousValue) {
                val previousCell = table.getCell(row, column) ?: continue
                items.add(previousCell)
            } else {
                items.add(
                    generateNewValue(
                        row = row,
                        column = column
                    )
                )
            }
        }

        return items
    }

    private fun generateNewValue(
        row: Int,
        column: Int
    ): TableCell.TwoLineCell {

        val topValue = (random.nextInt(VALUE_RANGE.first, VALUE_RANGE.last)
            .toDouble() / VALUE_RANGE.last).toString()

        val bottomValue = (random.nextInt(VALUE_RANGE.first, VALUE_RANGE.last)
            .toDouble() / VALUE_RANGE.last).toString()

        val topColor = if (topValue.toDouble() > 0) LightAppColors.green else LightAppColors.red

        val bottomColor =
            if (bottomValue.toDouble() > 0) LightAppColors.green else LightAppColors.red

        return TableCell.TwoLineCell(
            row = row,
            column = column,
            topText = topValue,
            topColor = topColor,
            bottomText = bottomValue,
            bottomColor = bottomColor
        )
    }

    companion object {
        private val VALUE_RANGE = -100_000..100_000

        private val STOCK_SYMBOLS = listOf(
            "AAPL", "GOOG", "MSFT", "AMZN", "TSLA",
            "META", "NVDA", "NFLX", "AMD", "INTC",
            "ORCL", "CSCO", "ADBE", "CRM", "PYPL",
            "AVGO", "TXN", "QCOM", "IBM", "SNOW",
            "NOW", "SHOP", "SQ", "ZM", "UBER",
            "LYFT", "TWLO", "NET", "DDOG", "MDB",
            "COIN", "RBLX", "U", "PLTR", "DASH",
            "ABNB", "DOCU", "ZS", "CRWD", "OKTA",
            "TEAM", "WDAY", "VEEV", "SPLK", "PANW",
            "FTNT", "ZI", "MNDY", "S", "BILL"
        )
    }
}