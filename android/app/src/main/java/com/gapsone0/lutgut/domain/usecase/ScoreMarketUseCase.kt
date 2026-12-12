package com.gapsone0.lutgut.domain.usecase

import kotlin.math.min

class ScoreMarketUseCase(
    private val baseScore: Int,
    private val canvasBonus: Int,
    private val streakBonus: Int,
    private val streakCap: Int
) {

    operator fun invoke(canvasSaved: Int, streakBefore: Int): Int =
        baseScore + canvasBonus * canvasSaved + streakBonus * min(streakBefore, streakCap)
}
