package com.gapsone0.lutgut.domain.repository

import com.gapsone0.lutgut.domain.model.MarketRecords
import com.gapsone0.lutgut.domain.model.RoundResult
import kotlinx.coroutines.flow.StateFlow

interface MarketRepository {

    val records: StateFlow<MarketRecords>

    fun setShadeHints(enabled: Boolean)

    fun saveOutcome(result: RoundResult)
}
