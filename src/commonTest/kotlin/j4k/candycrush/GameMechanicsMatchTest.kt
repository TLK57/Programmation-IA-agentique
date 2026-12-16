package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameMechanicsMatchTest {
    @Test
    fun findsHorizontalMatchesOfThreeAndSix() {
        val three = GameMechanics(GameField.fromString("[A, A, A, B]\n[B, C, D, E]"))
        assertEquals(
            listOf(TileCell(Tile.A, Position(0, 0)), TileCell(Tile.A, Position(1, 0)), TileCell(Tile.A, Position(2, 0))),
            three.getHorizontalSurroundings(Position(1, 0))
        )
        assertTrue(three.isInRowWithThree(Position(1, 0)))

        val six = GameMechanics(GameField.fromString("[A, A, A, A, A, A]"))
        assertEquals(6, six.getHorizontalSurroundings(Position(4, 0)).size)
        assertEquals(6, six.getConnectedTiles(Position(4, 0)).size)
    }

    @Test
    fun findsVerticalMatchesFromTopToBottom() {
        val mechanics = GameMechanics(GameField.fromString("[A, B]\n[A, C]\n[A, D]\n[B, E]"))

        assertEquals(
            listOf(TileCell(Tile.A, Position(0, 0)), TileCell(Tile.A, Position(0, 1)), TileCell(Tile.A, Position(0, 2))),
            mechanics.getVerticalSurroundings(Position(0, 1))
        )
        assertTrue(mechanics.isInRowWithThree(Position(0, 2)))
        assertEquals(3, mechanics.getConnectedTiles(Position(0, 1)).size)
    }

    @Test
    fun crossingAlignmentReturnsVerticalThenHorizontalIncludingCrossingTwice() {
        val mechanics = GameMechanics(
            GameField.fromString(
                """
                    [B, A, C]
                    [A, A, A]
                    [D, A, E]
                """.trimIndent()
            )
        )
        val connected = mechanics.getConnectedTiles(Position(1, 1))

        assertEquals(
            listOf(
                Position(1, 0), Position(1, 1), Position(1, 2),
                Position(0, 1), Position(1, 1), Position(2, 1)
            ),
            connected.map { it.position }
        )
    }

    @Test
    fun holesAndOtherNonCandyTilesNeverMatch() {
        val field = GameField.fromString("[A, A, H, A, A]\n[W, O, B, C, D]")
        val mechanics = GameMechanics(field)

        assertEquals(listOf(TileCell(Tile.Hole, Position(2, 0))), mechanics.getHorizontalSurroundings(Position(2, 0)))
        assertEquals(emptyList(), mechanics.getConnectedTiles(Position(2, 0)))
        assertFalse(mechanics.isInRowWithThree(Position(0, 0)))
        assertEquals(listOf(TileCell(Tile.Wall, Position(0, 1))), mechanics.getHorizontalSurroundings(Position(0, 1)))
        assertFalse(mechanics.isInRowWithThree(Position(0, 1)))
    }

    @Test
    fun swappingRemovesTilesAndChecksAllowedSwapsWithoutChangingGrid() {
        val field = GameField.fromString("[A, B, A]\n[C, A, D]")
        val mechanics = GameMechanics(field)
        val before = field.toString()

        assertTrue(mechanics.isSwapAllowed(Position(1, 0), Position(1, 1)))
        assertEquals(before, field.toString())
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(1, 1)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(2, 0)))

        mechanics.swapTiles(Position(1, 0), Position(1, 1))
        assertEquals(Tile.A, field[1, 0])
        assertEquals(Tile.B, field[1, 1])
        mechanics.removeTile(Position(1, 1))
        assertEquals(Tile.Hole, field[1, 1])
    }

    @Test
    fun swapsContainingHolesAreNotAllowed() {
        val mechanics = GameMechanics(GameField.fromString("[A, H, A]"))

        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(1, 0)))
        assertFalse(mechanics.isSwapAllowed(Position(1, 0), Position(2, 0)))
    }
}
