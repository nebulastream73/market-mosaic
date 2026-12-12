package com.gapsone0.lutgut.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gapsone0.lutgut.core.config.GameConfig
import com.gapsone0.lutgut.core.theme.CreamBase
import com.gapsone0.lutgut.core.theme.ShadeUmber
import com.gapsone0.lutgut.core.theme.SurfaceSand
import com.gapsone0.lutgut.core.theme.Terracotta
import com.gapsone0.lutgut.core.theme.WoodDeep
import com.gapsone0.lutgut.core.theme.WoodLight
import com.gapsone0.lutgut.domain.model.AwningState

@Composable
fun AwningCell(
    state: AwningState,
    locked: Boolean,
    cellWidth: Dp,
    cellHeight: Dp,
    description: String,
    stateLabel: String,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    val unfurl by animateFloatAsState(
        targetValue = state.unfurl(),
        animationSpec = tween(GameConfig.UNFURL_MS, easing = FastOutSlowInEasing),
        label = "awningUnfurl"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pulse by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "awningPulse"
    )
    val shell = modifier
        .width(cellWidth)
        .height(cellHeight)
        .graphicsLayer {
            scaleX = pulse
            scaleY = pulse
        }
        .semantics {
            contentDescription = description
            stateDescription = stateLabel
        }
    val wired = if (onTap != null) {
        shell.clickable(
            interactionSource = interaction,
            indication = null,
            onClick = onTap
        )
    } else {
        shell
    }
    Canvas(modifier = wired.fillMaxSize()) {
        val beam = 8.dp.toPx()
        drawRect(
            color = WoodDeep,
            topLeft = Offset(0f, 0f),
            size = Size(size.width, beam)
        )
        val sheetAlpha = (unfurl * 3f).coerceIn(0f, 1f)
        val bundleAlpha = 1f - sheetAlpha
        val body = size.height - beam
        if (bundleAlpha > 0.01f) {
            val bundleHeight = 11.dp.toPx()
            drawRoundRect(
                color = WoodLight.copy(alpha = bundleAlpha),
                topLeft = Offset(size.width * 0.08f, beam + 1.dp.toPx()),
                size = Size(size.width * 0.84f, bundleHeight),
                cornerRadius = CornerRadius(bundleHeight * 0.5f, bundleHeight * 0.5f)
            )
        }
        if (sheetAlpha > 0.01f) {
            val reach = size.width * (0.34f + 1.56f * unfurl)
            val drop = body * (0.30f + 0.58f * unfurl)
            val sheet = Path()
            sheet.moveTo(0f, beam)
            sheet.lineTo(reach, beam + drop * 0.42f)
            sheet.quadraticTo(reach * 0.52f, beam + drop * 1.16f, 0f, beam + drop)
            sheet.close()
            clipPath(sheet) {
                val pitch = 7.dp.toPx()
                var x = 0f
                var index = 0
                while (x < reach + pitch) {
                    drawRect(
                        color = if (index % 2 == 0) {
                            Terracotta.copy(alpha = sheetAlpha)
                        } else {
                            CreamBase.copy(alpha = sheetAlpha)
                        },
                        topLeft = Offset(x, 0f),
                        size = Size(pitch, size.height)
                    )
                    x += pitch
                    index += 1
                }
            }
            drawPath(
                path = sheet,
                color = WoodLight.copy(alpha = sheetAlpha),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        if (locked) {
            val radius = 9.dp.toPx()
            val cx = size.width - radius - 3.dp.toPx()
            val cy = beam + radius + 4.dp.toPx()
            drawCircle(color = SurfaceSand, radius = radius, center = Offset(cx, cy))
            drawCircle(
                color = ShadeUmber,
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
            val bodyWidth = radius * 0.94f
            val bodyHeight = radius * 0.78f
            drawRoundRect(
                color = ShadeUmber,
                topLeft = Offset(cx - bodyWidth * 0.5f, cy - bodyHeight * 0.18f),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
            drawArc(
                color = ShadeUmber,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - bodyWidth * 0.32f, cy - bodyHeight * 0.92f),
                size = Size(bodyWidth * 0.64f, bodyHeight * 0.86f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}
