package com.gapsone0.lutgut.domain.model

data class Stall(
    val index: Int,
    val minShade: Int,
    val maxShade: Int
) {
    val exact: Boolean
        get() = minShade == maxShade

    fun accepts(shade: Int): Boolean = shade in minShade..maxShade
}
