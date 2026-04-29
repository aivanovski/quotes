package com.aivanovski.playground.android.presentation.quoteTable.table

import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import com.aivanovski.playground.android.presentation.core.theme.AppTheme
import com.aivanovski.playground.android.presentation.core.theme.LightTheme
import com.aivanovski.playground.android.presentation.core.theme.ThemedPreview
import com.aivanovski.playground.android.presentation.quoteTable.CellHeight
import com.aivanovski.playground.android.presentation.quoteTable.CellWidth
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell
import com.aivanovski.playground.android.presentation.quoteTable.model.TextAlignment
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import timber.log.Timber

private fun DrawScope.calculateColumnToOffsetMap(config: TableConfig): Map<Int, Float> {
    val columnToWidthMap = mutableMapOf<Int, Float>()
    if (config.columnWidths.isEmpty()) return columnToWidthMap

    var aggregatedWidth = 0f
    for ((index, width) in config.columnWidths.withIndex()) {
        val widthInPx = width.toPx()
        columnToWidthMap[index] = aggregatedWidth
        aggregatedWidth += widthInPx
    }

    return columnToWidthMap
}

@Composable
fun CanvasQuoteTable(
    table: CanvasQuoteTable
) {
    // frame is bumped every time data is patched; read it to trigger recomposition
    val frame by table.frame
    val textMeasurer = rememberTextMeasurer()

    // var offset by remember { mutableStateOf(Offset.Zero) }

    val backgroundColor = AppTheme.theme.colors.background

    val scope = rememberCoroutineScope()

    // val offsetX = remember { Animatable(0f) }
    // val offsetY = remember { Animatable(0f) }

    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    var canvasWidth = 0.dp
    for (w in table.config.columnWidths) {
        canvasWidth += w
    }
    val canvasHeight = table.config.rows * CellHeight

    Timber.d("canvasWidth=$canvasWidth, canvasHeight=$canvasHeight")

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .size(width = canvasWidth, height = canvasHeight)
            .clipToBounds()
            .onSizeChanged { viewportSize = it }
            .horizontalScroll(horizontalScroll)
            .verticalScroll(verticalScroll)
    ) {
        Canvas(
            modifier = Modifier
                .size(width = canvasWidth, height = canvasHeight)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { tapOffset ->
                            // val clicked = circles.firstOrNull { circle ->
                            //     val distance = (tapOffset - circle.center).getDistance()
                            //     distance <= circle.radius
                            // }
                            // if (clicked != null) {
                            // }
                            Timber.d("Clicked: $tapOffset")
                        }
                    )
                }
        ) {
            frame

            val columnToOffsetMap = calculateColumnToOffsetMap(table.config)

            val offsetX = horizontalScroll.value
            val offsetY = verticalScroll.value
            // val offset = Offset(offsetX.toFloat(), offsetY.toFloat())

            val visibleRect = Rect(
                offsetX,
                offsetY,
                offsetX + viewportSize.width,
                offsetY + viewportSize.height
            )

            Timber.d("offsetX=$offsetX, offsetY=$offsetY, size=$size, canvas=[$canvasWidth,$canvasHeight], visibleRect=$visibleRect")
            Timber.d("columnOffsets=$columnToOffsetMap")

            val cellHeight = CellHeight.toPx().toInt()
            // val cellWidth =

            // Timber.d()

            // translate(left = -offsetX.toFloat(), top = -offsetY.toFloat()) {
            // Base background
            drawRect(
                color = backgroundColor,
                size = size
            )

            val startColumn = calculateStartColumn(offsetX, columnToOffsetMap, table.config)
            val endColumn = calculateEndColumn(
                offsetX = offsetX,
                viewPortWidth = viewportSize.width,
                columnToOffsetMap = columnToOffsetMap,
                config = table.config
            )

            val startRow = calculateStartRow(offsetY, cellHeight)
            val endRow = calculateEndRow(offsetY, viewportSize.height, cellHeight, table.config)

            // // Corner cell (row 0, column 0)
            // drawCell(
            //     data = table.items[0],
            //     origin = Offset.Zero,
            //     size = Size(pinnedWidth, pinnedHeight),
            //     textMeasurer = textMeasurer,
            //     scale = scale,
            //     isPinned = true,
            //     backgroundColor = backgroundColor
            // )
            //
            // Pinned header row (row = 0, columns >= 1)
            // val cellW = CellWidth.toPx()

            // // Pinned header column (column = 0, rows >= 1)
            // val headerColumnOffsetY = offset.y + pinnedHeight
            // val headerStartRow = max(
            //     1,
            //     floor(-headerColumnOffsetY / scaledCellHeight).toInt()
            // )
            // val headerEndRow = min(
            //     table.rows - 1,
            //     ceil((size.height - headerColumnOffsetY) / scaledCellHeight).toInt()
            // )
            //
            // if (headerStartRow <= headerEndRow) {
            //     for (row in headerStartRow..headerEndRow) {
            //         val cell = table.items[row * table.columns]
            //         val y = pinnedHeight + offset.y + (row - 1) * scaledCellHeight
            //
            //         drawCell(
            //             data = cell,
            //             origin = Offset(x = 0f, y = y),
            //             size = Size(pinnedWidth, scaledCellHeight),
            //             textMeasurer = textMeasurer,
            //             scale = scale,
            //             isPinned = true,
            //             backgroundColor = backgroundColor
            //         )
            //     }
            // }

            Timber.d("visible: columns=[$startColumn:$endColumn] rows=[$startRow:$endRow]")

            if (startRow <= endRow && startColumn <= endColumn) {
                for (row in startRow..endRow) {
                    val y = (row * cellHeight).toFloat()

                    for (column in startColumn..endColumn) {
                        val cellWidth = table.config.columnWidths[column].toPx().toInt()
                        val x = columnToOffsetMap.getOrDefault(column, 0f)
                        val cell = table.items[row * table.config.columns + column]

                        drawCell(
                            data = cell,
                            offset = Offset(x = x, y = y),
                            size = Size(cellWidth.toFloat(), cellHeight.toFloat()),
                            textMeasurer = textMeasurer,
                            isPinned = false,
                            backgroundColor = backgroundColor
                        )
                    }
                }
            }

            // Top headers
            val headerStartRow = 0
            val headerStartColumn = startColumn
            val headerEndColumn = endColumn

            if (headerStartColumn <= headerEndColumn) {
                Timber.d("headerColumns=[$headerStartColumn:$headerEndColumn]")
                for (column in headerStartColumn..headerEndColumn) {
                    val cellWidth = table.config.columnWidths[column].toPx()
                    val x = columnToOffsetMap.getOrDefault(column, 0f)
                    val cell = table.items[column]

                    drawCell(
                        data = cell,
                        offset = Offset(x = x, y = offsetY.toFloat()),
                        size = Size(cellWidth, cellHeight.toFloat()),
                        textMeasurer = textMeasurer,
                        isPinned = false,
                        backgroundColor = backgroundColor
                    )
                }
            }
            // }
        }
    }
}

private fun DrawScope.calculateStartRow(
    offsetY: Int,
    cellHeight: Int
): Int {
    val startRow = max(
        0,
        floor(offsetY / cellHeight.toFloat()).toInt()
    )

    return startRow
}

private fun DrawScope.calculateEndRow(
    offsetY: Int,
    viewportHeight: Int,
    cellHeight: Int,
    config: TableConfig
): Int {
    val endRow = min(
        config.rows - 1,
        ceil((viewportHeight + offsetY) / cellHeight.toFloat()).toInt()
    )

    return endRow
}

private fun DrawScope.calculateStartColumn(
    offsetX: Int,
    columnToOffsetMap: Map<Int, Float>,
    config: TableConfig
): Int {
    if (offsetX == 0) return 0

    var columnIndex = 0
    val offset = offsetX.toFloat()
    while (offset > columnToOffsetMap.getOrDefault(columnIndex, 0f)
        && columnIndex < config.columns
    ) {
        columnIndex++
    }

    return (columnIndex - 1).coerceIn(0, config.columns - 1)
}

private fun DrawScope.calculateEndColumn(
    offsetX: Int,
    viewPortWidth: Int,
    columnToOffsetMap: Map<Int, Float>,
    config: TableConfig
): Int {
    var columnIndex = 0
    val offset = (offsetX + viewPortWidth).toFloat()
    while (offset > columnToOffsetMap.getOrDefault(columnIndex, 0f)
        && columnIndex < config.columns
    ) {
        columnIndex++
    }

    return (columnIndex + 1).coerceIn(0, config.columns - 1)
}

private fun DrawScope.drawCell(
    data: TableCell,
    offset: Offset,
    size: Size,
    textMeasurer: TextMeasurer,
    isPinned: Boolean,
    backgroundColor: Color
) {
    val strokeWidth = 1.dp.toPx()

    drawRect(
        color = backgroundColor,
        topLeft = offset,
        size = size
    )

    when (data) {
        is TableCell.EmptyCell -> {
            // Only draw the border for an empty cell
        }

        is TableCell.TitleCell -> {
            drawTitleCell(
                data = data,
                offset = offset,
                size = size,
                textMeasurer = textMeasurer
            )
        }

        is TableCell.TwoLineCell -> {
            drawTwoLineCell(
                data = data,
                offset = offset,
                size = size,
                textMeasurer = textMeasurer,
            )
        }

        is TableCell.AggregatedTableCell -> {
        }
    }

    drawRect(
        color = Color.LightGray,
        topLeft = offset,
        size = size,
        style = Stroke(width = strokeWidth)
    )
}

private fun DrawScope.drawTitleCell(
    data: TableCell.TitleCell,
    offset: Offset,
    size: Size,
    textMeasurer: TextMeasurer
) {
    val paddingStart = 4.dp.toPx()
    val style = TextStyle(
        color = Color.Black,
        fontSize = 14.sp
    )

    val textLayout = textMeasurer.measure(
        text = data.title,
        style = style,
        maxLines = 1
    )

    val textX = when (data.alignment) {
        TextAlignment.CENTER -> offset.x + (size.width - textLayout.size.width) / 2
        TextAlignment.START -> offset.x + paddingStart
    }
    val textY = offset.y + (size.height - textLayout.size.height) / 2

    drawText(
        textLayoutResult = textLayout,
        topLeft = Offset(x = textX, y = textY)
    )
}

private fun DrawScope.drawTwoLineCell(
    data: TableCell.TwoLineCell,
    offset: Offset,
    size: Size,
    textMeasurer: TextMeasurer
) {
    val textStyle = TextStyle(
        fontSize = 14.sp
    )

    val topLayout = textMeasurer.measure(
        text = data.topText,
        style = textStyle.copy(color = data.topColor),
        maxLines = 1
    )
    val bottomLayout = textMeasurer.measure(
        text = data.bottomText,
        style = textStyle.copy(color = data.bottomColor),
        maxLines = 1
    )

    val centerX = offset.x + (size.width - topLayout.size.width) / 2
    val topY = offset.y + size.height / 2 - topLayout.size.height
    val bottomX = offset.x + (size.width - bottomLayout.size.width) / 2
    val bottomY = offset.y + size.height / 2

    drawText(
        textLayoutResult = topLayout,
        topLeft = Offset(x = centerX, y = topY)
    )

    drawText(
        textLayoutResult = bottomLayout,
        topLeft = Offset(x = bottomX, y = bottomY)
    )
}

@Preview
@Composable
fun CanvasQuoteTablePreview() {
    val table = CanvasQuoteTable(
        config = TableConfig(
            rows = 10,
            columns = 20,
            columnWidths = List(10, init = { CellWidth }),
            rowHeight = CellHeight,
            hasAggregatedCells = false,
            cellCountInAggregatedCell = 1
        )
    ).apply {
        patchData(
            listOf(
                TableCell.TitleCell(
                    row = 0,
                    column = 0,
                    title = "Symbol",
                    alignment = TextAlignment.START
                ),
                TableCell.TitleCell(
                    row = 0,
                    column = 1,
                    title = "Column 1",
                    alignment = TextAlignment.CENTER
                ),
                TableCell.TitleCell(
                    row = 1,
                    column = 0,
                    title = "AAPL",
                    alignment = TextAlignment.START
                ),
                TableCell.TwoLineCell(
                    row = 1,
                    column = 1,
                    topText = "1.23",
                    topColor = LightTheme.colors.green,
                    bottomText = "-0.45",
                    bottomColor = LightTheme.colors.red
                )
            )
        )
    }

    ThemedPreview(LightTheme) {
        CanvasQuoteTable(table = table)
    }
}