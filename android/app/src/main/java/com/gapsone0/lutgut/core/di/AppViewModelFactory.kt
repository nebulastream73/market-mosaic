package com.gapsone0.lutgut.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gapsone0.lutgut.domain.repository.MarketRepository
import com.gapsone0.lutgut.domain.usecase.EvaluateShadeUseCase
import com.gapsone0.lutgut.domain.usecase.GenerateMarketUseCase
import com.gapsone0.lutgut.domain.usecase.ScoreMarketUseCase
import com.gapsone0.lutgut.presentation.app.AppViewModel
import com.gapsone0.lutgut.presentation.game.GameViewModel
import com.gapsone0.lutgut.presentation.gameover.GameOverViewModel
import com.gapsone0.lutgut.presentation.menu.MenuViewModel
import com.gapsone0.lutgut.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val marketRepository: MarketRepository,
    private val generateMarket: GenerateMarketUseCase,
    private val evaluateShade: EvaluateShadeUseCase,
    private val scoreMarket: ScoreMarketUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(marketRepository)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(marketRepository)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                marketRepository,
                generateMarket,
                evaluateShade,
                scoreMarket
            )
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
