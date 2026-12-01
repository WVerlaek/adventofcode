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


fun main() = solvePuzzle(year = 2026, day = 1) { Day1(it) }

class Day1(val input: Input) : Puzzle {

    override fun solveLevel1(): Any {
        return input.linesToInts()
            .distinctSortedByCount()
            .takeLast(3)
            .product()
    }

    override fun solveLevel2(): Any {
        return input.linesToInts()
            .distinctSortedByCount()
            .take(3)
            .product()
    }

    private fun List<Int>.distinctSortedByCount(): List<Int> {
        return groupBy { it }
            .entries
            .map { (id, list) -> id to list.size }
            .sortedBy { (_, size) -> size }
            .map { (id, _) -> id }
    }
}
