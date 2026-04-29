package com.aivanovski.playground.android.presentation.composeBasics

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aivanovski.playground.android.presentation.core.theme.LightTheme
import com.aivanovski.playground.android.presentation.core.theme.ThemedScreenPreview
import kotlinx.coroutines.launch

@Composable
fun ComposeBasicsScreen() {
    Scaffold(
    ) { paddings ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddings.calculateTopPadding(),
                    bottom = paddings.calculateBottomPadding()
                )
        ) {
            SyncedScrollRows()
            // SynchronizedScrollLazyColumns()
            // CustomComposable {
            //     Text("123")
            //     Text("456")
            //     Text("789")
            // }
        }
    }
}

@Composable
private fun CustomComposable(
    content: @Composable () -> Unit
) {
    Layout(
        modifier = Modifier,
        content = content
    ) { measurables, constraints ->
        // Don't constrain child views further, measure them with given constraints
        // List of measured children
        val placeables = measurables.map { measurable ->
            // Measure each children
            measurable.measure(constraints)
        }

        // Set the size of the layout as big as it can
        layout(constraints.maxWidth, constraints.maxHeight) {
            // Track the y co-ord we have placed children up to
            var yPosition = 0

            // Place children in the parent layout
            placeables.forEach { placeable ->
                // Position item on the screen
                placeable.placeRelative(x = 0, y = yPosition)

                // Record the y co-ord placed up to
                yPosition += placeable.height
            }
        }
    }
}

@Composable
fun SyncedScrollRows() {
    // val firstRowState = rememberLazyListState() // State for the first Row, X
    // val secondRowState = rememberLazyListState() // State for the second Row, Y

    val states = (0..35).map { rememberLazyListState() }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollableState { delta ->
        scope.launch {
            states.forEach { it.scrollBy(-delta) }
            // firstRowState.scrollBy(-delta)
            // secondRowState.scrollBy(-delta)
        }
        delta
    }

    val items = (0..100).map { "Item $it" }

    LazyColumn(
        modifier = Modifier.scrollable(
            state = scrollState,
            orientation = Orientation.Horizontal,
            flingBehavior = ScrollableDefaults.flingBehavior()
        )
    ) {
        items(states) { state ->
            LazyRow(
                state = state,
                userScrollEnabled = false
            ) {
                items(items) {
                    Text(text = it, modifier = Modifier.padding(16.dp))
                }
            }
        }
        // states.forEach { state ->
        // }

        //
        // LazyRow(
        //     state = secondRowState,
        //     userScrollEnabled = false
        // ) {
        //     items(items) {
        //         Text(text = it, modifier = Modifier.padding(16.dp))
        //         // Timber.d("Create item: $it")
        //     }
        // }
    }
}

@Composable
fun SynchronizedScrollLazyColumns() {
    val leftListState = rememberLazyListState()
    val rightListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    fun syncScroll(leading: LazyListState, following: LazyListState) {
        coroutineScope.launch {
            val scrollPosition = leading.firstVisibleItemScrollOffset
            following.scrollToItem(
                index = leading.firstVisibleItemIndex,
                scrollOffset = scrollPosition
            )
        }
    }

    // Observe scroll changes in the LEFT column
    LaunchedEffect(
        leftListState.firstVisibleItemIndex,
        leftListState.firstVisibleItemScrollOffset
    ) {
        syncScroll(leftListState, rightListState)
    }

    // Observe scroll changes in the RIGHT column
    LaunchedEffect(
        rightListState.firstVisibleItemIndex,
        rightListState.firstVisibleItemScrollOffset
    ) {
        syncScroll(rightListState, leftListState)
    }
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Left Column (Leading Column)
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            state = leftListState
        ) {
            items(20) { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Text(
                        text = "Left Item $index",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right Column (Following Column)
        LazyColumn(
            modifier = Modifier
                .weight(1f),
            state = rightListState
        ) {
            items(20) { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Text(
                        text = "Right Item $index",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun ComposeBasicsScreenPreview() {
    ThemedScreenPreview(LightTheme) {
        ComposeBasicsScreen()
    }
}