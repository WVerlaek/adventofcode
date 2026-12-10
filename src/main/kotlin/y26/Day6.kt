package y26

import com.google.common.graph.Graph
import com.google.common.graph.GraphBuilder
import common.puzzle.solvePuzzle
import common.puzzle.Input
import common.puzzle.Puzzle
import common.datastructures.*
import common.ext.*
import common.util.*
import java.util.*
import kotlin.math.*
import kotlin.system.exitProcess


fun main() = solvePuzzle(year = 2026, day = 6) { Day6(it) }

class Day6(val input: Input) : Puzzle {

    private fun buildGraph(connections: Map<Int, List<Int>>): Graph<Int> {
        val graph = GraphBuilder.undirected().build<Int>()
        connections.forEach { (from, toList) ->
            toList.forEach { to ->
                graph.putEdge(from, to)
            }
        }

        return graph
    }

    private fun convertToGrid(graph: Graph<Int>): Grid<Int> {
        val corner = graph.nodes().first { n -> graph.adjacentNodes(n).size == 2 }
        val topRow = topRow(graph, corner)

        val width = topRow.size
        val height = graph.nodes().size / width

        val grid = Grid(height, width) { _, _ -> -1 }
        topRow.forEachIndexed { index, i -> grid[0][index].value = i }

        for (row in 1 until height) {
            for (col in 0 until width) {
                val above = grid[row - 1][col]
                val neighValues = grid.neighbors(above).map { it.value }
                val candidates = graph.adjacentNodes(above.value)

                val id = candidates.single { it !in neighValues }
                grid[row][col].value = id
            }
        }

        return grid
    }

    private fun topRow(graph: Graph<Int>, start: Int): List<Int> {
        val result = mutableListOf(start)
        var current = start
        var prev: Int? = null
        while (true) {
            val candidates = graph.adjacentNodes(current).filter { n -> n != prev }
            if (candidates.size < 2) {
                return result
            }

            val next = candidates.first { candidate -> graph.adjacentNodes(candidate).size < 4 }
            result += next
            prev = current
            current = next
        }
    }

    private fun parseInput(lines: List<String>): Map<Int, List<Int>> {
        return lines.associate { line ->
            val (from, toList) = line.split("-")
            from.toInt() to toList.split(",").map { it.toInt() }
        }
    }

    private fun gridFromInput(lines: List<String>): Grid<Int> {
        val connections = parseInput(lines)
        val graph = buildGraph(connections)
        return convertToGrid(graph)
    }

    override fun solveLevel1(): Any {
        val grid = gridFromInput(input.lines)
        return grid[grid.numRows / 2][grid.numCols / 2].value
    }

    /**
     * Returns a non-null offset that would match the coordinates, or null if no match.
      */
    private fun matchesCoordinates(grid: Grid<Int>, coordinates: Map<Int, Point>): Point? {
        val keys = coordinates.entries.toList()
        val (id, atCoor) = keys.first()
        val inGrid = grid.cells().single { cell -> cell.value == id }.toPoint()
        val offset = atCoor - inGrid

        if (coordinates.all { (id, coor) ->
            val coorInGrid = coor - offset
            grid.withinBounds(coorInGrid) && grid[coorInGrid.row][coorInGrid.col].value == id
        }) {
            return offset
        }

        return null
    }

    fun solveLevel2WithOptions(coordinates: Map<Int, Point>, targetID: Int): Point {
        var grid = gridFromInput(input.lines)

        repeat(4) {
            matchesCoordinates(grid, coordinates)?.let { offset ->
                return grid.cells().single { it.value == targetID }.toPoint() + offset
            }
            val flipped = grid.flipHorizontal()
            matchesCoordinates(flipped, coordinates)?.let  { offset ->
                return flipped.cells().single { it.value == targetID }.toPoint() + offset
            }

            grid = grid.rotate90()
        }

        error("could not find a matching coordinate for $targetID")
    }

    override fun solveLevel2(): Any {
        val coor = solveLevel2WithOptions(mapOf(
            1 to Point(47, 30),
            2 to Point(29, 59),
            3 to Point(56, 35),
        ), 2026)
        return "${coor.x},${coor.y}"
    }
}
