package com.aivanovski.playground.android.presentation.quoteTable

import androidx.compose.runtime.Immutable
import com.aivanovski.playground.android.presentation.quoteTable.dialogs.configDialog.ConfigDialogState
import com.aivanovski.playground.android.presentation.quoteTable.table.ComposeQuoteTable
import com.aivanovski.playground.android.presentation.quoteTable.table.QuoteTable

@Immutable
data class QuoteTableScreenState(
    val table: QuoteTable,
    val configDialogState: ConfigDialogState? = null
)