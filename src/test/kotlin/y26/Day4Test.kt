package y26

import common.puzzle.Input
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day4Test {
    private val sample = Input("""
rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???
    """.trimIndent())

    private val day = Day4(sample)

    @Test
    fun solveLevel1() {
        assertEquals(16, day.solveLevel1())
    }

    @Test
    fun solveLevel2() {
         assertEquals(16, Day4(Input("""
             rro??
             ?g
             ?g???
             ??r?????
             ??g?
             ??
             yy?v?o
             ???v
             b?g??
             ?y??v?or
             ????r?o
             ??
             ?????
             ?r??v?r
         """.trimIndent())).solveLevel2())
    }
}
