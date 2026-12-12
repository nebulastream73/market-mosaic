package com.gapsone0.lutgut.presentation.game

import com.gapsone0.lutgut.domain.model.AwningState
import com.gapsone0.lutgut.domain.model.Stall

enum class GamePhase {
    IDLE,
    PREVIEWING,
    SUBMITTING
}

enum class NudgeKind {
    NO_CANVAS,
    LOCKED
}

data class GameUiState(
    val ready: Boolean = false,
    val marketIndex: Int = 1,
    val stallCount: Int = 5,
    val awnings: List<AwningState> = emptyList(),
    val lockedIndices: Set<Int> = emptySet(),
    val stalls: List<Stall> = emptyList(),
    val satisfied: List<Boolean> = emptyList(),
    val revealedTally: List<Int> = emptyList(),
    val shadedNow: Set<Int> = emptySet(),
    val sunIndex: Int = 1,
    val phase: GamePhase = GamePhase.IDLE,
    val canvasBudget: Int = 3,
    val extendedUsed: Int = 0,
    val satisfiedCount: Int = 0,
    val streak: Int = 0,
    val projectedScore: Int = 0,
    val hintsEnabled: Boolean = true,
    val nudge: NudgeKind? = null,
    val paused: Boolean = false
) {
    val busy: Boolean
        get() = phase != GamePhase.IDLE
}
