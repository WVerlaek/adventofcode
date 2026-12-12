package y26

import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day8Test {
    private val sample = Input("""
Seed: abcde
Password start: 60
Password length: 8
    """.trimIndent())

    private val day = Day8(sample)

    @Test
    fun solveLevel1() {
        assertEquals("dceacbed", day.solveLevel1())
    }

    @Test
    fun solveLevel2() {
         assertEquals("edebcaac", day.solveLevel2())
    }

    @Test
    fun testN() {
        val seed = "abcde"
        mapOf(
            0 to listOf(5),
            1 to listOf(6, 7),
            2 to listOf(8, 9, 10),
            3 to listOf(11, 12, 13, 14),
            4 to listOf(15, 16, 17, 18, 19),
            5 to listOf(20, 21, 22, 23, 24, 25),
            6 to listOf(26, 27, 28, 29, 30, 31, 32),
            7 to listOf(33, 34, 35, 36, 37, 38, 39, 40),
            8 to listOf(41, 42, 43, 44, 45, 46, 47, 48, 49),
            9 to listOf(50, 51, 52, 53, 54, 55, 56, 57, 58, 59),
        ).forEach { (n, ints) ->
            ints.forEach { i ->
                val actual = day.n(seed, i.toLong())
                assertEquals(n.toLong(), actual) { "Expected n($i) to be $n" }
            }
        }
    }

    @Test
    fun testNStart() {
        assertEquals(0, day.nStart(0))
        assertEquals(1, day.nStart(1))
        assertEquals(3, day.nStart(2))
        assertEquals(6, day.nStart(3))
    }
}
