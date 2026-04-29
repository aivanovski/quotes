package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.runtime.Composable
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.ItemContent
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.LazyTableItemContent
import com.aivanovski.playground.android.presentation.lazyTableLayout.model.TableItem

interface LazyTableLayoutScope {
    fun items(
        items: List<TableItem>,
        content: @Composable (TableItem) -> Unit
    )
}

class LazyTableLayoutScopeImpl : LazyTableLayoutScope {

    private val _items = mutableListOf<LazyTableItemContent>()
    val items: List<LazyTableItemContent> = _items

    override fun items(
        items: List<TableItem>,
        itemContent: ItemContent
    ) {
        items.forEach { item ->
            _items.add(LazyTableItemContent(item, itemContent))
        }
    }
}