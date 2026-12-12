package com.gapsone0.lutgut.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gapsone0.lutgut.domain.model.MarketRecords
import com.gapsone0.lutgut.domain.repository.MarketRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val marketsOpened: Int = 0
)

class GameOverViewModel(
    private val marketRepository: MarketRepository
) : ViewModel() {

    val state: StateFlow<GameOverUiState> = marketRepository.records
        .map { records -> records.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = marketRepository.records.value.toUiState()
        )

    private fun MarketRecords.toUiState(): GameOverUiState = GameOverUiState(
        bestScore = bestScore,
        bestStreak = bestStreak,
        marketsOpened = marketsOpened
    )
}
