package com.gapsone0.lutgut.core.di

import android.content.Context
import com.gapsone0.lutgut.core.config.GameConfig
import com.gapsone0.lutgut.data.local.MarketPreferences
import com.gapsone0.lutgut.data.repository.MarketRepositoryImpl
import com.gapsone0.lutgut.data.sample.SampleData
import com.gapsone0.lutgut.domain.usecase.EvaluateShadeUseCase
import com.gapsone0.lutgut.domain.usecase.GenerateMarketUseCase
import com.gapsone0.lutgut.domain.usecase.ScoreMarketUseCase

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory != null) return
        val preferences = MarketPreferences(context.applicationContext)
        val repository = MarketRepositoryImpl(preferences)
        val evaluate = EvaluateShadeUseCase()
        factory = AppViewModelFactory(
            marketRepository = repository,
            generateMarket = GenerateMarketUseCase(
                evaluate = evaluate,
                tiers = GameConfig.TIERS,
                fallback = SampleData.FALLBACK_MARKET,
                attempts = GameConfig.GENERATION_ATTEMPTS
            ),
            evaluateShade = evaluate,
            scoreMarket = ScoreMarketUseCase(
                baseScore = GameConfig.BASE_SCORE,
                canvasBonus = GameConfig.CANVAS_BONUS,
                streakBonus = GameConfig.STREAK_BONUS,
                streakCap = GameConfig.STREAK_BONUS_CAP
            )
        )
    }

    val viewModelFactory: AppViewModelFactory
        get() = requireNotNull(factory)
}
