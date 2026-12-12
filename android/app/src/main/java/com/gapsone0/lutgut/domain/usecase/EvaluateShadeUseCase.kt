package com.gapsone0.lutgut.domain.usecase

import com.gapsone0.lutgut.domain.model.AwningState
import com.gapsone0.lutgut.domain.model.Stall
import com.gapsone0.lutgut.domain.model.SunPosition

class EvaluateShadeUseCase {

    fun shadedAt(awnings: List<AwningState>, offset: Int): Set<Int> {
        val count = awnings.size
        val shaded = mutableSetOf<Int>()
        awnings.forEachIndexed { index, state ->
            for (step in 0 until state.span()) {
                val target = index + offset + step
                if (target in 0 until count) shaded.add(target)
            }
        }
        return shaded
    }

    fun shadeCounts(awnings: List<AwningState>): List<Int> {
        val counts = IntArray(awnings.size)
        SunPosition.entries.forEach { position ->
            shadedAt(awnings, position.offset).forEach { index -> counts[index] = counts[index] + 1 }
        }
        return counts.toList()
    }

    fun satisfaction(stalls: List<Stall>, counts: List<Int>): List<Boolean> =
        stalls.map { stall -> stall.accepts(counts.getOrElse(stall.index) { 0 }) }

    fun solves(stalls: List<Stall>, awnings: List<AwningState>): Boolean {
        val counts = shadeCounts(awnings)
        return stalls.all { stall -> stall.accepts(counts.getOrElse(stall.index) { 0 }) }
    }
}
