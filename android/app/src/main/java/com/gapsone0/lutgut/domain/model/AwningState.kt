package com.gapsone0.lutgut.domain.model

enum class AwningState {
    ROLLED,
    FOLDED,
    EXTENDED;

    fun span(): Int = when (this) {
        ROLLED -> 0
        FOLDED -> 1
        EXTENDED -> 2
    }

    fun unfurl(): Float = when (this) {
        ROLLED -> 0f
        FOLDED -> 0.5f
        EXTENDED -> 1f
    }
}
