package com.gapsone0.lutgut.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gapsone0.lutgut.domain.model.MarketRecords
import com.gapsone0.lutgut.domain.repository.MarketRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    private val marketRepository: MarketRepository
) : ViewModel() {

    val state: StateFlow<MenuUiState> = marketRepository.records
        .map { records -> records.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = marketRepository.records.value.toUiState()
        )

    fun toggleShadeHints() {
        marketRepository.setShadeHints(!state.value.hintsEnabled)
    }

    private fun MarketRecords.toUiState(): MenuUiState = MenuUiState(
        bestStreak = bestStreak,
        bestScore = bestScore,
        marketsOpened = marketsOpened,
        hintsEnabled = shadeHintsEnabled
    )
}
