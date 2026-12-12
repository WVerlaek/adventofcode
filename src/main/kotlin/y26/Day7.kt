package y26

import com.microsoft.z3.BoolExpr
import com.microsoft.z3.Context
import com.microsoft.z3.IntExpr
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import common.puzzle.solvePuzzle
import common.puzzle.Input
import common.puzzle.Puzzle
import common.datastructures.*
import common.ext.*
import common.util.*
import y21.Day23.State.Companion.target
import java.util.*
import kotlin.math.*
import kotlin.system.exitProcess

fun main() = solvePuzzle(year = 2026, day = 7) { Day7(it) }

class Day7(val input: Input) : Puzzle {

    sealed class Instruction(val id: String) {
        class At(id: String, val location: Point): Instruction(id)
        class Relative(id: String, val location: Point, val from: String): Instruction(id)
        class Between(id: String, val from: String, val to: String, val calc: (f: Point, t: Point) -> Point): Instruction(id)
    }

    private fun parseInput(lines: List<String>): List<Instruction> {
        return lines.map { line ->
            val id = line.substringBefore(" ")
            when {
                "at" in line -> {
                    val point = Point.parse(line.substringAfter("at "))
                    Instruction.At(id, point)
                }
                "between" in line -> {
                    // from - id - to
                    val (from, to) = line.substringAfter("between ").split(" and ")
                    Instruction.Between(id, from, to) { f, t -> (f + t) / 2 }
                }
                else -> {
                    val from = line.substringAfter("from ")
                    val point = Point.parse(line.substringAfter("is ").substringBefore(" from"))
                    Instruction.Relative(id, point, from)
                }
            }
        }
    }

    private fun Instruction.ids(): List<String> {
        return when (this) {
            is Instruction.Between -> listOf(id, from, to)
            is Instruction.Relative -> listOf(id, from)
            is Instruction.At -> listOf(id)
        }
    }

    private fun relevantIDs(instructions: List<Instruction>, id: String): Set<String> {
        val neighs = mutableMapOf<String, MutableSet<String>>()
        fun connect(a: String, b: String) {
            neighs.getOrPut(a) { mutableSetOf() }.add(b)
            neighs.getOrPut(b) { mutableSetOf() }.add(a)
        }
        instructions.forEach { instruction ->
            val ids = instruction.ids()
            for (i in ids.indices) {
                for (j in i + 1 until ids.size) {
                    connect(ids[i], ids[j])
                }
            }
        }

        val queue = mutableListOf(id)
        val visited = mutableSetOf<String>()

        var i = 0
        while (i < queue.size) {
            val id = queue[i]
            i++

            if (id in visited) {
                continue
            }
            visited += id

            queue += neighs.getValue(id)
        }

        return visited
    }

    private fun solve(instructions: List<Instruction>, target: String): Point {
        val ctx = Context()
        val constraints = mutableListOf<BoolExpr>()

        val relevantIds = relevantIDs(instructions, target)
        val idXs = mutableMapOf<String, RealExpr>()
        val idYs = mutableMapOf<String, RealExpr>()
        fun ensureID(id: String) {
            idXs[id]?.let { return }

            idXs[id] = ctx.mkRealConst("id_${id}_x")
            idYs[id] = ctx.mkRealConst("id_${id}_y")
        }

        instructions.filter { it.id in relevantIds }.forEach { instr ->
            ensureID(instr.id)
            when (instr) {
                is Instruction.Between -> {
                    ensureID(instr.from)
                    ensureID(instr.to)

                    // id == (from + to) / 2
                    constraints.addAll(listOf(
                        ctx.mkEq(
                            idXs.getValue(instr.id),
                            ctx.mkDiv(
                                ctx.mkAdd(
                                    idXs.getValue(instr.from),
                                    idXs.getValue(instr.to),
                                ),
                                ctx.mkReal(2),
                            ),
                        ),
                        ctx.mkEq(
                            idYs.getValue(instr.id),
                            ctx.mkDiv(
                                ctx.mkAdd(
                                    idYs.getValue(instr.from),
                                    idYs.getValue(instr.to),
                                ),
                                ctx.mkReal(2),
                            ),
                        ),
                    ))
                }
                is Instruction.At -> {
                    constraints.addAll(listOf(
                        ctx.mkEq(idXs.getValue(instr.id), ctx.mkInt(instr.location.x)),
                        ctx.mkEq(idYs.getValue(instr.id), ctx.mkInt(instr.location.y)),
                    ))
                }
                is Instruction.Relative -> {
                    ensureID(instr.from)
                    constraints.addAll(listOf(
                        ctx.mkEq(idXs.getValue(instr.id), ctx.mkAdd(idXs.getValue(instr.from), ctx.mkInt(instr.location.x))),
                        ctx.mkEq(idYs.getValue(instr.id), ctx.mkAdd(idYs.getValue(instr.from), ctx.mkInt(instr.location.y))),
                    ))
                }
            }
        }

        val solver = ctx.mkSolver()
        constraints.forEach { solver.add(it) }

        val result = solver.check()
        if (result != Status.SATISFIABLE) {
            error("Solving error: $result")
        }

        val model = solver.model
        val x = model.eval(idXs.getValue(target), true)
        val y = model.eval(idYs.getValue(target), true)
        return Point(x.toString().toInt(), y.toString().toInt())
    }

    override fun solveLevel1(): Any {
        val instructions = parseInput(input.lines)
        val location = solve(instructions, "SHOVEL")
        return "${location.x},${location.y}"
    }

    override fun solveLevel2(): Any {
        val instructions = parseInput(input.lines)
        val location = solve(instructions, "X")
        return "${location.x},${location.y}"
    }
}
