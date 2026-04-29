package com.aivanovski.playground.android.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.aivanovski.playground.android.presentation.composeBasics.ComposeBasicsScreen
import com.aivanovski.playground.android.presentation.core.theme.AppTheme
import com.aivanovski.playground.android.presentation.quoteTable.LazyTableScreen

class MainComposeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        // ComposeBasicsScreen()
                        LazyTableScreen()
                        // LazyColumnPerformanceScreen(viewModel)
                    }
                }
            }
        }
    }
}
