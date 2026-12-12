package com.gapsone0.lutgut.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gapsone0.lutgut.core.config.GameConfig
import com.gapsone0.lutgut.core.theme.BorderSand
import com.gapsone0.lutgut.core.theme.SunGold
import com.gapsone0.lutgut.core.theme.TextPrimary
import com.gapsone0.lutgut.core.theme.TextTertiary

@Composable
fun SunRail(
    labels: List<String>,
    descriptions: List<String>,
    activeIndex: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .padding(horizontal = 42.dp)
        ) {
            drawLine(
                color = BorderSand,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(6.dp.toPx(), 6.dp.toPx()),
                    0f
                )
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == activeIndex
                val discSize by animateDpAsState(
                    targetValue = if (active) 26.dp else 18.dp,
                    animationSpec = tween(GameConfig.SUN_MOVE_MS, easing = FastOutSlowInEasing),
                    label = "sunDisc"
                )
                val halo by animateFloatAsState(
                    targetValue = if (active) 0.35f else 0f,
                    animationSpec = tween(GameConfig.SUN_MOVE_MS, easing = FastOutSlowInEasing),
                    label = "sunHalo"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics {
                        contentDescription = descriptions.getOrElse(index) { label }
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Spacer(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SunGold.copy(alpha = halo))
                        )
                        Spacer(
                            modifier = Modifier
                                .size(discSize)
                                .clip(CircleShape)
                                .background(if (active) SunGold else BorderSand)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) TextPrimary else TextTertiary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
