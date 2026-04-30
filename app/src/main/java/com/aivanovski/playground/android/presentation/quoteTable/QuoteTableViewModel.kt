package com.aivanovski.playground.android.presentation.quoteTable

import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aivanovski.playground.android.presentation.quoteTable.dialogs.configDialog.ConfigDialogState
import com.aivanovski.playground.android.presentation.quoteTable.model.RendererType
import com.aivanovski.playground.android.presentation.quoteTable.table.CanvasQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.ComposeQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.QuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.SimpleComposeQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.TableConfig
import com.aivanovski.playground.android.presentation.quoteTable.table.ViewQuoteTable
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class QuoteTableViewModel : ViewModel() {

    private var updateRateInMs = 300
    private var maxNumberOfChangedCells = 300
    private var columns = 41
    private var rows = 250
    private var rendererType = RendererType.COMPOSE_CANVAS
    private var cellCountInAggregatedCell = 5
    private var table: QuoteTable = createTable(existingTable = null)
    private var generator = createGenerator(table)

    val state = MutableStateFlow(QuoteTableScreenState(table = table))

    private val _events = Channel<UiEvent>(capacity = Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private var dataJob: Job? = null

    init {
        table.patchData(generator.generateStockTitleCells())
        table.patchData(generator.generateColumnTitleCells())
        table.patchData(generator.generateInitialData())
    }

    fun start() {
        startJob()
    }

    private fun startJob() {
        dataJob?.cancel()
        dataJob = viewModelScope.launch {
            while (true) {
                val newData = generator.generateNewData(maxNumberOfChangedCells)

                Timber.d(
                    "generateNewData(): count=%s, updateRate=%s, maxNumberOfChangedCells=%s",
                    newData.size,
                    updateRateInMs,
                    maxNumberOfChangedCells
                )

                table.patchData(newData)

                delay(updateRateInMs.toLong())
            }
        }
    }

    fun stop() {
        dataJob?.cancel()
    }

    fun onConfigDialogDismissed() {
        state.value = state.value.copy(
            configDialogState = null
        )
    }

    fun onSettingsButtonClicked() {
        state.value = state.value.copy(
            configDialogState = ConfigDialogState(
                updateRateInMs = updateRateInMs,
                maxNumberOfChangedCells = maxNumberOfChangedCells,
                columns = columns,
                rows = rows,
                cellCountInAggregatedCell = cellCountInAggregatedCell,
                rendererType = rendererType
            )
        )
    }

    fun onBackButtonClicked() {
        _events.trySend(UiEvent.NAVIGATE_BACK)
    }

    fun onConfigChanged(config: ConfigDialogState) {
        val isRecreateTable = (columns != config.columns
            || rows != config.rows
            || rendererType != config.rendererType
            || cellCountInAggregatedCell != config.cellCountInAggregatedCell)
        val isSizeChanged = (columns != config.columns || rows != config.rows)

        updateRateInMs = config.updateRateInMs
        maxNumberOfChangedCells = config.maxNumberOfChangedCells
        cellCountInAggregatedCell = config.cellCountInAggregatedCell
        columns = config.columns
        rows = config.rows
        rendererType = config.rendererType

        if (isRecreateTable) {
            table = createTable(existingTable = table)
            generator = createGenerator(table = table)

            table.patchData(generator.generateStockTitleCells())
            table.patchData(generator.generateColumnTitleCells())
        }

        startJob()

        state.value = state.value.copy(
            table = table,
            configDialogState = config
        )
    }

    private fun createConfig(): TableConfig {
        return TableConfig(
            rows = rows,
            columns = columns,
            columnWidths = (0 until columns).map {
                when (it) {
                    0 -> 120.dp
                    else -> CellWidth
                }
            },
            rowHeight = CellHeight,
            hasAggregatedCells = (rendererType == RendererType.COMPOSE_TABLE),
            cellCountInAggregatedCell = cellCountInAggregatedCell
        )
    }

    private fun createTable(existingTable: QuoteTable?): QuoteTable {
        return when (rendererType) {
            RendererType.SIMPLE_COMPOSE -> {
                SimpleComposeQuoteTable(config = createConfig())
                    .apply {
                        if (existingTable != null) {
                            patchData(existingTable.getData())
                        }
                    }
            }

            RendererType.COMPOSE_TABLE -> {
                ComposeQuoteTable(config = createConfig())
                    .apply {
                        if (existingTable != null) {
                            patchData(existingTable.getData())
                        }
                    }
            }

            RendererType.COMPOSE_CANVAS -> {
                CanvasQuoteTable(config = createConfig())
                    .apply {
                        if (existingTable != null) {
                            patchData(existingTable.getData())
                        }
                    }
            }

            RendererType.ANDROID_VIEW -> {
                ViewQuoteTable(config = createConfig())
                    .apply {
                        if (existingTable != null) {
                            patchData(existingTable.getData())
                        }
                    }
            }
        }
    }

    private fun createGenerator(table: QuoteTable): DataGenerator {
        return DataGenerator(table = table)
    }

    enum class UiEvent {
        NAVIGATE_BACK
    }
}
