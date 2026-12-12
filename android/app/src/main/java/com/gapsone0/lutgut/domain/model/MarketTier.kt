package com.gapsone0.lutgut.domain.model

data class MarketTier(
    val minStreak: Int,
    val stallCount: Int,
    val canvasBudget: Int,
    val lockedAwnings: Int,
    val exactChance: Double
)
