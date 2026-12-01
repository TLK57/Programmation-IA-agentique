package j4k.candycrush

import com.soywiz.korma.geom.Point
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Row
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CandyCrushLogicTest {

    @Test
    fun tileEnumContractAndHelpers() {
        assertEquals(
            listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.Wall, Tile.Hole, Tile.OutOfSpace),
            Tile.values().toList()
        )
        assertTrue(Tile.A.isTile())
        assertTrue(Tile.E.isTile())
        assertFalse(Tile.Wall.isTile())
        assertFalse(Tile.Hole.isTile())
        assertFalse(Tile.OutOfSpace.isTile())
        assertTrue(Tile.Hole.isNotTile())
        assertTrue(Tile.Hole.isHole())
        assertFalse(Tile.A.isHole())
        assertEquals("A", Tile.A.shortName())
        assertEquals("W", Tile.Wall.shortName())
        assertEquals("H", Tile.Hole.shortName())
        assertEquals("O", Tile.OutOfSpace.shortName())
        assertEquals(Tile.C, Tile.getTile("C"))
        assertFailsWith<IllegalArgumentException> { Tile.getTile("Z") }
    }

    @Test
    fun rowAndGameFieldNotationAndOutOfSpace() {
        val row = Row(Tile.A, Tile.Hole, Tile.B)
        assertEquals(3, row.size())
        assertEquals("[A, H, B]", row.toString())
        assertEquals(Tile.OutOfSpace, row[-1])
        assertEquals(Tile.OutOfSpace, row[3])
        assertEquals(Row.outOfSpace(), Row.outOfSpace())
        assertEquals(Tile.OutOfSpace, Row.outOfSpace()[0])

        val raw = """
            [A, B, H]
            [C,D,E]
        """.trimIndent()
        val field = GameField.fromString(raw)
        assertEquals(3, field.columnsSize)
        assertEquals(2, field.rowSize)
        assertEquals(Tile.B, field[1, 0])
        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[0, 5])
        assertEquals(Row.outOfSpace(), field[99])

        field[1][2] = "E"
        assertEquals(Tile.E, field[2, 1])

        val copy = field.clone()
        copy[0, 0] = Tile.Wall
        assertNotEquals(field[0, 0], copy[0, 0])

        assertEquals(listOf(Tile.A, Tile.C), field.getColumn(0))
        assertFailsWith<IllegalArgumentException> { field.getColumn(-1) }
        assertFailsWith<IllegalArgumentException> { field.getColumn(3) }
    }

    @Test
    fun surroundingsAndMatchesIncludingSixAndCrossings() {
        val field = GameField.fromString(
            """
            [A, A, A, A, A, A]
            [H, H, A, H, H, H]
            [B, C, A, D, E, B]
            """.trimIndent()
        )
        val mech = GameMechanics(field)
        val horiz6 = mech.getHorizontalSurroundings(Position(2, 0))
        assertEquals(6, horiz6.size)
        assertTrue(mech.isInRowWithThree(Position(2, 0)))
        assertFalse(mech.isInRowWithThree(Position(0, 1)))

        val connected = mech.getConnectedTiles(Position(2, 0))
        assertEquals(9, connected.size)
        assertEquals(Position(2, 0), connected.first().position)
    }

    @Test
    fun swapValidationAndDropAndRefillBottomUp() {
        val field = GameField.fromString(
            """
            [A, B, A]
            [C, A, D]
            [E, C, B]
            """.trimIndent()
        )
        val mech = GameMechanics(field)
        val before = field.toString()
        assertTrue(mech.isSwapAllowed(Position(1, 0), Position(1, 1)))
        assertEquals(before, field.toString())
        assertFalse(mech.isSwapAllowed(Position(0, 0), Position(2, 2)))

        val dropField = GameField.fromString(
            """
            [A, B]
            [H, C]
            [D, H]
            """.trimIndent()
        )
        val dropMech = GameMechanics(dropField)
        val moves = dropMech.dropAllToGround()
        assertEquals(2, moves.size)
        assertEquals("[H, H]
[A, B]
[D, C]", dropField.toString())

        val empties = dropMech.listEmptyCells()
        assertEquals(listOf(Position(0, 0), Position(1, 0)), empties)

        val insertMoves = dropMech.getNewTileMoves { col -> if (col == 0) Tile.E else Tile.A }
        dropMech.insert(insertMoves)
        assertEquals("[E, A]
[A, B]
[D, C]", dropField.toString())
    }

    @Test
    fun levelReserveExtractsFromBottomToTop() {
        val level = Level(
            levelData = "[A, B, C, D]
[E, A, B, C]",
            reserveData = "[B, D, E, A]
[A, B, D, E]"
        )
        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D, E, A]
[H, B, D, E]", level.reserve.toString())
    }

    @Test
    fun positionGridConversions() {
        val grid = PositionGrid(x = 100, y = 250, columns = 5, rows = 9, tileSize = 100)
        assertEquals(Point(300, 550), grid.getPosition(2, 3))
        assertEquals(Position(2, 3), grid.getField(350, 590))
        assertTrue(grid.isOnGrid(Position(4, 8)))
        assertFalse(grid.isOnGrid(Position(5, 0)))
    }

    @Test
    fun gameSessionScoringChainsAndVictoryPriorityOnLastMove() {
        val session = GameSession {
            Level(
                levelData = """
                    [B, A, C]
                    [A, B, A]
                    [D, E, B]
                """.trimIndent(),
                reserveData = """
                    [D, E, D]
                    [E, D, E]
                """.trimIndent(),
                maxMoves = 1,
                tileObjectives = listOf(Level.TileObjective(Tile.A, 3))
            )
        }
        val outcome = session.performSwap(Position(1, 0), Position(1, 1))
        assertTrue(outcome is GameSession.SwapOutcome.Valid)
        assertEquals(60, session.score)
        assertEquals(0, session.remainingMoves)
        assertEquals(0, session.getRemainingObjective(Tile.A))
        assertEquals(GameSession.Status.WON, session.status)
    }
}
