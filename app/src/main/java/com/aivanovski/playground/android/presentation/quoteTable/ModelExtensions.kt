package com.aivanovski.playground.android.presentation.quoteTable

import androidx.compose.ui.text.style.TextAlign
import com.aivanovski.playground.android.presentation.quoteTable.model.TextAlignment

fun TextAlignment.toComposeAlignment(): TextAlign {
    return when (this) {
        TextAlignment.CENTER -> TextAlign.Center
        TextAlignment.START -> TextAlign.Start
    }
}