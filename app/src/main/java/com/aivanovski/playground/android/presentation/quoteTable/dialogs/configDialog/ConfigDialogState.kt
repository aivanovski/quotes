package com.aivanovski.playground.android.presentation.quoteTable.dialogs.configDialog

import androidx.compose.runtime.Immutable
import com.aivanovski.playground.android.presentation.quoteTable.model.RendererType

@Immutable
data class ConfigDialogState(
    val updateRateInMs: Int,
    val maxNumberOfChangedCells: Int,
    val columns: Int,
    val rows: Int,
    val cellCountInAggregatedCell: Int,
    val rendererType: RendererType,
)