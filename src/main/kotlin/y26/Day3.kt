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


fun main() = solvePuzzle(year = 2026, day = 3) { Day3(it) }

class Day3(val input: Input) : Puzzle {

    private fun Grid<Boolean>.countSquares(at: Point, withRotations: Boolean): Int {
        if (!at.inBounds(numRows, numCols) || !this[at].value) {
            return 0
        }

        val maxSize = minOf(numRows - at.y - 1, numCols - at.x - 1)
        return (1 ..maxSize).sumOf { size ->

            var sum = 0
            for (rotation in 0 until size) {
                if (hasSquare(at, size, rotation)) {
                    sum++
                }

                if (!withRotations) {
                    break
                }
            }

            sum
        }
    }

    private fun Grid<Boolean>.hasSquare(at: Point, size: Int, rotation: Int): Boolean {
        val points = listOf(
            Point(at.x + rotation, at.y),
            Point(at.x + size, at.y + rotation),
            Point(at.x + size - rotation, at.y + size),
            Point(at.x, at.y + size - rotation)
        )

        return points.all { p ->
            p.inBounds(numRows, numCols) && this[p].value
        }
    }

    override fun solveLevel1(): Any {
        val grid = input.lines.toGrid()
        return grid.cells().sumOf { cell ->
            grid.countSquares(cell.toPoint(), false)
        }
    }

    override fun solveLevel2(): Any {
        val grid = input.lines.toGrid()
        return grid.cells().sumOf { cell ->
            grid.countSquares(cell.toPoint(), true)
        }
    }
}
