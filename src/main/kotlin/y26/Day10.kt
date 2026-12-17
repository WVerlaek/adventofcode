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


fun main() = solvePuzzle(year = 2026, day = 10, dryRun = true) { Day10(it) }

class Day10(val input: Input) : Puzzle {

    private class Region(
        val grid: Grid<Boolean>,
        val startPositions: Set<Point>,
        val endPositions: Set<Point>,
    )

    private fun parseRegion(lines: List<String>): Region {
        val startPositions = mutableSetOf<Point>()
        val endPositions = mutableSetOf<Point>()
        val grid = Grid(lines) { row, col, c ->
            when (c) {
                '#' -> true
                '.' -> false
                '@' -> {
                    startPositions += Point(col, row)
                    false
                }
                'S' -> {
                    endPositions += Point(col, row)
                    false
                }
                else -> error("Unrecognized code: $c")
            }
        }
        return Region(grid, startPositions, endPositions)
    }

    private fun shortestPath(grid: Grid<Boolean>, from: Point, to: Set<Point>): Pair<Point, Int> {
        data class Dist(val point: Point, val distance: Int)
        val visited = mutableSetOf<Point>()
        val queue = ArrayDeque<Dist>()
        queue += Dist(from, 0)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current.point in visited) {
                continue
            }

            if (current.point in to) {
                return current.point to current.distance
            }

            visited += current.point
            grid.neighbors(grid[current.point]).forEach { neighbor ->
                if (!neighbor.value) {
                    queue += Dist(neighbor.toPoint(), current.distance + 1)
                }
            }
        }

        error("No path found")
    }

    private fun shortestPathSharedMoves(grid: Grid<Boolean>, from: List<Point>, to: Set<Point>): Int {
        data class Dist(
            val points: List<Point>,
            val distance: Int,
            val heuristic: Int,
        )

        val targets = from.map { point -> shortestPath(grid, point, to).first }

        val cachedDists = from.map { mutableMapOf<Point, Int>() }
        fun cachedShortestDist(index: Int, from: Point, to: Point): Int {
            val map = cachedDists[index]
            return map.getOrPut(from) { shortestPath(grid, from, setOf(to)).second }
        }

        fun heuristic(points: List<Point>): Int {
            return points.mapIndexed { index, point ->
                val target = targets[index]
                cachedShortestDist(index, point, target)
            }.max()
        }

        val visited = mutableSetOf<List<Point>>()
        val queue = PriorityQueue<Dist>(compareBy { it.distance + it.heuristic })
        queue += Dist(from, 0, heuristic(from))

        while (queue.isNotEmpty()) {
            val current = queue.poll()
            if (current.points in visited) {
                continue
            }

            if (to.containsAll(current.points)) {
                return current.distance
            }

            visited += current.points

            directions.forEach { dir ->
                val newPoints = current.points.map { point ->
                    val newPoint = point + dir.toPoint()
                    if (grid.withinBounds(newPoint) && !grid[newPoint].value) {
                        newPoint
                    } else {
                        point
                    }
                }

                if (newPoints != current.points) {
                    queue += Dist(newPoints, current.distance + 1, heuristic(newPoints))
                }
            }
        }

        error("No path found")
    }

    override fun solveLevel1(): Any {
        val regions = input.lines.split("").map { parseRegion(it) }

        return regions.map { region ->
            region.startPositions.sumOf { start -> shortestPath(region.grid, start, region.endPositions).second.toLong() }
        }.product()
    }

    override fun solveLevel2(): Any {
        val regions = input.lines.split("").map { parseRegion(it) }

        return regions.map { region ->
            shortestPathSharedMoves(region.grid, region.startPositions.toList(), region.endPositions).toLong()
                .also { println(it) }
        }.product()
    }
}
