// File: app/src/main/java/com/invent/ui/theme/Background.kt
package com.invent.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
fun SubtleBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val dotColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = backgroundColor)
            val dotSpacing = 60f
            for (x in 0..size.width.toInt() step dotSpacing.toInt()) {
                for (y in 0..size.height.toInt() step dotSpacing.toInt()) {
                    drawCircle(
                        color = dotColor,
                        radius = 1.5f,
                        center = Offset(x.toFloat(), y.toFloat())
                    )
                }
            }
        }
        content()
    }
}