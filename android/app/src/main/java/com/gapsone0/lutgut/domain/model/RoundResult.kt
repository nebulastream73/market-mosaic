package com.gapsone0.lutgut.domain.model

data class RoundResult(
    val marketIndex: Int,
    val success: Boolean,
    val score: Int,
    val canvasSaved: Int,
    val canvasBudget: Int,
    val streakBefore: Int,
    val streak: Int,
    val satisfiedCount: Int,
    val stallCount: Int,
    val failedStalls: List<Int>
)
