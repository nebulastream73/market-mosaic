package com.gapsone0.lutgut.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PlayGlyph(color: Color, modifier: Modifier = Modifier, glyphSize: Dp = 22.dp) {
    Canvas(modifier = modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val path = Path()
        path.moveTo(w * 0.24f, h * 0.12f)
        path.lineTo(w * 0.86f, h * 0.5f)
        path.lineTo(w * 0.24f, h * 0.88f)
        path.close()
        drawPath(path, color)
    }
}

@Composable
fun CheckGlyph(color: Color, modifier: Modifier = Modifier, glyphSize: Dp = 22.dp) {
    Canvas(modifier = modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val stroke = size.minDimension * 0.17f
        drawLine(
            color = color,
            start = Offset(w * 0.16f, h * 0.54f),
            end = Offset(w * 0.40f, h * 0.80f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.40f, h * 0.80f),
            end = Offset(w * 0.86f, h * 0.22f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun SunGlyph(color: Color, modifier: Modifier = Modifier, glyphSize: Dp = 22.dp) {
    Canvas(modifier = modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        drawCircle(color = color, radius = w * 0.25f, center = Offset(cx, cy))
        val stroke = w * 0.09f
        for (index in 0 until 8) {
            val angle = index * 0.7853982f
            val dx = cos(angle)
            val dy = sin(angle)
            drawLine(
                color = color,
                start = Offset(cx + dx * w * 0.36f, cy + dy * h * 0.36f),
                end = Offset(cx + dx * w * 0.48f, cy + dy * h * 0.48f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}
