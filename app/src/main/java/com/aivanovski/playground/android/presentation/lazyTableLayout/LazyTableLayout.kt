package com.aivanovski.playground.android.presentation.lazyTableLayout

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.layout.LazyLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

val CellWidth = 82.dp
val CellHeight = 48.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LazyTableLayout(
    modifier: Modifier = Modifier,
    state: LazyTableState,
    content: LazyTableLayoutScope.() -> Unit
) {
    val itemProvider = rememberItemProvider(content)

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    LazyLayout(
        itemProvider = { itemProvider },
        modifier = modifier
            .onSizeChanged { viewportSize = it }
    ) { constraints ->

        layout(constraints.maxWidth, constraints.maxHeight) {

        }
    }
}