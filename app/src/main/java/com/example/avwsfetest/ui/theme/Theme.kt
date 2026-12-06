@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.avwsfetest.ui.theme

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MandiriBlue,
    onPrimary = Color.White,
    primaryContainer = MandiriBlueDark,
    onPrimaryContainer = Color.White,
    secondary = MandiriYellow,
    onSecondary = MandiriBlueDark,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF1F2937),
    surface = Color.White,
    onSurface = Color(0xFF1F2937),
    outline = DividerLight,
)

object CommerceTheme {
    val topAppBarColors
        @Composable get() = TopAppBarDefaults.topAppBarColors(
            containerColor = MandiriBlue,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White,
        )

    val accentButtonColors
        @Composable get() = ButtonDefaults.buttonColors(
            containerColor = MandiriYellow,
            contentColor = MandiriBlueDark,
        )
}

@Composable
fun AvwsfetestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content,
    )
}