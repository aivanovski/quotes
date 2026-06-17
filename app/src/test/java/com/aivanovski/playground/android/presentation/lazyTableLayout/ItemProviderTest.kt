package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.runtime.mutableStateOf
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.LazyTableItemContent
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.TableItem
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ItemProviderTest {

    @Test
    fun getItemIndexesInViewPort_returnsOnlyItemsInsideVisibleTableWindow() {
        val provider = ItemProvider(
            state = mutableStateOf(
                listOf(
                    newItem(row = 0, column = 0),
                    newItem(row = 0, column = 2),
                    newItem(row = 1, column = 1),
                    newItem(row = 2, column = 2),
                )
            )
        )

        val indexes = provider.getItemIndexesInViewPort(
            rowRange = 0..1,
            columnRange = 0..1
        )

        assertThat(indexes).containsExactly(0, 2).inOrder()
    }

    private fun newItem(
        row: Int,
        column: Int
    ) = LazyTableItemContent(
        item = TableItem(row = row, column = column),
        content = {}
    )
}
