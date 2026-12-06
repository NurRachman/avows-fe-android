package com.example.avwsfetest.presentation.screen

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ErrorAlert(
    message: String?,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
) {
    if (message.isNullOrBlank()) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Error") },
        text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = {
                    if (onRetry != null) onRetry()
                    onDismiss()
                },
            ) {
                Text(if (onRetry != null) "Retry" else "OK")
            }
        },
    )
}