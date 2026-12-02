package y26

import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day2Test {
    private val sample = Input("""
obbvb
    """.trimIndent())

    private val day = Day2(sample)

    @Test
    fun solveLevel1() {
        assertEquals(16, day.solveLevel1())
    }

    @Test
    fun solveLevel2() {
         assertEquals(32, Day2(Input("rybryb")).solveLevel2())
    }
}
