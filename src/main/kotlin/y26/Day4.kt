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


fun main() = solvePuzzle(year = 2026, day = 4) { Day4(it) }

class Day4(val input: Input) : Puzzle {

    private fun fewestInstructions(barcode: String): Int {
        var i = 1
        while (i <= barcode.length) {
            if (findPatternOfSize(barcode, i)) {
                return i
            }

            i++
        }

        return Int.MAX_VALUE
    }

    private fun findPatternOfSize(barcode: String, size: Int): Boolean {
        return (0 until size).all { i ->
            hasOptions(barcode, size, i)
        }
    }

    private fun hasOptions(barcode: String, size: Int, i: Int): Boolean {
        var fixed: Char? = null

        var pos = i
        while (pos < barcode.length) {
            val c = barcode[pos]
            if (c != '?') {
                if (fixed != null && fixed != c) {
                    return false
                }

                fixed = c
            }
            pos += size
        }

        return true
    }

    override fun solveLevel1(): Any {
        return input.lines.sumOf { barcode -> fewestInstructions(barcode) }
    }

    override fun solveLevel2(): Any {
        val barcode = input.lines.joinToString("")
        return fewestInstructions(barcode)
    }
}
