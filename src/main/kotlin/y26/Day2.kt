package y26

import common.puzzle.solvePuzzle
import common.puzzle.Input
import common.puzzle.Puzzle
import common.datastructures.*
import common.ext.*
import common.util.*
import java.util.*
import kotlin.math.*
import kotlin.system.exitProcess


fun main() = solvePuzzle(year = 2026, day = 2) { Day2(it) }

class Day2(val input: Input) : Puzzle {

    private val order = "roygbv"
    private val charIndex = order.mapIndexed { index, c -> c to index }.toMap()
    private fun distTo(from: Char, to: Char): Int {
        val fromIndex = charIndex.getValue(from)
        val toIndex = charIndex.getValue(to)

        val dist = (toIndex - fromIndex + order.length) % order.length
        if (dist == 0) {
            return order.length
        }

        return dist
    }

    override fun solveLevel1(): Any {
        val line = input.lines[0]
        var dist = 0
        for (i in line.indices) {
            val from = if (i == 0) 'r' else line[i - 1]
            val to = line[i]
            dist += distTo(from, to)
        }

        return dist
    }

    private fun maxDist(at: Char, movesLeft: MutableMap<Char, Int>): Int {
        if (movesLeft.isEmpty()) return 0

        var idx = charIndex.getValue(at)
        repeat(order.length) {
            val c = order[idx]
            movesLeft[c]?.let { n ->
                if (n <= 1) {
                    movesLeft.remove(c)
                } else {
                    movesLeft[c] = n - 1
                }

                return distTo(at, c) + maxDist(c, movesLeft)
            }
            idx = (idx - 1 + order.length) % order.length
        }

        error("unreachable")
    }

    override fun solveLevel2(): Any {
        val line = input.lines[0]
        val movesLeft = line.toCharArray()
            .groupBy { it }
            .map { (c, list) -> c to list.size }
            .toMap()

        return maxDist('r', movesLeft.toMutableMap())
    }
}
