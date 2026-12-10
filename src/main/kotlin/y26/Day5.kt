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


fun main() = solvePuzzle(year = 2026, day = 5) { Day5(it) }

class Day5(val input: Input) : Puzzle {

    sealed class Button(val op: (Int) -> Int) {
        class Append(val a: Int): Button({ i -> i * 10 + a })
        class Multiply(val a: Int): Button({ i -> i * a })
        class Divide(val a: Int): Button({ i -> i / a })
        class Replace(val a: Int, val b: Int): Button({ i ->
            i.toString(10)
                .replace(a.digitToChar(), b.digitToChar())
                .toInt(10)
        })
        object Octal: Button({ i ->
            var result = 0
            var j = i
            var place = 1
            while (j > 0) {
                val remainder = j and 7
                result += remainder * place
                place *= 10
                j = j shr 3
            }

            result
        })
        object Backspace: Button({ i -> i / 10 })

        companion object {
            fun parse(input: String): Button {
                val btn = input.removePrefix("[").removeSuffix("]")
                return when {
                    btn.startsWith("*") -> Multiply(btn.removePrefix("*").toInt())
                    btn.startsWith("/") -> Divide(btn.removePrefix("/").toInt())
                    "->" in btn -> Replace(btn[0].digitToInt(), btn[3].digitToInt())
                    btn == "oct" -> Octal
                    btn == "bksp" -> Backspace
                    else -> Append(btn.toInt())
                }
            }
        }
    }

    private fun parseButtons(line: String): List<Button> {
        return line.split(" ").map(Button::parse)
    }

    private fun reachable(a: Int, buttons: List<Button>): Set<Int> {
        return buttons.map { button ->
            button.op(a)
        }.toSet()
    }

    override fun solveLevel1(): Any {
        val buttons = parseButtons(input.lines[0])
        var numbers = setOf(0)
        repeat(3) {
           numbers = numbers.flatMap { reachable(it, buttons) }.toSet()
        }

        return numbers.sum()
    }

    override fun solveLevel2(): Any {
        val buttons = parseButtons(input.lines[0])
        val queue = mutableListOf(0)
        val visited = mutableSetOf(0)

        var i = 0
        while (i < queue.size) {
            val cur = queue[i]
            i++

            buttons.forEach { button ->
                val next = button.op(cur)
                if (next !in visited && next <= 9999) {
                    visited += next
                    queue += next
                }
            }
        }

        return visited.sum()
    }
}
