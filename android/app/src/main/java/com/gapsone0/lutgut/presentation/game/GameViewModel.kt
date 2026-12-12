package com.gapsone0.lutgut.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gapsone0.lutgut.core.config.GameConfig
import com.gapsone0.lutgut.domain.model.AwningState
import com.gapsone0.lutgut.domain.model.Market
import com.gapsone0.lutgut.domain.model.RoundResult
import com.gapsone0.lutgut.domain.model.SunPosition
import com.gapsone0.lutgut.domain.repository.MarketRepository
import com.gapsone0.lutgut.domain.usecase.EvaluateShadeUseCase
import com.gapsone0.lutgut.domain.usecase.GenerateMarketUseCase
import com.gapsone0.lutgut.domain.usecase.ScoreMarketUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val marketRepository: MarketRepository,
    private val generateMarket: GenerateMarketUseCase,
    private val evaluateShade: EvaluateShadeUseCase,
    private val scoreMarket: ScoreMarketUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<RoundResult>(Channel.BUFFERED)
    val events: Flow<RoundResult> = _events.receiveAsFlow()

    private var market: Market? = null
    private var sweepJob: Job? = null
    private var nudgeJob: Job? = null
    private var activeToken: Int = Int.MIN_VALUE
    private var streakBefore: Int = 0

    fun prepare(token: Int) {
        if (activeToken == token) return
        activeToken = token
        sweepJob?.cancel()
        nudgeJob?.cancel()
        val records = marketRepository.records.value
        streakBefore = records.streak
        val generated = generateMarket(records.marketIndex, records.streak)
        market = generated
        _state.value = compose(
            source = generated,
            awnings = generated.initialAwnings,
            hints = records.shadeHintsEnabled,
            streak = records.streak
        )
    }

    fun tapAwning(index: Int) {
        val source = market ?: return
        val current = _state.value
        if (current.busy || current.paused) return
        if (source.lockedIndices.contains(index)) {
            flashNudge(NudgeKind.LOCKED)
            return
        }
        val awnings = current.awnings.toMutableList()
        val used = awnings.count { it == AwningState.EXTENDED }
        var next = when (awnings[index]) {
            AwningState.ROLLED -> AwningState.FOLDED
            AwningState.FOLDED -> AwningState.EXTENDED
            AwningState.EXTENDED -> AwningState.ROLLED
        }
        var nudge: NudgeKind? = null
        if (next == AwningState.EXTENDED && used >= source.canvasBudget) {
            next = AwningState.ROLLED
            nudge = NudgeKind.NO_CANVAS
        }
        awnings[index] = next
        _state.value = compose(
            source = source,
            awnings = awnings,
            hints = current.hintsEnabled,
            streak = current.streak
        ).copy(nudge = nudge)
        if (nudge != null) clearNudgeLater()
    }

    fun preview() {
        runSweep(commit = false)
    }

    fun submit() {
        runSweep(commit = true)
    }

    fun openBreak() {
        sweepJob?.cancel()
        _state.update { it.copy(paused = true, phase = GamePhase.IDLE, nudge = null) }
    }

    fun closeBreak() {
        _state.update { it.copy(paused = false) }
    }

    fun pause() {
        sweepJob?.cancel()
        nudgeJob?.cancel()
        _state.update { it.copy(phase = GamePhase.IDLE, nudge = null) }
    }

    private fun runSweep(commit: Boolean) {
        val source = market ?: return
        val current = _state.value
        if (current.busy || current.paused || !current.ready) return
        sweepJob?.cancel()
        nudgeJob?.cancel()
        sweepJob = viewModelScope.launch {
            val awnings = current.awnings
            val revealed = MutableList(source.stallCount) { 0 }
            val startPhase = if (commit) GamePhase.SUBMITTING else GamePhase.PREVIEWING
            _state.update {
                it.copy(phase = startPhase, revealedTally = revealed.toList(), nudge = null)
            }
            val step = if (commit) GameConfig.SUBMIT_STEP_MS else GameConfig.PREVIEW_STEP_MS
            SunPosition.entries.forEachIndexed { index, position ->
                val shaded = evaluateShade.shadedAt(awnings, position.offset)
                shaded.forEach { cell -> revealed[cell] = revealed[cell] + 1 }
                val snapshot = revealed.toList()
                _state.update {
                    it.copy(sunIndex = index, shadedNow = shaded, revealedTally = snapshot)
                }
                delay(step)
            }
            if (commit) {
                delay(GameConfig.VERDICT_HOLD_MS)
                finishRound(source, awnings)
            } else {
                _state.update {
                    it.copy(
                        phase = GamePhase.IDLE,
                        sunIndex = SunPosition.MID.ordinal,
                        shadedNow = evaluateShade.shadedAt(awnings, SunPosition.MID.offset)
                    )
                }
            }
        }
    }

    private fun finishRound(source: Market, awnings: List<AwningState>) {
        val counts = evaluateShade.shadeCounts(awnings)
        val satisfied = evaluateShade.satisfaction(source.stalls, counts)
        val success = satisfied.all { it }
        val used = awnings.count { it == AwningState.EXTENDED }
        val canvasSaved = source.canvasBudget - used
        val result = RoundResult(
            marketIndex = source.index,
            success = success,
            score = if (success) scoreMarket(canvasSaved, streakBefore) else 0,
            canvasSaved = canvasSaved,
            canvasBudget = source.canvasBudget,
            streakBefore = streakBefore,
            streak = if (success) streakBefore + 1 else 0,
            satisfiedCount = satisfied.count { it },
            stallCount = source.stallCount,
            failedStalls = satisfied.mapIndexedNotNull { index, ok -> if (ok) null else index }
        )
        marketRepository.saveOutcome(result)
        activeToken = Int.MIN_VALUE
        _state.update { it.copy(phase = GamePhase.IDLE) }
        _events.trySend(result)
    }

    private fun flashNudge(kind: NudgeKind) {
        _state.update { it.copy(nudge = kind) }
        clearNudgeLater()
    }

    private fun clearNudgeLater() {
        nudgeJob?.cancel()
        nudgeJob = viewModelScope.launch {
            delay(GameConfig.NUDGE_MS)
            _state.update { it.copy(nudge = null) }
        }
    }

    private fun compose(
        source: Market,
        awnings: List<AwningState>,
        hints: Boolean,
        streak: Int
    ): GameUiState {
        val counts = evaluateShade.shadeCounts(awnings)
        val satisfied = evaluateShade.satisfaction(source.stalls, counts)
        val used = awnings.count { it == AwningState.EXTENDED }
        return GameUiState(
            ready = true,
            marketIndex = source.index,
            stallCount = source.stallCount,
            awnings = awnings,
            lockedIndices = source.lockedIndices,
            stalls = source.stalls,
            satisfied = satisfied,
            revealedTally = if (hints) counts else List(source.stallCount) { 0 },
            shadedNow = evaluateShade.shadedAt(awnings, SunPosition.MID.offset),
            sunIndex = SunPosition.MID.ordinal,
            phase = GamePhase.IDLE,
            canvasBudget = source.canvasBudget,
            extendedUsed = used,
            satisfiedCount = satisfied.count { it },
            streak = streak,
            projectedScore = scoreMarket(source.canvasBudget - used, streak),
            hintsEnabled = hints,
            nudge = null,
            paused = false
        )
    }
}
