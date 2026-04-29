package com.aivanovski.playground.android.presentation.quoteTable.table

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aivanovski.playground.android.presentation.quoteTable.CellHeight
import kotlinx.coroutines.launch

@Composable
fun SimpleComposeQuoteTableUi(
    table: SimpleComposeQuoteTable
) {
    val frame by table.frame

    val items = table.items
    val height = CellHeight
    val config = table.config

    val scrollStates = remember {
        // table.items.indices.map { rememberLazyListState() }
        table.items.indices.map { LazyListState() }
    }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollableState { delta ->
        // scrollStates.first().scroll {
        //
        // }
        scope.launch {
            scrollStates.forEach { scrollState ->
                scrollState.scrollBy(-delta)
            }
        }

        delta
    }

    LazyColumn(
        modifier = Modifier.scrollable(
            state = scrollState,
            orientation = Orientation.Horizontal,
            flingBehavior = ScrollableDefaults.flingBehavior()
        )
    ) {
        itemsIndexed(scrollStates) { index, state ->
            LazyRow(
                state = state,
                userScrollEnabled = false
            ) {
                items(items[index]) { cell ->
                    Box(
                        modifier = Modifier.width(
                            width = config.columnWidths[cell.column]
                        )
                    ) {
                        RenderTableCell(cell, height)
                    }
                }
            }
        }

    }

    // LazyColumn(
    //     modifier = Modifier.fillMaxSize()
    // ) {
    //     items(items) { row ->
    //         LazyRow(
    //             state = sharedState,
    //             modifier = Modifier.fillMaxWidth()
    //         ) {
    //             items(row) { cell ->
    //                 RenderTableCell(cell, height)
    //             }
    //         }
    //     }
    // }
}