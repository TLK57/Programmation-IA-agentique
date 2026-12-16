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
        (0 until 3).forEach { assertEquals(Tile.Hole, row[it]) }
    }

    @Test
    fun varargConstructorKeepsOrder() {
        val row = Row(Tile.A, Tile.Hole, Tile.B)
        assertEquals(3, row.size())
        assertEquals(Tile.A, row[0])
        assertEquals(Tile.Hole, row[1])
        assertEquals(Tile.B, row[2])
    }

    @Test
    fun readOutsideRowReturnsOutOfSpace() {
        val row = Row(Tile.A, Tile.B)
        assertEquals(Tile.OutOfSpace, row[-1])
        assertEquals(Tile.OutOfSpace, row[2])
        assertEquals(Tile.OutOfSpace, row[100])
    }

    @Test
    fun setWithTile() {
        val row = Row(3)
        row[1] = Tile.C
        assertEquals(Row(Tile.Hole, Tile.C, Tile.Hole), row)
    }

    @Test
    fun setWithShortName() {
        val row = Row(3)
        row[2] = "E"
        assertEquals(Tile.E, row[2])
    }

    @Test
    fun setWithUnknownShortNameFails() {
        assertFailsWith<IllegalArgumentException> { Row(3)[0] = "Z" }
    }

    @Test
    fun setOutsideRowIsIgnored() {
        val row = Row(Tile.A, Tile.B)
        row[-1] = Tile.C
        row[2] = Tile.C
        assertEquals(Row(Tile.A, Tile.B), row)
    }

    @Test
    fun equalityDependsOnContent() {
        assertEquals(Row(Tile.A, Tile.B), Row(Tile.A, Tile.B))
        assertEquals(Row(Tile.A, Tile.B).hashCode(), Row(Tile.A, Tile.B).hashCode())
        assertNotEquals(Row(Tile.A, Tile.B), Row(Tile.B, Tile.A))
        assertNotEquals(Row(Tile.A), Row(Tile.A, Tile.A))
        assertEquals(Row(2), Row(Tile.Hole, Tile.Hole))
    }

    @Test
    fun toStringUsesTextNotation() {
        assertEquals("[A, H, B]", Row(Tile.A, Tile.Hole, Tile.B).toString())
        assertEquals("[H, H]", Row(2).toString())
    }

    @Test
    fun outOfSpaceRowAlwaysReturnsOutOfSpace() {
        val row = Row.outOfSpace()
        assertEquals(Tile.OutOfSpace, row[0])
        assertEquals(Tile.OutOfSpace, row[-1])
        assertEquals(Tile.OutOfSpace, row[5])
    }

    @Test
    fun outOfSpaceRowsAreEqual() {
        assertEquals(Row.outOfSpace(), Row.outOfSpace())
    }

    @Test
    fun writingInOutOfSpaceRowHasNoEffect() {
        val row = Row.outOfSpace()
        row[0] = Tile.A
        assertEquals(Tile.OutOfSpace, row[0])
    }
}
