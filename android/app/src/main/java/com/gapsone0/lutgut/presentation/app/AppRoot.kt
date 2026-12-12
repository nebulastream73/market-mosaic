package com.gapsone0.lutgut.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gapsone0.lutgut.core.di.ServiceLocator
import com.gapsone0.lutgut.core.navigation.Screen
import com.gapsone0.lutgut.core.theme.CreamMid
import com.gapsone0.lutgut.presentation.game.GameScreen
import com.gapsone0.lutgut.presentation.gameover.GameOverScreen
import com.gapsone0.lutgut.presentation.menu.MenuScreen
import com.gapsone0.lutgut.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val nav by appViewModel.state.collectAsStateWithLifecycle()

    BackHandler(enabled = nav.canGoBack) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamMid)
    ) {
        AnimatedContent(
            targetState = nav.screen,
            transitionSpec = {
                (fadeIn(tween(320)) + slideInVertically { height -> height / 10 }) togetherWith
                    fadeOut(tween(260))
            },
            label = "screenTransition"
        ) { current ->
            when (current) {
                Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                Screen.Menu -> MenuScreen(
                    onPlay = { appViewModel.openMarket() }
                )

                is Screen.Game -> GameScreen(
                    token = current.token,
                    onRoundFinished = { result -> appViewModel.showResult(result) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = { appViewModel.replayMarket() },
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
