package com.gapsone0.lutgut.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.gapsone0.lutgut.core.theme.TextOnPrimary
import com.gapsone0.lutgut.core.theme.TextPrimary
import com.gapsone0.lutgut.core.theme.TextSecondary
import com.gapsone0.lutgut.core.theme.WoodDeep
import com.gapsone0.lutgut.core.theme.WoodLight
import com.gapsone0.lutgut.core.ui.AppBackdrop
import com.gapsone0.lutgut.core.ui.EmptyNote
import com.gapsone0.lutgut.core.ui.GlassSheet
import com.gapsone0.lutgut.core.ui.PlayGlyph
import com.gapsone0.lutgut.core.ui.PrimaryButton
import com.gapsone0.lutgut.core.ui.SecondaryButton
import com.gapsone0.lutgut.core.ui.StatItem
import com.gapsone0.lutgut.core.ui.StatRow
import com.gapsone0.lutgut.presentation.dialog.HowToPlayDialog

@Composable
fun MenuScreen(onPlay: () -> Unit) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    var rulesVisible by rememberSaveable { mutableStateOf(false) }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onToggleHints = { menuViewModel.toggleShadeHints() },
        onRules = { rulesVisible = true }
    )

    if (rulesVisible) {
        HowToPlayDialog(onClose = { rulesVisible = false })
    }
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onToggleHints: () -> Unit,
    onRules: () -> Unit
) {
    val bob = rememberInfiniteTransition(label = "menuDecor")
    val lift by bob.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menuLogoBob"
    )
    val sheetState = remember { MutableTransitionState(false) }
    sheetState.targetState = true

    AppBackdrop(
        overlay = Brush.verticalGradient(
            listOf(
                CreamBase.copy(alpha = 0.30f),
                CreamMid.copy(alpha = 0.55f),
                SurfaceSand.copy(alpha = 0.92f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ArtBand(
                lift = lift,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            AnimatedVisibility(
                visibleState = sheetState,
                enter = slideInVertically(
                    initialOffsetY = { height -> height / 3 },
                    animationSpec = tween(420, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(420))
            ) {
                GlassSheet(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.menu_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    MenuStats(state = state)
                    Spacer(modifier = Modifier.height(14.dp))
                    HintChip(
                        enabled = state.hintsEnabled,
                        label = stringResource(
                            if (state.hintsEnabled) R.string.shade_hints_on else R.string.shade_hints_off
                        ),
                        stateLabel = stringResource(
                            if (state.hintsEnabled) R.string.state_on else R.string.state_off
                        ),
                        onToggle = onToggleHints,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    PrimaryButton(
                        text = stringResource(R.string.play),
                        onClick = onPlay,
                        height = 62.dp,
                        modifier = Modifier.fillMaxWidth(),
                        leading = { PlayGlyph(color = TextOnPrimary) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryButton(
                        text = stringResource(R.string.market_rules),
                        onClick = onRules,
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuStats(state: MenuUiState) {
    val streakLabel = stringResource(R.string.stat_best_streak)
    val marketsLabel = stringResource(R.string.stat_markets)
    val scoreLabel = stringResource(R.string.stat_best_score)
    val emptyText = stringResource(R.string.no_markets_yet)
    val items = mutableListOf<StatItem>()
    if (state.bestStreak > 0) {
        items.add(StatItem(label = streakLabel, value = state.bestStreak.toString(), accent = Sage))
    }
    if (state.marketsOpened > 0) {
        items.add(
            StatItem(label = marketsLabel, value = state.marketsOpened.toString(), accent = SunGold)
        )
    }
    if (state.bestScore > 0) {
        items.add(
            StatItem(label = scoreLabel, value = state.bestScore.toString(), accent = Terracotta)
        )
    }
    if (items.size >= 2) {
        StatRow(items = items)
    } else {
        EmptyNote(text = emptyText)
    }
}

@Composable
private fun ArtBand(lift: Float, modifier: Modifier = Modifier) {
    val shelfSprites = listOf(R.drawable.sprite_1, R.drawable.sprite_3, R.drawable.sprite_5)
    Box(modifier = modifier) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 26.dp)
                .offset(y = lift.dp)
                .size(96.dp)
        )
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(16.dp)
                .padding(horizontal = 22.dp)
        ) {
            drawRoundRect(
                color = WoodLight,
                topLeft = Offset(0f, size.height * 0.35f),
                size = Size(size.width, size.height * 0.5f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = WoodDeep.copy(alpha = 0.55f),
                topLeft = Offset(0f, size.height * 0.78f),
                size = Size(size.width, size.height * 0.22f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 14.dp, start = 28.dp, end = 28.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            shelfSprites.forEachIndexed { index, sprite ->
                val appear = remember(index) { MutableTransitionState(false) }
                appear.targetState = true
                AnimatedVisibility(
                    visibleState = appear,
                    enter = fadeIn(tween(durationMillis = 420, delayMillis = index * 90))
                ) {
                    Image(
                        painter = painterResource(sprite),
                        contentDescription = stringResource(R.string.cd_market_wares),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HintChip(
    enabled: Boolean,
    label: String,
    stateLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (enabled) Sage.copy(alpha = 0.18f) else SurfaceSand,
        border = BorderStroke(if (enabled) 1.5.dp else 1.dp, if (enabled) Sage else BorderSand),
        modifier = modifier
            .height(48.dp)
            .semantics { stateDescription = stateLabel }
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (enabled) Sage else BorderSand)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) TextPrimary else TextSecondary
            )
        }
    }
}
