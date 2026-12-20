package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import kotlin.test.*

class GameMechanicsTest {
    @Test fun horizontalRunsOfThreeAndSix() {
        val game = GameMechanics(GameField.fromString("[A, A, A, B, B, B]\n[C, D, E, A, C, D]"))
        assertEquals(3, game.getHorizontalSurroundings(Position(1, 0)).size)
        assertEquals(6, game.getHorizontalSurroundings(Position(0, 0)).size + game.getHorizontalSurroundings(Position(3, 0)).size)
        val six = GameMechanics(GameField.fromString("[A, A, A, A, A, A]")).getHorizontalSurroundings(Position(3, 0))
        assertEquals(6, six.size)
        assertTrue(game.isInRowWithThree(Position(1, 0)))
    }

    @Test fun verticalCrossAndHole() {
        val game = GameMechanics(GameField.fromString("[H, A, H]\n[A, A, A]\n[H, A, H]\n[H, A, H]\n[H, A, H]\n[H, A, H]"))
        assertEquals(6, game.getVerticalSurroundings(Position(1, 2)).size)
        assertEquals(9, game.getConnectedTiles(Position(1, 1)).size)
        assertEquals(1, game.getHorizontalSurroundings(Position(0, 0)).size)
        assertFalse(game.isInRowWithThree(Position(0, 0)))
        assertTrue(game.getConnectedTiles(Position(0, 0)).isEmpty())
        game.removeTile(Position(1, 2))
        assertEquals(Tile.Hole, game.field[1, 2])
        assertFalse(game.isInRowWithThree(Position(1, 2)))
    }

    @Test fun swapsAndValidatesWithoutChangingBoard() {
        val game = GameMechanics(GameField.fromString("[A, B, A]\n[C, A, D]\n[E, D, E]"))
        val a = Position(1, 0); val b = Position(1, 1)
        val before = game.field.toString()
        assertTrue(game.isSwapAllowed(a, b))
        assertEquals(before, game.field.toString())
        game.swapTiles(a, b)
        assertEquals(Tile.A, game.field[a])
    }
}
