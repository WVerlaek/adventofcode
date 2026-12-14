package y26

import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day9Test {
    @Test
    fun solveLevel1() {
        assertEquals(290521L, Day9(Input("""
...#..
......
F...F.
L..7..
......
...#..
    """.trimIndent())).solveLevel1())
        assertEquals(1853455L, Day9(Input("""
F7F-.....7
|||F..|L..
..||FJL-..
...LJF-..J
L..7#L..-7
F..JF-.F7|
|F7#L..|||
|||F...JLJ
||||..---7
LJLJL----J
    """.trimIndent())).solveLevel1())
    }

    @Test
    fun solveLevel2() {
        assertEquals(662985L, Day9(Input("""
...#..
......
F...F.
L..7..
......
...#..
    """.trimIndent())).solveLevel2())
        assertEquals(2663193L, Day9(Input("""
F7F-.....7
|||F..|L..
..||FJL-..
...LJF-..J
L..7#L..-7
F..JF-.F7|
|F7#L..|||
|||F...JLJ
||||..---7
LJLJL----J
    """.trimIndent())).solveLevel2())
    }
}
