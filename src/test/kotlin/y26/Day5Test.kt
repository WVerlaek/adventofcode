package y26

import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day5Test {
    private val sample = Input("""
[9] [*9] [/2] [1->9] [oct] [bksp]
    """.trimIndent())

    private val day = Day5(sample)

    @Test
    fun solveLevel1() {
        assertEquals(4268, day.solveLevel1())
    }

    @Test
    fun solveLevel2() {
         assertEquals(35332647, day.solveLevel2())
    }

    @Test
    fun testOctal() {
        listOf(
            0 to 0,
            7 to 7,
            8 to 10,
            15 to 17,
            123 to 173,
            173 to 255,
        ).forEach { (i, expect) ->
            val actual = Day5.Button.Octal.op(i)
            assertEquals(expect, actual)
        }
    }
}
