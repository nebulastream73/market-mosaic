package com.gapsone0.lutgut.presentation.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gapsone0.lutgut.R
import com.gapsone0.lutgut.core.config.GameConfig
import com.gapsone0.lutgut.core.di.ServiceLocator
import com.gapsone0.lutgut.core.theme.BorderSand
import com.gapsone0.lutgut.core.theme.CreamBase
import com.gapsone0.lutgut.core.theme.CreamMid
import com.gapsone0.lutgut.core.theme.Sage
import com.gapsone0.lutgut.core.theme.ShadeUmber
import com.gapsone0.lutgut.core.theme.SunGold
import com.gapsone0.lutgut.core.theme.SurfaceSand
import com.gapsone0.lutgut.core.theme.Terracotta
import com.gapsone0.lutgut.core.theme.TextOnPrimary
import com.gapsone0.lutgut.core.theme.TextPrimary
import com.gapsone0.lutgut.core.theme.TextSecondary
import com.gapsone0.lutgut.core.theme.WoodDeep
import com.gapsone0.lutgut.core.theme.WoodLight
import com.gapsone0.lutgut.core.ui.AppBackdrop
import com.gapsone0.lutgut.core.ui.AwningCell
import com.gapsone0.lutgut.core.ui.CheckGlyph
import com.gapsone0.lutgut.core.ui.GlassSheet
import com.gapsone0.lutgut.core.ui.PrimaryButton
import com.gapsone0.lutgut.core.ui.SecondaryButton
import com.gapsone0.lutgut.core.ui.StallSign
import com.gapsone0.lutgut.core.ui.StatItem
import com.gapsone0.lutgut.core.ui.StatRow
import com.gapsone0.lutgut.core.ui.SunGlyph
import com.gapsone0.lutgut.core.ui.SunRail
import com.gapsone0.lutgut.domain.model.AwningState
import com.gapsone0.lutgut.domain.model.RoundResult
import com.gapsone0.lutgut.presentation.dialog.HowToPlayDialog
import com.gapsone0.lutgut.presentation.dialog.PauseDialog
import kotlin.math.floor

@Composable
fun GameScreen(
    token: Int,
    onRoundFinished: (RoundResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    var rulesVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(token) {
        gameViewModel.prepare(token)
    }
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { result -> onRoundFinished(result) }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onTapAwning = { index -> gameViewModel.tapAwning(index) },
        onPreview = { gameViewModel.preview() },
        onSubmit = { gameViewModel.submit() },
        onBreak = { gameViewModel.openBreak() }
    )

    if (state.paused) {
        PauseDialog(
            marketIndex = state.marketIndex,
            canvasUsed = state.extendedUsed,
            canvasBudget = state.canvasBudget,
            satisfiedCount = state.satisfiedCount,
            stallCount = state.stallCount,
            onResume = { gameViewModel.closeBreak() },
            onRules = { rulesVisible = true },
            onMenu = onMenu
        )
    }
    if (rulesVisible) {
        HowToPlayDialog(onClose = { rulesVisible = false })
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTapAwning: (Int) -> Unit,
    onPreview: () -> Unit,
    onSubmit: () -> Unit,
    onBreak: () -> Unit
) {
    val sunLabels = listOf(
        stringResource(R.string.sun_early),
        stringResource(R.string.sun_mid),
        stringResource(R.string.sun_late)
    )
    val sunDescriptions = listOf(
        stringResource(R.string.cd_sun_position, sunLabels[0]),
        stringResource(R.string.cd_sun_position, sunLabels[1]),
        stringResource(R.string.cd_sun_position, sunLabels[2])
    )
    AppBackdrop(
        overlay = Brush.verticalGradient(
            listOf(
                CreamMid.copy(alpha = 0.72f),
                SurfaceSand.copy(alpha = 0.88f),
                BorderSand.copy(alpha = 0.94f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onBreak = onBreak)
            Spacer(modifier = Modifier.height(6.dp))
            SunRail(
                labels = sunLabels,
                descriptions = sunDescriptions,
                activeIndex = state.sunIndex,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            BoardArea(
                state = state,
                onTapAwning = onTapAwning,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Text(
                text = stringResource(R.string.hint_tap_awning),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
            NudgeBar(state = state)
            StatStrip(
                state = state,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            ControlsPanel(
                state = state,
                onPreview = onPreview,
                onSubmit = onSubmit
            )
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onBreak: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(CreamBase.copy(alpha = 0.55f))
            .drawBehind {
                drawLine(
                    color = BorderSand,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = 10.dp)
    ) {
        IconButton(
            onClick = onBreak,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(48.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = stringResource(R.string.market_number, state.marketIndex),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            modifier = Modifier.align(Alignment.Center)
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CreamBase.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, BorderSand),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            AnimatedContent(
                targetState = state.projectedScore,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "scoreChange"
            ) { value ->
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = Terracotta,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun BoardArea(
    state: GameUiState,
    onTapAwning: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stallSprites = listOf(
        R.drawable.sprite_1,
        R.drawable.sprite_2,
        R.drawable.sprite_3,
        R.drawable.sprite_4,
        R.drawable.sprite_5
    )
    val signLabel = stringResource(R.string.sign_shade)
    val produceDescription = stringResource(R.string.cd_stall_produce)
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        if (state.ready && state.stallCount > 0) {
            val boardMaxWidth = (maxWidth - 32.dp).coerceAtMost(GameConfig.BOARD_MAX_WIDTH.dp)
            val cell = floor(
                (boardMaxWidth.value - 2f * GameConfig.BOARD_FRAME) / state.stallCount
            ).dp
            val boardWidth = cell * state.stallCount + (2f * GameConfig.BOARD_FRAME).dp
            val innerHeight = maxHeight.value - 2f * GameConfig.BOARD_FRAME - 14f
            val factor = (innerHeight / GameConfig.ROW_TOTAL).coerceIn(0.66f, 1.08f)
            val awningHeight = (GameConfig.ROW_AWNING * factor).dp
            val bandHeight = (GameConfig.ROW_BAND * factor).dp
            val stallHeight = (GameConfig.ROW_STALL * factor).dp
            val signHeight = (GameConfig.ROW_SIGN * factor).dp
            val spriteSize = (46f * factor).dp
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamBase.copy(alpha = 0.9f)),
                border = BorderStroke(GameConfig.BOARD_BORDER.dp, BorderSand),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier.width(boardWidth)
            ) {
                Box {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val step = 14.dp.toPx()
                        var y = step
                        while (y < size.height) {
                            drawLine(
                                color = BorderSand.copy(alpha = 0.35f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                            y += step
                        }
                    }
                    Column(modifier = Modifier.padding(GameConfig.BOARD_FRAME.dp)) {
                        Row(modifier = Modifier.height(awningHeight)) {
                            for (index in 0 until state.stallCount) {
                                val awning = state.awnings.getOrElse(index) { AwningState.ROLLED }
                                val locked = state.lockedIndices.contains(index)
                                val tap: (() -> Unit)? =
                                    if (state.busy) null else ({ onTapAwning(index) })
                                AwningCell(
                                    state = awning,
                                    locked = locked,
                                    cellWidth = cell,
                                    cellHeight = awningHeight,
                                    description = stringResource(R.string.cd_awning, index + 1),
                                    stateLabel = awningStateLabel(awning, locked),
                                    onTap = tap
                                )
                            }
                        }
                        Row(modifier = Modifier.height(bandHeight)) {
                            for (index in 0 until state.stallCount) {
                                val shade by animateFloatAsState(
                                    targetValue = if (state.shadedNow.contains(index)) 0.55f else 0f,
                                    animationSpec = tween(GameConfig.BAND_FADE_MS),
                                    label = "shadeBand"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(cell)
                                        .fillMaxHeight()
                                        .padding(horizontal = 2.dp, vertical = 4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ShadeUmber.copy(alpha = shade))
                                )
                            }
                        }
                        Row(modifier = Modifier.height(stallHeight)) {
                            for (index in 0 until state.stallCount) {
                                val shaded = state.shadedNow.contains(index)
                                Box(
                                    modifier = Modifier
                                        .width(cell)
                                        .fillMaxHeight()
                                ) {
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        val top = size.height * 0.54f
                                        val inset = 3.dp.toPx()
                                        drawRoundRect(
                                            color = WoodLight,
                                            topLeft = Offset(inset, top),
                                            size = Size(
                                                size.width - inset * 2f,
                                                size.height * 0.17f
                                            ),
                                            cornerRadius = CornerRadius(
                                                3.dp.toPx(),
                                                3.dp.toPx()
                                            )
                                        )
                                        drawRect(
                                            color = WoodDeep,
                                            topLeft = Offset(
                                                size.width * 0.18f,
                                                top + size.height * 0.17f
                                            ),
                                            size = Size(
                                                size.width * 0.64f,
                                                size.height * 0.29f
                                            )
                                        )
                                    }
                                    Image(
                                        painter = painterResource(
                                            stallSprites[index % stallSprites.size]
                                        ),
                                        contentDescription = produceDescription,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = 2.dp)
                                            .size(spriteSize)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                if (shaded) {
                                                    ShadeUmber.copy(alpha = 0.28f)
                                                } else {
                                                    SunGold.copy(alpha = 0.16f)
                                                }
                                            )
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.height(signHeight),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (index in 0 until state.stallCount) {
                                val stall = state.stalls.getOrNull(index)
                                if (stall == null) {
                                    Spacer(modifier = Modifier.width(cell))
                                } else {
                                    val tally = state.revealedTally.getOrElse(index) { 0 }
                                    val value = if (stall.exact) {
                                        stringResource(R.string.sign_exact, stall.minShade)
                                    } else {
                                        stringResource(
                                            R.string.sign_range,
                                            stall.minShade,
                                            stall.maxShade
                                        )
                                    }
                                    StallSign(
                                        label = signLabel,
                                        value = value,
                                        satisfied = state.satisfied.getOrElse(index) { false },
                                        tally = tally,
                                        total = GameConfig.SUN_POSITIONS,
                                        description = stringResource(
                                            R.string.cd_stall_sign,
                                            index + 1
                                        ),
                                        stateLabel = stringResource(
                                            R.string.sign_state,
                                            tally,
                                            GameConfig.SUN_POSITIONS
                                        ),
                                        modifier = Modifier
                                            .width(cell)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NudgeBar(state: GameUiState) {
    val message: String? = when (state.nudge) {
        NudgeKind.NO_CANVAS -> stringResource(R.string.no_canvas_left)
        NudgeKind.LOCKED -> stringResource(R.string.fixed_by_guild)
        null -> null
    }
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(220))
    ) {
        Text(
            text = message.orEmpty(),
            style = MaterialTheme.typography.labelSmall,
            color = Terracotta,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun StatStrip(state: GameUiState, modifier: Modifier = Modifier) {
    val canvasLabel = stringResource(R.string.stat_canvas)
    val signsLabel = stringResource(R.string.stat_signs)
    val streakLabel = stringResource(R.string.stat_streak)
    val canvasValue = stringResource(
        R.string.value_pair,
        state.extendedUsed,
        state.canvasBudget
    )
    val signsValue = stringResource(
        R.string.value_pair,
        state.satisfiedCount,
        state.stallCount
    )
    val items = mutableListOf(
        StatItem(label = canvasLabel, value = canvasValue, accent = Terracotta),
        StatItem(label = signsLabel, value = signsValue, accent = Sage, live = true)
    )
    if (state.streak > 0) {
        items.add(
            StatItem(label = streakLabel, value = state.streak.toString(), accent = SunGold)
        )
    }
    StatRow(items = items, modifier = modifier)
}

@Composable
private fun ControlsPanel(
    state: GameUiState,
    onPreview: () -> Unit,
    onSubmit: () -> Unit
) {
    GlassSheet(
        modifier = Modifier.fillMaxWidth(),
        topRadius = 22.dp,
        horizontalPadding = 16.dp
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecondaryButton(
                text = stringResource(R.string.preview),
                onClick = onPreview,
                height = 50.dp,
                enabled = !state.busy,
                modifier = Modifier.weight(0.46f),
                leading = { SunGlyph(color = TextSecondary) }
            )
            PrimaryButton(
                text = stringResource(R.string.submit_deal),
                onClick = onSubmit,
                height = 60.dp,
                enabled = !state.busy,
                modifier = Modifier.weight(0.54f),
                leading = { CheckGlyph(color = TextOnPrimary) }
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun awningStateLabel(awning: AwningState, locked: Boolean): String {
    if (locked) return stringResource(R.string.state_locked)
    return when (awning) {
        AwningState.ROLLED -> stringResource(R.string.state_closed)
        AwningState.FOLDED -> stringResource(R.string.state_half)
        AwningState.EXTENDED -> stringResource(R.string.state_full)
    }
}
