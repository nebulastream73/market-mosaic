package com.gapsone0.lutgut.core.config

import com.gapsone0.lutgut.domain.model.MarketTier

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val PREVIEW_STEP_MS = 600L
    const val SUBMIT_STEP_MS = 650L
    const val VERDICT_HOLD_MS = 350L
    const val NUDGE_MS = 1300L
    const val BAND_FADE_MS = 350
    const val UNFURL_MS = 220
    const val SUN_MOVE_MS = 600

    const val GENERATION_ATTEMPTS = 20
    const val SUN_POSITIONS = 3

    const val BASE_SCORE = 120
    const val CANVAS_BONUS = 30
    const val STREAK_BONUS = 40
    const val STREAK_BONUS_CAP = 8

    const val BOARD_MAX_WIDTH = 380f
    const val BOARD_SIDE_MARGIN = 32f
    const val BOARD_PAD = 10f
    const val BOARD_BORDER = 2f
    const val BOARD_FRAME = BOARD_PAD + BOARD_BORDER

    const val ROW_AWNING = 76f
    const val ROW_BAND = 28f
    const val ROW_STALL = 100f
    const val ROW_SIGN = 52f
    const val ROW_TOTAL = ROW_AWNING + ROW_BAND + ROW_STALL + ROW_SIGN

    val TIERS: List<MarketTier> = listOf(
        MarketTier(minStreak = 0, stallCount = 5, canvasBudget = 3, lockedAwnings = 1, exactChance = 0.35),
        MarketTier(minStreak = 2, stallCount = 6, canvasBudget = 3, lockedAwnings = 1, exactChance = 0.55),
        MarketTier(minStreak = 4, stallCount = 6, canvasBudget = 2, lockedAwnings = 2, exactChance = 0.75)
    )
}
