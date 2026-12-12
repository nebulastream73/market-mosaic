package com.gapsone0.lutgut.presentation.app

import androidx.lifecycle.ViewModel
import com.gapsone0.lutgut.core.navigation.Screen
import com.gapsone0.lutgut.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NavState(
    val screen: Screen = Screen.Splash,
    val canGoBack: Boolean = false
)

class AppViewModel : ViewModel() {

    private val _state = MutableStateFlow(NavState())
    val state: StateFlow<NavState> = _state.asStateFlow()

    private val backStack = ArrayDeque<Screen>()
    private var gameToken = 0

    fun openMenu() {
        backStack.clear()
        emit(Screen.Menu)
    }

    fun openMarket() {
        val current = _state.value.screen
        if (current !is Screen.Splash) backStack.addLast(current)
        gameToken += 1
        emit(Screen.Game(gameToken))
    }

    fun replayMarket() {
        gameToken += 1
        emit(Screen.Game(gameToken))
    }

    fun showResult(result: RoundResult) {
        emit(Screen.GameOver(result))
    }

    fun back() {
        val previous = backStack.removeLastOrNull()
        emit(previous ?: Screen.Menu)
    }

    private fun emit(screen: Screen) {
        _state.value = NavState(screen = screen, canGoBack = backStack.isNotEmpty())
    }
}
