package com.gapsone0.lutgut.domain.usecase

import com.gapsone0.lutgut.domain.model.AwningState
import com.gapsone0.lutgut.domain.model.Market
import com.gapsone0.lutgut.domain.model.MarketTier
import com.gapsone0.lutgut.domain.model.Stall
import java.util.Random
import kotlin.math.max
import kotlin.math.min

class GenerateMarketUseCase(
    private val evaluate: EvaluateShadeUseCase,
    private val tiers: List<MarketTier>,
    private val fallback: Market,
    private val attempts: Int
) {

    operator fun invoke(marketIndex: Int, streak: Int): Market {
        val tier = tiers.lastOrNull { streak >= it.minStreak } ?: tiers.first()
        var best: Market? = null
        var bestSolutions = Int.MAX_VALUE
        for (attempt in 0 until attempts) {
            val seed = marketIndex.toLong() * PRIME_INDEX xor ((attempt.toLong() + 1L) * PRIME_ATTEMPT)
            val random = Random(seed)
            val target = drawArrangement(random, tier) ?: continue
            val counts = evaluate.shadeCounts(target)
            val stalls = counts.mapIndexed { index, shade ->
                buildStall(random, index, shade, tier.exactChance)
            }
            val locked = drawLocks(random, tier)
            val market = Market(
                index = marketIndex,
                seed = seed,
                stalls = stalls,
                initialAwnings = startingArrangement(target, locked),
                lockedIndices = locked,
                canvasBudget = tier.canvasBudget
            )
            val solutions = countSolutions(market)
            if (solutions in 1..MAX_SOLUTIONS) return market
            if (solutions in 1 until bestSolutions) {
                best = market
                bestSolutions = solutions
            }
        }
        return best ?: fallback.copy(index = marketIndex)
    }

    private fun drawArrangement(random: Random, tier: MarketTier): List<AwningState>? {
        repeat(ARRANGEMENT_DRAWS) {
            val states = List(tier.stallCount) { pickState(random) }
            if (states.count { it == AwningState.EXTENDED } <= tier.canvasBudget) return states
        }
        return null
    }

    private fun pickState(random: Random): AwningState {
        val roll = random.nextDouble()
        return when {
            roll < CHANCE_ROLLED -> AwningState.ROLLED
            roll < CHANCE_ROLLED + CHANCE_FOLDED -> AwningState.FOLDED
            else -> AwningState.EXTENDED
        }
    }

    private fun buildStall(random: Random, index: Int, shade: Int, exactChance: Double): Stall =
        if (random.nextDouble() < exactChance) {
            Stall(index, shade, shade)
        } else {
            Stall(index, max(0, shade - 1), min(MAX_SHADE, shade + 1))
        }

    private fun drawLocks(random: Random, tier: MarketTier): Set<Int> {
        val pool = (0 until tier.stallCount).toMutableList()
        val locked = mutableSetOf<Int>()
        repeat(min(tier.lockedAwnings, pool.size)) {
            locked.add(pool.removeAt(random.nextInt(pool.size)))
        }
        return locked
    }

    private fun startingArrangement(target: List<AwningState>, locked: Set<Int>): List<AwningState> =
        target.mapIndexed { index, state -> if (locked.contains(index)) state else AwningState.ROLLED }

    private fun countSolutions(market: Market): Int {
        val free = (0 until market.stallCount).filter { !market.lockedIndices.contains(it) }
        val states = AwningState.entries
        var combos = 1
        repeat(free.size) { combos *= states.size }
        var total = 0
        for (code in 0 until combos) {
            val arrangement = market.initialAwnings.toMutableList()
            var rest = code
            free.forEach { index ->
                arrangement[index] = states[rest % states.size]
                rest /= states.size
            }
            if (arrangement.count { it == AwningState.EXTENDED } > market.canvasBudget) continue
            if (evaluate.solves(market.stalls, arrangement)) {
                total += 1
                if (total > SOLUTION_SCAN_CAP) return total
            }
        }
        return total
    }

    private companion object {
        const val PRIME_INDEX = 7919L
        const val PRIME_ATTEMPT = 104729L
        const val ARRANGEMENT_DRAWS = 24
        const val CHANCE_ROLLED = 0.25
        const val CHANCE_FOLDED = 0.40
        const val MAX_SHADE = 3
        const val MAX_SOLUTIONS = 3
        const val SOLUTION_SCAN_CAP = 8
    }
}
