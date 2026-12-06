package com.example.avwsfetest.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.avwsfetest.util.ApiState

@Composable
fun <T> ApiStateContent(
    state: ApiState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    when (state) {
        ApiState.Loading -> Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
        }
        is ApiState.Error -> {
            var visible by remember(state.errorMsg) { mutableStateOf(true) }
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (visible) {
                    ErrorAlert(
                        message = state.errorMsg,
                        onDismiss = { visible = false },
                        onRetry = onRetry,
                    )
                } else {
                    Button(onClick = onRetry) { Text("Try again") }
                }
            }
        }
        is ApiState.Success -> Box(modifier.fillMaxSize()) { content(state.data) }
    }
}