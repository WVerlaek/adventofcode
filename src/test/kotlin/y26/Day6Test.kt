package y26

import common.datastructures.Point
import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day6Test {
    private val sample = Input("""
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
    """.trimIndent())

    private val day = Day6(sample)

    @Test
    fun solveLevel1() {
        assertEquals(6, day.solveLevel1())
    }

    @Test
    fun solveLevel2() {
         assertEquals(Point(12, 22), day.solveLevel2WithOptions(mapOf(
             1 to Point(11, 20),
             2 to Point(10, 22),
             3 to Point(12, 20),
         ), 7))
    }
}
