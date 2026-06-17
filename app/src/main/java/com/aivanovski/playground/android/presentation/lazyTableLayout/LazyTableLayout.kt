package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.layout.LazyLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aivanovski.playground.android.presentation.core.theme.AppTheme
import com.aivanovski.playground.android.presentation.core.theme.LightTheme
import com.aivanovski.playground.android.presentation.core.theme.ThemedScreenPreview
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.TableItem
import com.aivanovski.playground.android.presentation.quoteTable.model.TableCell
import com.aivanovski.playground.android.presentation.quoteTable.table.RenderTableCell

val CellWidth = 82.dp
val CellHeight = 48.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LazyTableLayout(
    modifier: Modifier = Modifier,
    state: LazyTableState,
    cellWidth: Dp = CellWidth,
    cellHeight: Dp = CellHeight,
    content: LazyTableLayoutScope.() -> Unit
) {
    val itemProvider = rememberItemProvider(content)

    LazyLayout(
        itemProvider = { itemProvider },
        modifier = modifier
            .clipToBounds()
            .lazyTablePointerInput(state)
    ) { constraints ->
        val cellWidthPx = cellWidth.roundToPx()
        val cellHeightPx = cellHeight.roundToPx()
        val rowCount = itemProvider.getRowCount()
        val columnCount = itemProvider.getColumnCount()
        val contentSize = IntSize(
            width = columnCount * cellWidthPx,
            height = rowCount * cellHeightPx
        )
        val layoutSize = IntSize(
            width = contentSize.width.coerceIn(constraints.minWidth, constraints.maxWidth),
            height = contentSize.height.coerceIn(constraints.minHeight, constraints.maxHeight)
        )

        state.updateBounds(
            viewportSize = layoutSize,
            contentSize = contentSize
        )

        val rowRange = state.getVisibleRowRange(
            rowCount = rowCount,
            cellHeightPx = cellHeightPx
        )
        val columnRange = state.getVisibleColumnRange(
            columnCount = columnCount,
            cellWidthPx = cellWidthPx
        )
        val visibleIndexes = itemProvider.getItemIndexesInViewPort(
            rowRange = rowRange,
            columnRange = columnRange
        )
        val placeables = visibleIndexes.associateWith {
            measure(
                index = it,
                constraints = Constraints.fixed(
                    width = cellWidthPx,
                    height = cellHeightPx
                )
            )
        }

        layout(layoutSize.width, layoutSize.height) {
            placeables.forEach { (index, itemPlaceables) ->
                val item = itemProvider.getItem(index) ?: return@forEach
                placeItem(
                    placeables = itemPlaceables,
                    item = item,
                    state = state,
                    cellWidthPx = cellWidthPx,
                    cellHeightPx = cellHeightPx
                )
            }
        }
    }
}

private fun Modifier.lazyTablePointerInput(state: LazyTableState): Modifier {
    return pointerInput(state) {
        detectDragGestures { change, dragAmount ->
            change.consume()
            state.onDrag(
                IntOffset(
                    x = dragAmount.x.toInt(),
                    y = dragAmount.y.toInt()
                )
            )
        }
    }
}

private fun Placeable.PlacementScope.placeItem(
    placeables: List<Placeable>,
    item: TableItem,
    state: LazyTableState,
    cellWidthPx: Int,
    cellHeightPx: Int
) {
    val x = (item.column * cellWidthPx) - state.offsetState.value.x
    val y = (item.row * cellHeightPx) - state.offsetState.value.y

    placeables.forEach { placeable ->
        placeable.placeRelative(x = x, y = y)
    }
}

@Preview
@Composable
fun LazyTableLayoutPreview() {
    ThemedScreenPreview(LightTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            val state = remember { LazyTableState() }

            LazyTableLayout(
                state = state
            ) {
                items(
                    items = List(100) { index ->
                        TableItem(
                            row = index / 10,
                            column = index % 10
                        )
                    }
                ) { item ->
                    RenderTableCell(
                        data = TableCell.TwoLineCell(
                            row = item.row,
                            column = item.column,
                            topText = "123.456",
                            topColor = AppTheme.theme.colors.green,
                            bottomText = "1.789",
                            bottomColor = AppTheme.theme.colors.red
                        ),
                        height = CellHeight
                    )
                }
            }
        }
    }
}