package com.gapsone0.lutgut.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gapsone0.lutgut.core.theme.BorderSand
import com.gapsone0.lutgut.core.theme.CreamBase
import com.gapsone0.lutgut.core.theme.CreamMid
import com.gapsone0.lutgut.core.theme.Terracotta

@Composable
fun StripeRibbon(modifier: Modifier = Modifier, pitch: Dp = 18.dp) {
    Canvas(modifier = modifier) {
        val step = pitch.toPx()
        var x = 0f
        var index = 0
        while (x < size.width) {
            drawRect(
                color = if (index % 2 == 0) Terracotta else CreamMid,
                topLeft = Offset(x, 0f),
                size = Size(step, size.height)
            )
            x += step
            index += 1
        }
    }
}

@Composable
fun GlassSheet(
    modifier: Modifier = Modifier,
    topRadius: Dp = 28.dp,
    horizontalPadding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(topStart = topRadius, topEnd = topRadius)
    Surface(
        modifier = modifier,
        shape = shape,
        color = CreamBase.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, BorderSand),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            StripeRibbon(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding),
                content = content
            )
        }
    }
}
