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


fun main() = solvePuzzle(year = 2026, day = 8) { Day8(it) }

class Day8(val input: Input) : Puzzle {

    private data class In(
        val seed: String,
        val start: Int,
        val len: Int,
    )

    private fun parseInput(input: List<String>) = In(
        seed = input[0].substringAfter(": "),
        start = input[1].substringAfter(": ").toInt(),
        len = input[2].substringAfter(": ").toInt(),
    )

    private fun charAt(seed: String, index: Long): Char {
        if (index < seed.length) {
            return seed[index.toInt()]
        }

        val n = n(seed, index)
        val nStart = seed.length + nStart(n)
        val offset = index - nStart
        val source = n + n - offset
        val c = charAt(seed, source)
        return c
    }

    fun nStart(n: Long): Long {
        return (n * (n + 1)) / 2
    }

    /**
     * 0-indexed
     */
    fun n(seed: String, index: Long): Long {
        val insertNumber = index - seed.length
        // x = n(n+1)/2
        // 2x = n^2 + n
        // n^2 + n - 2x = 0
        // n = (-1 + sqrt(1 + 8x)) / 2
        val nFloat = (-1 + sqrt(1.0 + 8 * insertNumber)) / 2
        return floor(nFloat).toLong()
    }

    private fun solve(seed: String, from: Long, to: Long): String {
        return (from until to)
            .map { i -> charAt(seed, i) }
            .joinToString("")
    }

    override fun solveLevel1(): Any {
        val (seed, pwStart, pwLen) = parseInput(input.lines)

        val from = pwStart - 1L
        return solve(seed, from, from + pwLen)
    }

    override fun solveLevel2(): Any {
        val (seed, pwStart, pwLen) = parseInput(input.lines)

        val offset = 100000000000000L
        val from = pwStart - 1 + offset
        return solve(seed, from, from + pwLen)
    }
}
