package com.gapsone0.lutgut.data.sample

import com.gapsone0.lutgut.domain.model.AwningState
import com.gapsone0.lutgut.domain.model.Market
import com.gapsone0.lutgut.domain.model.MarketRecords
import com.gapsone0.lutgut.domain.model.Stall

object SampleData {

    val FALLBACK_MARKET = Market(
        index = 1,
        seed = 104729L,
        stalls = listOf(
            Stall(index = 0, minShade = 1, maxShade = 1),
            Stall(index = 1, minShade = 2, maxShade = 2),
            Stall(index = 2, minShade = 3, maxShade = 3),
            Stall(index = 3, minShade = 2, maxShade = 3),
            Stall(index = 4, minShade = 2, maxShade = 2)
        ),
        initialAwnings = List(5) { AwningState.ROLLED },
        lockedIndices = emptySet(),
        canvasBudget = 2
    )

    val STARTING_RECORDS = MarketRecords(
        bestStreak = 0,
        bestScore = 0,
        marketsOpened = 0,
        shadeHintsEnabled = true,
        streak = 0,
        marketIndex = 1
    )
}
