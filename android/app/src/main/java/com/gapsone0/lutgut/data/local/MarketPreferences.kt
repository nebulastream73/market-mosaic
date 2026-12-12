package com.gapsone0.lutgut.data.local

import android.content.Context
import android.content.SharedPreferences

class MarketPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val STORE_NAME = "market_mosaic_store"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_MARKETS_OPENED = "markets_opened"
        const val KEY_SHADE_HINTS = "shade_hints_enabled"
        const val KEY_STREAK = "current_streak"
        const val KEY_MARKET_INDEX = "last_market_index"
    }
}
