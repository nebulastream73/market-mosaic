package com.gapsone0.lutgut.core.navigation

import com.gapsone0.lutgut.domain.model.RoundResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val token: Int) : Screen

    data class GameOver(val result: RoundResult) : Screen
}
