package com.aivanovski.playground.android.presentation.quoteTable.dialogs.configDialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aivanovski.playground.android.presentation.core.theme.LightTheme
import com.aivanovski.playground.android.presentation.core.theme.ThemedScreenPreview
import com.aivanovski.playground.android.presentation.quoteTable.model.RendererType

@Composable
fun ConfigDialog(
    state: ConfigDialogState,
    onDismiss: () -> Unit,
    onConfigChanged: (config: ConfigDialogState) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(32.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Update rate(${state.updateRateInMs} ms)"
                )

                Slider(
                    value = state.updateRateInMs.toFloat(),
                    onValueChange = {
                        onConfigChanged.invoke(
                            state.copy(
                                updateRateInMs = it.toInt()
                            )
                        )
                    },
                    valueRange = 100f..2000f
                )

                Text(
                    text = "Max change count(${state.maxNumberOfChangedCells} cells)"
                )

                Slider(
                    value = state.maxNumberOfChangedCells.toFloat(),
                    onValueChange = {
                        onConfigChanged.invoke(
                            state.copy(
                                maxNumberOfChangedCells = it.toInt()
                            )
                        )
                    },
                    valueRange = 10f..10000f
                )

                if (state.rendererType == RendererType.COMPOSE_TABLE) {
                    Text(text = "Aggregate cells(${state.cellCountInAggregatedCell})")
                    Slider(
                        value = state.cellCountInAggregatedCell.toFloat(),
                        onValueChange = {
                            onConfigChanged.invoke(
                                state.copy(
                                    cellCountInAggregatedCell = it.toInt()
                                )
                            )
                        },
                        valueRange = 1f..15f
                    )
                }

                Text(
                    text = "Columns(${state.columns})"
                )
                Slider(
                    value = state.columns.toFloat(),
                    onValueChange = {
                        onConfigChanged.invoke(
                            state.copy(
                                columns = it.toInt()
                            )
                        )
                    },
                    valueRange = 1f..250f
                )

                Text(
                    text = "Rows(${state.rows})"
                )

                Slider(
                    value = state.rows.toFloat(),
                    onValueChange = {
                        onConfigChanged.invoke(
                            state.copy(
                                rows = it.toInt()
                            )
                        )
                    },
                    valueRange = 1f..250f
                )

                Text(
                    text = "Renderer:"
                )

                RendererType.entries.forEach { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (type == state.rendererType),
                                onClick = {
                                    onConfigChanged.invoke(
                                        state.copy(
                                            rendererType = type
                                        )
                                    )
                                }
                            )
                            .padding(vertical = 8.dp)
                    ) {
                        RadioButton(
                            selected = (type == state.rendererType),
                            onClick = null
                        )
                        Text(
                            text = type.getName()
                        )
                    }
                }
            }
        }

    }
}

private fun RendererType.getName(): String =
    when (this) {
        RendererType.COMPOSE_TABLE -> "Compose Table"
        RendererType.SIMPLE_COMPOSE -> "Simple Compose"
        RendererType.COMPOSE_CANVAS -> "Compose Canvas"
        RendererType.ANDROID_VIEW -> "Android View"
    }

@Preview
@Composable
fun ConfigDialogPreview() {
    ThemedScreenPreview(LightTheme) {
        ConfigDialog(
            state = ConfigDialogState(
                updateRateInMs = 500,
                maxNumberOfChangedCells = 500,
                columns = 40,
                rows = 250,
                cellCountInAggregatedCell = 5,
                rendererType = RendererType.COMPOSE_TABLE
            ),
            onDismiss = {},
            onConfigChanged = {}
        )
    }
}
