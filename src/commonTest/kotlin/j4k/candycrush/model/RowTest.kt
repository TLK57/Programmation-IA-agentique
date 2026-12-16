package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class RowTest {

    @Test
    fun sizeConstructorFillsWithHoles() {
        val row = Row(3)
        assertEquals(3, row.size())
        assertEquals("[H, H, H]", row.toString())
    }

    @Test
    fun varargConstructorKeepsOrder() {
        val row = Row(Tile.A, Tile.Hole, Tile.B)
        assertEquals("[A, H, B]", row.toString())
    }

    @Test
    fun readingOutsideTheRowGivesOutOfSpace() {
        val row = Row(Tile.A, Tile.B)
        assertEquals(Tile.OutOfSpace, row[-1])
        assertEquals(Tile.OutOfSpace, row[2])
    }

    @Test
    fun setByTileAndByShortName() {
        val row = Row(3)
        row[0] = Tile.C
        row[2] = "E"
        assertEquals("[C, H, E]", row.toString())
    }

    @Test
    fun setByUnknownShortNameFails() {
        assertFailsWith<IllegalArgumentException> { Row(2)[0] = "Z" }
    }

    @Test
    fun writingOutsideTheRowIsIgnored() {
        val row = Row(2)
        row[5] = Tile.A
        assertEquals(Row(2), row)
    }

    @Test
    fun rowsWithSameContentAreEqual() {
        assertEquals(Row(Tile.A, Tile.B), Row(Tile.A, Tile.B))
        assertEquals(Row(Tile.A, Tile.B).hashCode(), Row(Tile.A, Tile.B).hashCode())
        assertNotEquals(Row(Tile.A, Tile.B), Row(Tile.B, Tile.A))
    }

    @Test
    fun outOfSpaceRowAlwaysReadsOutOfSpace() {
        val row = Row.outOfSpace()
        assertEquals(Tile.OutOfSpace, row[0])
        assertEquals(Tile.OutOfSpace, row[10])
        assertEquals(Row.outOfSpace(), Row.outOfSpace())
    }
}
