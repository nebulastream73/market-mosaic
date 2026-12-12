package com.gapsone0.lutgut.data.repository

import com.gapsone0.lutgut.data.local.MarketPreferences
import com.gapsone0.lutgut.data.sample.SampleData
import com.gapsone0.lutgut.domain.model.MarketRecords
import com.gapsone0.lutgut.domain.model.RoundResult
import com.gapsone0.lutgut.domain.repository.MarketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max

class MarketRepositoryImpl(
    private val preferences: MarketPreferences
) : MarketRepository {

    private val state = MutableStateFlow(load())

    override val records: StateFlow<MarketRecords> = state.asStateFlow()

    override fun setShadeHints(enabled: Boolean) {
        preferences.writeBoolean(MarketPreferences.KEY_SHADE_HINTS, enabled)
        state.value = state.value.copy(shadeHintsEnabled = enabled)
    }

    override fun saveOutcome(result: RoundResult) {
        val current = state.value
        val bestStreak = max(current.bestStreak, result.streak)
        val bestScore = max(current.bestScore, result.score)
        val opened = current.marketsOpened + if (result.success) 1 else 0
        val nextIndex = result.marketIndex + if (result.success) 1 else 0
        preferences.writeInt(MarketPreferences.KEY_BEST_STREAK, bestStreak)
        preferences.writeInt(MarketPreferences.KEY_BEST_SCORE, bestScore)
        preferences.writeInt(MarketPreferences.KEY_MARKETS_OPENED, opened)
        preferences.writeInt(MarketPreferences.KEY_STREAK, result.streak)
        preferences.writeInt(MarketPreferences.KEY_MARKET_INDEX, nextIndex)
        state.value = current.copy(
            bestStreak = bestStreak,
            bestScore = bestScore,
            marketsOpened = opened,
            streak = result.streak,
            marketIndex = nextIndex
        )
    }

    private fun load(): MarketRecords {
        val defaults = SampleData.STARTING_RECORDS
        return MarketRecords(
            bestStreak = preferences.readInt(MarketPreferences.KEY_BEST_STREAK, defaults.bestStreak),
            bestScore = preferences.readInt(MarketPreferences.KEY_BEST_SCORE, defaults.bestScore),
            marketsOpened = preferences.readInt(
                MarketPreferences.KEY_MARKETS_OPENED,
                defaults.marketsOpened
            ),
            shadeHintsEnabled = preferences.readBoolean(
                MarketPreferences.KEY_SHADE_HINTS,
                defaults.shadeHintsEnabled
            ),
            streak = preferences.readInt(MarketPreferences.KEY_STREAK, defaults.streak),
            marketIndex = preferences.readInt(
                MarketPreferences.KEY_MARKET_INDEX,
                defaults.marketIndex
            )
        )
    }
}
