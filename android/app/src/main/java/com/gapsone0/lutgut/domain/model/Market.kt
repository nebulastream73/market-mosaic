package com.gapsone0.lutgut.domain.model

data class Market(
    val index: Int,
    val seed: Long,
    val stalls: List<Stall>,
    val initialAwnings: List<AwningState>,
    val lockedIndices: Set<Int>,
    val canvasBudget: Int
) {
    val stallCount: Int
        get() = stalls.size
}
