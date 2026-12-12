package com.gapsone0.lutgut.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gapsone0.lutgut.R
import com.gapsone0.lutgut.core.di.ServiceLocator
import com.gapsone0.lutgut.core.theme.BorderSand
import com.gapsone0.lutgut.core.theme.CreamBase
import com.gapsone0.lutgut.core.theme.CreamMid
import com.gapsone0.lutgut.core.theme.Sage
import com.gapsone0.lutgut.core.theme.SunGold
import com.gapsone0.lutgut.core.theme.SurfaceSand
import com.gapsone0.lutgut.core.theme.Terracotta
import com.gapsone0.lutgut.core.theme.TextPrimary
import com.gapsone0.lutgut.core.theme.TextSecondary
import com.gapsone0.lutgut.core.ui.AppBackdrop
import com.gapsone0.lutgut.core.ui.PrimaryButton
import com.gapsone0.lutgut.core.ui.SecondaryButton
import com.gapsone0.lutgut.core.ui.StatItem
import com.gapsone0.lutgut.core.ui.StatRow
import com.gapsone0.lutgut.domain.model.RoundResult

@Composable
fun GameOverScreen(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: RoundResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val overlay = if (result.success) {
        Brush.verticalGradient(
            listOf(
                Sage.copy(alpha = 0.34f),
                CreamMid.copy(alpha = 0.88f),
                SurfaceSand.copy(alpha = 0.95f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Terracotta.copy(alpha = 0.34f),
                CreamMid.copy(alpha = 0.88f),
                SurfaceSand.copy(alpha = 0.95f)
            )
        )
    }
    val appear = remember { MutableTransitionState(false) }
    appear.targetState = true

    AppBackdrop(overlay = overlay) {
        if (result.success) {
            Motes(modifier = Modifier.fillMaxSize())
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CreamBase.copy(alpha = 0.95f)),
                border = BorderStroke(1.5.dp, BorderSand),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visibleState = appear,
                        enter = scaleIn(
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f),
                            initialScale = 0.82f
                        ) + fadeIn(tween(420))
                    ) {
                        Text(
                            text = stringResource(
                                if (result.success) R.string.result_open else R.string.result_rejected
                            ),
                            style = MaterialTheme.typography.displaySmall,
                            color = if (result.success) Sage else Terracotta,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (result.success) {
                            stringResource(R.string.result_all_satisfied)
                        } else {
                            stringResource(
                                R.string.result_wrong_signs,
                                result.failedStalls.size
                            )
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (result.failedStalls.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        FailedStalls(indices = result.failedStalls)
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    ResultStats(result = result)
                    if (state.bestScore > 0) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.best_score_line, state.bestScore),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(
                text = stringResource(
                    if (result.success) R.string.trade_again else R.string.try_again
                ),
                onClick = onPlayAgain,
                height = 60.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                leading = {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun ResultStats(result: RoundResult) {
    val scoreLabel = stringResource(R.string.stat_score)
    val savedLabel = stringResource(R.string.stat_canvas_saved)
    val streakLabel = stringResource(R.string.stat_streak)
    val signsLabel = stringResource(R.string.stat_signs)
    val canvasLabel = stringResource(R.string.stat_canvas)
    val signsValue = stringResource(
        R.string.value_pair,
        result.satisfiedCount,
        result.stallCount
    )
    val canvasValue = stringResource(
        R.string.value_pair,
        result.canvasBudget - result.canvasSaved,
        result.canvasBudget
    )
    val items = mutableListOf<StatItem>()
    if (result.success) {
        items.add(StatItem(label = scoreLabel, value = result.score.toString(), accent = Terracotta))
        if (result.canvasSaved > 0) {
            items.add(
                StatItem(label = savedLabel, value = result.canvasSaved.toString(), accent = SunGold)
            )
        }
        items.add(StatItem(label = streakLabel, value = result.streak.toString(), accent = Sage))
    } else {
        items.add(StatItem(label = signsLabel, value = signsValue, accent = Terracotta))
        items.add(StatItem(label = canvasLabel, value = canvasValue, accent = SunGold))
    }
    StatRow(items = items)
}

@Composable
private fun FailedStalls(indices: List<Int>) {
    val sprites = listOf(
        R.drawable.sprite_1,
        R.drawable.sprite_2,
        R.drawable.sprite_3,
        R.drawable.sprite_4,
        R.drawable.sprite_5
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        indices.take(4).forEach { index ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceSand)
                    .border(1.dp, BorderSand, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Image(
                    painter = painterResource(sprites[index % sprites.size]),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.stall_label, index + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun Motes(modifier: Modifier = Modifier) {
    val drift = rememberInfiniteTransition(label = "resultMotes")
    val rise by drift.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "moteRise"
    )
    Canvas(modifier = modifier) {
        val columns = 6
        for (index in 0 until columns) {
            val phase = (rise + index / columns.toFloat()) % 1f
            val x = size.width * (0.12f + 0.15f * index)
            val y = size.height * (0.92f - 0.72f * phase)
            val alpha = 0.5f * (1f - phase)
            drawCircle(
                color = SunGold.copy(alpha = alpha),
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
