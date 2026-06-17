package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

@Stable
class LazyTableState {

    private val _offsetState = mutableStateOf(IntOffset(0, 0))
    val offsetState = _offsetState

    private var viewportSize = IntSize.Zero
    private var contentSize = IntSize.Zero

    fun onDrag(offset: IntOffset) {
        _offsetState.value = IntOffset(
            x = (_offsetState.value.x - offset.x).coerceIn(0, getMaxOffsetX()),
            y = (_offsetState.value.y - offset.y).coerceIn(0, getMaxOffsetY())
        )
    }

    fun updateBounds(
        viewportSize: IntSize,
        contentSize: IntSize
    ) {
        this.viewportSize = viewportSize
        this.contentSize = contentSize

        _offsetState.value = IntOffset(
            x = _offsetState.value.x.coerceIn(0, getMaxOffsetX()),
            y = _offsetState.value.y.coerceIn(0, getMaxOffsetY())
        )
    }

    fun getVisibleRowRange(
        rowCount: Int,
        cellHeightPx: Int,
        beyondBoundsItemCount: Int = 1
    ): IntRange {
        return getVisibleRange(
            offset = offsetState.value.y,
            viewportSize = viewportSize.height,
            itemSize = cellHeightPx,
            itemCount = rowCount,
            beyondBoundsItemCount = beyondBoundsItemCount
        )
    }

    fun getVisibleColumnRange(
        columnCount: Int,
        cellWidthPx: Int,
        beyondBoundsItemCount: Int = 1
    ): IntRange {
        return getVisibleRange(
            offset = offsetState.value.x,
            viewportSize = viewportSize.width,
            itemSize = cellWidthPx,
            itemCount = columnCount,
            beyondBoundsItemCount = beyondBoundsItemCount
        )
    }

    private fun getMaxOffsetX(): Int = (contentSize.width - viewportSize.width).coerceAtLeast(0)

    private fun getMaxOffsetY(): Int = (contentSize.height - viewportSize.height).coerceAtLeast(0)

    private fun getVisibleRange(
        offset: Int,
        viewportSize: Int,
        itemSize: Int,
        itemCount: Int,
        beyondBoundsItemCount: Int
    ): IntRange {
        if (itemCount == 0 || itemSize <= 0 || viewportSize <= 0) {
            return 1..0
        }

        val startIndex = ((offset / itemSize) - beyondBoundsItemCount)
            .coerceAtLeast(0)
        val endIndex = (((offset + viewportSize - 1) / itemSize) + beyondBoundsItemCount)
            .coerceAtMost(itemCount - 1)

        return startIndex..endIndex
    }
}
