package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aivanovski.playground.android.presentation.core.theme.AppTheme
import com.aivanovski.playground.android.presentation.core.theme.LightTheme
import com.aivanovski.playground.android.presentation.core.theme.ThemedPreview
import com.aivanovski.playground.android.presentation.quoteTable.CellHeight
import com.aivanovski.playground.android.presentation.quoteTable.CellWidth
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell.AggregatedTableCell
import com.aivanovski.playground.android.presentation.quoteTable.model.TextAlignment
import com.aivanovski.playground.android.presentation.quoteTable.toComposeAlignment
import eu.wewox.lazytable.LazyTable
import eu.wewox.lazytable.LazyTableItem
import eu.wewox.lazytable.lazyTableDimensions

@Composable
fun ComposeQuoteTable(
    table: ComposeQuoteTable
) {
    LazyTable(
        // pinConfiguration = lazyTablePinConfiguration(columns = 1, rows = 1),
        dimensions = lazyTableDimensions(
            columnSize = { aggregatedColumnIndex ->
                table.calculateAggregatedColumnWidth(aggregatedColumnIndex)
            },
            rowSize = { CellHeight }
        ),
        modifier = Modifier
            .fillMaxSize()
    ) {
        items(
            items = table.items,
            layoutInfo = { item ->
                LazyTableItem(
                    column = item.value.column,
                    row = item.value.row,
                )
            }
        ) { item ->
            val cell by item

            RenderAggregatedTableCell(
                config = table.config,
                data = cell,
                height = CellHeight
            )
        }
    }
}

@Composable
private fun RenderAggregatedTableCell(
    config: TableConfig,
    data: AggregatedTableCell,
    height: Dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        data.cells.forEach { cell ->
            Box(
                modifier = Modifier
                    .width(width = config.columnWidths[cell.column])
            ) {
                RenderTableCell(cell, height)
            }
        }
    }
}

@Composable
fun RenderTableCell(
    data: TableCell,
    height: Dp
) {
    when (data) {
        is TableCell.EmptyCell -> EmptyCell(height)
        is TableCell.TitleCell -> TitleCell(data, height)
        is TableCell.TwoLineCell -> TwoLineCell(data, height)
        is TableCell.AggregatedTableCell -> {}
    }
}

@Composable
private fun EmptyCell(
    height: Dp
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = height)
            .drawBehind(onDraw = {
                val strokeWidth = 1.dp.toPx()
                drawRect(
                    color = Color.LightGray,
                    topLeft = Offset.Zero,
                    size = size,
                    style = Stroke(width = strokeWidth)
                )
            })
    )
}

@Composable
private fun TitleCell(
    data: TableCell.TitleCell,
    height: Dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(AppTheme.theme.colors.background)
            .fillMaxWidth()
            .height(height = height)
            .drawBehind(onDraw = {
                val strokeWidth = 1.dp.toPx()
                drawRect(
                    color = Color.LightGray,
                    topLeft = Offset.Zero,
                    size = size,
                    style = Stroke(width = strokeWidth)
                )
            })
    ) {
        val modifier = if (data.alignment == TextAlignment.START) {
            Modifier
                .fillMaxWidth()
                .padding(start = 4.dp)
        } else {
            Modifier.fillMaxWidth()
        }

        Text(
            text = data.title,
            textAlign = data.alignment.toComposeAlignment(),
            fontSize = 14.sp,
            modifier = modifier
        )
    }
}

@Composable
private fun TwoLineCell(
    data: TableCell.TwoLineCell,
    height: Dp
) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(height = height)
            .drawBehind(onDraw = {
                val strokeWidth = 1.dp.toPx()
                drawRect(
                    color = Color.LightGray,
                    topLeft = Offset.Zero,
                    size = size,
                    style = Stroke(width = strokeWidth)
                )
            })
    ) {
        Text(
            text = data.topText,
            color = data.topColor,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = data.bottomText,
            color = data.bottomColor,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun CellsPreview() {
    ThemedPreview(LightTheme) {
        Column(
            modifier = Modifier.width(width = CellWidth)
        ) {
            TwoLineCell(
                data = newTwoLineCell(),
                height = CellHeight
            )

            TitleCell(
                data = newInstrumentTitleCell(),
                height = CellHeight
            )

            TitleCell(
                data = newColumnTitleCell(),
                height = CellHeight
            )

            EmptyCell(
                height = CellHeight
            )
        }
    }
}

private fun newTwoLineCell() =
    TableCell.TwoLineCell(
        row = 0,
        column = 0,
        topText = "123",
        topColor = LightTheme.colors.green,
        bottomText = "456",
        bottomColor = LightTheme.colors.red
    )

private fun newInstrumentTitleCell() =
    TableCell.TitleCell(
        row = 0,
        column = 0,
        title = "AAPL",
        alignment = TextAlignment.START
    )

private fun newColumnTitleCell() =
    TableCell.TitleCell(
        row = 0,
        column = 0,
        title = "Column 1",
        alignment = TextAlignment.CENTER
    )

private fun newEmptyCell() =
    TableCell.EmptyCell(
        row = 0,
        column = 0
    )