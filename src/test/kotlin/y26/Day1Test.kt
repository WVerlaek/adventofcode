package y26

import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day1Test {
    private val sample = Input("""
57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
    """.trimIndent())

    private val day = Day1(sample)

    @Test
    fun solveLevel1() {
        assertEquals(186276, day.solveLevel1())
    }

    @Test
    fun solveLevel2() {
         assertEquals(193050, day.solveLevel2())
    }
}
