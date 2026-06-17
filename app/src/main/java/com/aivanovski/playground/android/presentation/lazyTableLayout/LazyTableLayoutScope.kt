package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.runtime.Composable
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.LazyTableItemContent
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.TableItem

interface LazyTableLayoutScope {
    fun items(
        items: List<TableItem>,
        content: @Composable (TableItem) -> Unit
    )

    fun <T> items(
        items: List<T>,
        layout: (T) -> TableItem,
        content: @Composable (T) -> Unit
    )
}

class LazyTableLayoutScopeImpl : LazyTableLayoutScope {

    private val _items = mutableListOf<LazyTableItemContent>()
    val items: List<LazyTableItemContent> = _items

    override fun items(
        items: List<TableItem>,
        content: @Composable (TableItem) -> Unit
    ) {
        items.forEach { item ->
            _items.add(
                LazyTableItemContent(
                    item = item,
                    content = { content(item) }
                )
            )
        }
    }

    override fun <T> items(
        items: List<T>,
        layout: (T) -> TableItem,
        content: @Composable (T) -> Unit
    ) {
        items.forEach { item ->
            _items.add(
                LazyTableItemContent(
                    item = layout(item),
                    content = { content(item) }
                )
            )
        }
    }
}
