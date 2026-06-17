package com.aivanovski.playground.android.presentation.lazyTableLayout.model

import androidx.compose.runtime.Composable

typealias ItemContent = @Composable () -> Unit

data class LazyTableItemContent(
    val item: TableItem,
    val content: ItemContent
)
