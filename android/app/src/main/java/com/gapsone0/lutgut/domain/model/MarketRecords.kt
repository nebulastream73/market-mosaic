package com.gapsone0.lutgut.domain.model

data class MarketRecords(
    val bestStreak: Int,
    val bestScore: Int,
    val marketsOpened: Int,
    val shadeHintsEnabled: Boolean,
    val streak: Int,
    val marketIndex: Int
)
