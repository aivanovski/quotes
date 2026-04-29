package com.aivanovski.playground.android.presentation.core.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/**
 * A custom layout that splits all available horizontal space into equal-sized cells
 * based on the number of children provided, and places each child in its own cell
 * horizontally (similar to Row but with equal cell widths).
 *
 * @param modifier The modifier to be applied to the layout
 * @param content The composable content, where each child will be placed in an equal-width cell
 */
@Composable
fun EqualCellsRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables: List<Measurable>, constraints: Constraints ->
        val childCount = measurables.size

        if (childCount == 0) {
            // No children, return zero size
            layout(0, 0) {}
        } else if (constraints.maxWidth == Constraints.Infinity) {
            // If width is unconstrained, measure children without width constraints
            // and use their natural widths
            val placeables = measurables.map { it.measure(constraints) }
            val totalWidth = placeables.sumOf { it.width }
            val height = placeables.maxOfOrNull { it.height } ?: 0

            layout(width = totalWidth, height = height) {
                var xPosition = 0
                placeables.forEach { placeable ->
                    placeable.placeRelative(x = xPosition, y = 0)
                    xPosition += placeable.width
                }
            }
        } else {
            // Calculate equal cell width based on available horizontal space
            val cellWidth = constraints.maxWidth / childCount

            // Measure all children with the cell width constraint
            val placeables = measurables.map { measurable ->
                measurable.measure(
                    constraints.copy(
                        minWidth = cellWidth,
                        maxWidth = cellWidth
                    )
                )
            }

            // Find the maximum height among children
            val height = placeables.maxOfOrNull { it.height } ?: 0

            // Place children in their respective cells
            layout(
                width = constraints.maxWidth,
                height = height
            ) {
                var xPosition = 0
                placeables.forEach { placeable ->
                    placeable.placeRelative(
                        x = xPosition,
                        y = 0
                    )
                    xPosition += cellWidth
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EqualCellsRowPreview() {
    EqualCellsRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Cell 1", color = Color.Black)
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Cell 2", color = Color.Black)
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("Cell 3", color = Color.Black)
        }
    }
}

