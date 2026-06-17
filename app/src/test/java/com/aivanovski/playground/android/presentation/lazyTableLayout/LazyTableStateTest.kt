package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LazyTableStateTest {

    @Test
    fun onDrag_clampsOffsetToTableBounds() {
        val state = LazyTableState()

        state.updateBounds(
            viewportSize = IntSize(width = 200, height = 120),
            contentSize = IntSize(width = 400, height = 300)
        )

        state.onDrag(IntOffset(x = -500, y = -500))

        assertThat(state.offsetState.value).isEqualTo(IntOffset(x = 200, y = 180))
    }

    @Test
    fun onDrag_clampsOffsetToZero() {
        val state = LazyTableState()

        state.updateBounds(
            viewportSize = IntSize(width = 200, height = 120),
            contentSize = IntSize(width = 400, height = 300)
        )

        state.onDrag(IntOffset(x = 50, y = 50))

        assertThat(state.offsetState.value).isEqualTo(IntOffset.Zero)
    }
}
