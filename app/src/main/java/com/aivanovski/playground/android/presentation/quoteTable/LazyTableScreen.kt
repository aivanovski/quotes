package com.aivanovski.playground.android.presentation.quoteTable

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aivanovski.playground.android.presentation.core.compose.FpsMonitor
import com.aivanovski.playground.android.presentation.core.theme.AppTheme
import com.aivanovski.playground.android.presentation.core.theme.LightTheme
import com.aivanovski.playground.android.presentation.core.theme.SingleEventEffect
import com.aivanovski.playground.android.presentation.core.theme.ThemedPreview
import com.aivanovski.playground.android.presentation.quoteTable.dialogs.configDialog.ConfigDialog
import com.aivanovski.playground.android.presentation.quoteTable.dialogs.configDialog.ConfigDialogState
import com.aivanovski.playground.android.presentation.quoteTable.table.CanvasQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.ComposeQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.SimpleComposeQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.SimpleComposeQuoteTableUi
import com.aivanovski.playground.android.presentation.quoteTable.table.TableConfig
import com.aivanovski.playground.android.presentation.quoteTable.table.ViewQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.ViewQuoteTableUi

@Composable
fun LazyTableScreen() {
    val viewModel: QuoteTableViewModel = viewModel()
    val state by viewModel.state.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.start()
                Lifecycle.Event.ON_STOP -> viewModel.stop()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LazyTableScreenContent(
        state = state,
        onBackClick = viewModel::onBackButtonClicked,
        onSettingsClick = viewModel::onSettingsButtonClicked,
        onConfigDialogDismiss = viewModel::onConfigDialogDismissed,
        onConfigChanged = viewModel::onConfigChanged
    )

    val activity = LocalContext.current as? Activity
    SingleEventEffect(
        eventFlow = viewModel.events,
        collector = { event ->
            when (event) {
                QuoteTableViewModel.UiEvent.NAVIGATE_BACK -> {
                    activity?.finish()
                }
            }
        }
    )
}

@Composable
fun LazyTableScreenContent(
    state: QuoteTableScreenState,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onConfigDialogDismiss: () -> Unit,
    onConfigChanged: (config: ConfigDialogState) -> Unit
) {
    Scaffold(
        topBar = {
            TopBarContent(
                onBackClick = onBackClick,
                onSettingsClick = onSettingsClick
            )
        },
        modifier = Modifier
            .fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding()
                )
        ) {
            when (state.table) {
                is ComposeQuoteTable -> {
                    ComposeQuoteTable(table = state.table)
                }

                is CanvasQuoteTable -> {
                    CanvasQuoteTable(table = state.table)
                }

                is SimpleComposeQuoteTable -> {
                    SimpleComposeQuoteTableUi(table = state.table)
                }

                is ViewQuoteTable -> {
                    ViewQuoteTableUi(table = state.table)
                }

                else -> throw IllegalStateException("Illegal table type: ${state.table}")
            }

            FpsCounter()
        }
    }

    if (state.configDialogState != null) {
        ConfigDialog(
            state = state.configDialogState,
            onDismiss = onConfigDialogDismiss,
            onConfigChanged = onConfigChanged
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBarContent(
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "App Title",
                color = AppTheme.theme.colors.primaryText
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    tint = AppTheme.theme.colors.primary,
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        },
        actions = {
            MenuContent(
                onSettingsClick = onSettingsClick
            )
        }
    )
}

@Composable
fun FpsCounter() {
    var fps by remember { mutableStateOf(0) }

    DisposableEffect(Unit) {
        val monitor = FpsMonitor { fps = it }
        monitor.start()
        onDispose { monitor.stop() }
    }

    Text(
        text = "FPS: $fps",
        color = Color(0xFF228c22),
        fontSize = 18.sp,
        modifier = Modifier.padding(8.dp)
    )
}

@Composable
private fun MenuContent(
    onSettingsClick: () -> Unit
) {
    IconButton(
        onClick = onSettingsClick
    ) {
        Icon(
            imageVector = Icons.Filled.Settings,
            tint = AppTheme.theme.colors.primaryIcon,
            contentDescription = null
        )
    }
}

@Preview
@Composable
fun LazyTableScreenPreview() {
    ThemedPreview(LightTheme) {
        LazyTableScreenContent(
            state = QuoteTableScreenState(
                ComposeQuoteTable(
                    TableConfig(
                        rows = 10,
                        columns = 20,
                        columnWidths = List(10, init = { CellWidth }),
                        rowHeight = CellHeight,
                        hasAggregatedCells = true,
                        cellCountInAggregatedCell = 5
                    )
                )
            ),
            onBackClick = {},
            onSettingsClick = {},
            onConfigDialogDismiss = {},
            onConfigChanged = {}
        )
    }
}

val CellHeight = 48.dp
val CellWidth = 78.dp
