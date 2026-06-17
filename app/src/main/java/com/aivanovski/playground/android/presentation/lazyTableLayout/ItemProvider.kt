package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.layout.LazyLayoutItemProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.LazyTableItemContent

@Composable
fun rememberItemProvider(content: LazyTableLayoutScope.() -> Unit): ItemProvider {
    val scopeState = remember { mutableStateOf(content) }
        .apply {
            value = content
        }

    return remember {
        ItemProvider(
            derivedStateOf {
                val layoutScope = LazyTableLayoutScopeImpl()
                    .apply(scopeState.value)

                layoutScope.items
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
class ItemProvider(
    private val state: State<List<LazyTableItemContent>>
) : LazyLayoutItemProvider {

    override val itemCount: Int
        get() = state.value.size

    @Composable
    override fun Item(
        index: Int,
        key: Any
    ) {
        val item = state.value.getOrNull(index)
        item?.content?.invoke()
    }

    fun getItemIndexesInViewPort(
        rowRange: IntRange,
        columnRange: IntRange
    ): List<Int> {
        val indexes = mutableListOf<Int>()

        state.value.forEachIndexed { index, item ->
            if (item.item.row in rowRange && item.item.column in columnRange) {
                indexes.add(index)
            }
        }

        return indexes
    }

    fun getItem(index: Int) = state.value.getOrNull(index)?.item

    fun getRowCount(): Int = state.value.maxOfOrNull { it.item.row + 1 } ?: 0

    fun getColumnCount(): Int = state.value.maxOfOrNull { it.item.column + 1 } ?: 0
}
