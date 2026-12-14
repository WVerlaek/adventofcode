package y26

import common.puzzle.solvePuzzle
import common.puzzle.Input
import common.puzzle.Puzzle
import common.datastructures.*
import java.util.*

fun main() = solvePuzzle(year = 2026, day = 9) { Day9(it) }

class Day9(val input: Input) : Puzzle {

    private sealed class Tile(val c: Char) {
        sealed class Trace(c: Char, val printMs: Int) : Tile(c) {
            object VerticalPipe : Trace('|', 2)
            object HorizontalPipe : Trace('-', 3)
            object TopLeftCorner : Trace('F', 5)
            object TopRightCorner : Trace('7', 7)
            object BottomLeftCorner : Trace('L', 11)
            object BottomRightCorner : Trace('J', 13)
        }
        object Obstruction : Tile('#')
        object Damaged : Tile('.')
    }

    private fun parseGrid(lines: List<String>): Grid<Tile> {
        val tiles = listOf(
            Tile.Trace.VerticalPipe,
            Tile.Trace.HorizontalPipe,
            Tile.Trace.TopLeftCorner,
            Tile.Trace.TopRightCorner,
            Tile.Trace.BottomLeftCorner,
            Tile.Trace.BottomRightCorner,
            Tile.Obstruction,
            Tile.Damaged,
        )
        val charToTile = tiles.associateBy { it.c }

        return Grid(lines.size, lines[0].length) { row, col ->
            val c = lines[row][col]
            charToTile.getValue(c)
        }.also {
            it.cellFormatter = Grid.CellFormatter({ cell -> cell.value.c.toString() }, "")
        }
    }

    private fun repair(grid: Grid<Tile>) {
        val queue = ArrayDeque<Cell<Tile>>()
        val completed = mutableSetOf<Cell<Tile>>()

        fun addDamagedNeighbors(cell: Cell<Tile>) {
            grid.neighbors(cell).forEach { neighbor ->
                if (neighbor.value is Tile.Damaged) {
                    queue += neighbor
                }
            }
        }

        grid.cells().forEach { cell ->
            if (cell.value !is Tile.Damaged) {
                addDamagedNeighbors(cell)
            } else if (grid.onBorder(cell.row, cell.col)) {
                queue += cell
            }
        }

        while (queue.isNotEmpty()) {
            val c = queue.removeFirst()
            if (c in completed) {
                continue
            }

            deduceTrace(grid, c)?.let {
                c.value = it
                completed += c
                addDamagedNeighbors(c)
            }
        }
    }

    private val connectsWith = mutableMapOf(
        Tile.Trace.HorizontalPipe to listOf(Dir(0, -1), Dir(0, 1)),
        Tile.Trace.VerticalPipe to listOf(Dir(-1, 0), Dir(1, 0)),
        Tile.Trace.TopLeftCorner to listOf(Dir(1, 0), Dir(0, 1)),
        Tile.Trace.TopRightCorner to listOf(Dir(0, -1), Dir(1, 0)),
        Tile.Trace.BottomLeftCorner to listOf(Dir(-1, 0), Dir(0, 1)),
        Tile.Trace.BottomRightCorner to listOf(Dir(-1, 0), Dir(0, -1)),
    )

    private enum class ConnectState {
        Unknown, Connects, Obstructed
    }

    private fun connects(grid: Grid<Tile>, at: Cell<Tile>, dir: Dir): ConnectState {
        val neigh = at.toPoint() + dir.toPoint()
        if (!grid.withinBounds(neigh)) {
            return ConnectState.Obstructed
        }

        return when (val neighTile = grid[neigh].value) {
            is Tile.Damaged -> ConnectState.Unknown
            is Tile.Obstruction -> ConnectState.Obstructed
            is Tile.Trace -> {
                val connectsWithTrace = dir.opposite() in connectsWith.getValue(neighTile)
                if (connectsWithTrace) ConnectState.Connects else ConnectState.Obstructed
            }
        }
    }

    private fun deduceTrace(grid: Grid<Tile>, at: Cell<Tile>): Tile.Trace? {
        return connectsWith.entries.find { (_, points) ->
            // Either:
            // - Connects at both points
            // - Obstructed connect at the two other points
            if (points.all { dir -> connects(grid, at, dir) == ConnectState.Connects }) {
                // Connects
                return@find true
            }

            val otherPoints = directions.filter { it !in points }
            if (otherPoints.all { dir -> connects(grid, at, dir) == ConnectState.Obstructed }) {
                // Obstructed
                return@find true
            }

            false
        }?.key
    }

    private fun tilePrintCost(cell: Cell<Tile>): Long {
        val trace = cell.value as? Tile.Trace ?: return 0L
        val positionFactor = 1L + cell.row + 1000 * cell.col
        return trace.printMs * positionFactor
    }

    private fun printCost(grid: Grid<Tile>): Long {
        return grid.cells().filter { it.value is Tile.Trace }.sumOf { tilePrintCost(it) }
    }

    private fun canPlace(grid: Grid<Tile>, at: Cell<Tile>, trace: Tile.Trace): Boolean {
        val connections = connectsWith.getValue(trace)
        val noConnections = directions.filter { it !in connections }

        if (connections.any { dir -> connects(grid, at, dir) == ConnectState.Obstructed }) {
            return false
        }

        if (noConnections.any { dir -> connects(grid, at, dir) == ConnectState.Connects }) {
            return false
        }

        return true
    }

    private fun hasSmallerLoop(grid: Grid<Tile>, start: Cell<Tile>, obstructions: Int): Boolean {
        var prev = start
        val startTrace = start.value as Tile.Trace
        var next = grid[start.toPoint() + connectsWith.getValue(startTrace).first().toPoint()]
        var n = 1
        while (next != start) {
            n++

            val trace = next.value as? Tile.Trace ?: return false
            val connections = connectsWith.getValue(trace).map { dir -> next.toPoint() + dir.toPoint() }
            val newNext = connections.single { it != prev.toPoint()}
            prev = next
            next = grid[newNext]
        }

        // Made a full loop, check if it's smaller than the full grid.
        return n != grid.size - obstructions
    }

    private fun solve(
        grid: Grid<Tile>,
        remaining: ArrayDeque<Cell<Tile>> = ArrayDeque(grid.cells().filter { it.value is Tile.Damaged }),
        obstructions: Int = grid.cells().count { it.value == Tile.Obstruction }
    ): Boolean {
        if (remaining.isEmpty()) {
            return true
        }

        val next = remaining.removeLast()
        connectsWith.forEach { (trace, _) ->
            if (canPlace(grid, next, trace)) {
                next.value = trace

                if (hasSmallerLoop(grid, next, obstructions)) {
                    // Undo this placement, made a smaller loop.
                    return@forEach
                }

                if (solve(grid, remaining, obstructions)) {
                    return true
                }
            }
        }

        // Undo
        next.value = Tile.Damaged
        remaining.addLast(next)
        return false
    }

    override fun solveLevel1(): Any {
        val grid = parseGrid(input.lines)
        repair(grid)
        return printCost(grid)
    }

    override fun solveLevel2(): Any {
        val grid = parseGrid(input.lines)

        repair(grid)

        if (!solve(grid)) {
            error("Could not solve")
        }

        return printCost(grid)
    }
}
