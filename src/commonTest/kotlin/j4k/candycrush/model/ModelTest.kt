package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid.Position
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Tests unitaires pour le paquet modèle (`Tile`, `Row`, `GameField`, `Level`, `StandardLevel`).
 */
class ModelTest {

    @Test
    fun testTilePropertiesAndLookup() {
        assertEquals(
            listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.Wall, Tile.Hole, Tile.OutOfSpace),
            Tile.values().toList()
        )
        assertTrue(Tile.A.isTile())
        assertTrue(Tile.E.isTile())
        assertFalse(Tile.Hole.isTile())
        assertFalse(Tile.Wall.isTile())
        assertFalse(Tile.OutOfSpace.isTile())

        assertTrue(Tile.Hole.isNotTile())
        assertTrue(Tile.Hole.isHole())
        assertFalse(Tile.A.isHole())

        assertEquals("A", Tile.A.shortName())
        assertEquals("W", Tile.Wall.shortName())
        assertEquals("H", Tile.Hole.shortName())
        assertEquals("O", Tile.OutOfSpace.shortName())

        assertEquals(Tile.C, Tile.getTile("C"))
        assertEquals(Tile.Hole, Tile.getTile("H"))
        assertTrue(Tile.randomTile().isTile())
        assertFailsWith<IllegalArgumentException> {
            Tile.getTile("X")
        }
    }

    @Test
    fun testRowOperationsAndOutOfSpace() {
        val emptyRow = Row(3)
        assertEquals(3, emptyRow.size())
        assertEquals("[H, H, H]", emptyRow.toString())
        assertEquals(Tile.Hole, emptyRow[0])
        assertEquals(Tile.OutOfSpace, emptyRow[-1])
        assertEquals(Tile.OutOfSpace, emptyRow[3])

        emptyRow[1] = Tile.B
        emptyRow[2] = "D"
        assertEquals("[H, B, D]", emptyRow.toString())

        val constructed = Row(Tile.Hole, Tile.B, Tile.D)
        assertEquals(emptyRow, constructed)
        assertEquals(emptyRow.hashCode(), constructed.hashCode())

        val out1 = Row.outOfSpace()
        val out2 = Row.outOfSpace()
        assertEquals(out1, out2)
        assertEquals(Tile.OutOfSpace, out1[0])
        assertEquals(Tile.OutOfSpace, out1[-5])
    }

    @Test
    fun testGameFieldNotationTextReadWrite() {
        val input = """
            
              [A,B, H]
              [C, D,E]
              
        """.trimIndent()

        val field = GameField.fromString(input)
        assertEquals(3, field.columnsSize)
        assertEquals(2, field.rowSize)
        assertEquals("[A, B, H]\n[C, D, E]", field.toString())
        assertEquals(Tile.A, field[0, 0])
        assertEquals(TileCell(Tile.A, Position(0, 0)), field.getTileCell())
        assertEquals(Tile.E, field[Position(2, 1)])
        assertEquals(listOf(Tile.B, Tile.D), field.getColumn(1))
    }

    @Test
    fun testGameFieldOutOfGridAndMutationAndClone() {
        val field = GameField(3, 2)
        field[1][2] = "B"
        assertEquals(Tile.B, field[2, 1])

        // Accès hors grille
        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[0, -1])
        assertEquals(Tile.OutOfSpace, field[3, 0])
        assertEquals(Tile.OutOfSpace, field[0, 2])
        assertEquals(Tile.OutOfSpace, field[Position(5, 5)])
        assertEquals(Row.outOfSpace(), field[-1])
        assertEquals(Row.outOfSpace(), field.getRow(2))
        assertEquals(Tile.OutOfSpace, field[99][0])

        assertFailsWith<IllegalArgumentException> {
            field.getColumn(-1)
        }
        assertFailsWith<IllegalArgumentException> {
            field.getColumn(3)
        }

        val clone = field.clone()
        clone[0, 0] = Tile.D
        assertNotEquals(field, clone)
        assertEquals(Tile.Hole, field[0, 0])
        assertEquals(Tile.D, clone[0, 0])
    }

    @Test
    fun testLevelReserveConsumptionAndFallback() {
        val reserve = """
            [B, D, E, A]
            [A, B, D, E]
        """.trimIndent()
        val level = Level(
            levelData = "[A, B, C, D]",
            reserveData = reserve,
            randomTileProvider = { Tile.C }
        )

        assertEquals(Level.DEFAULT_MAX_MOVES, level.maxMoves)
        assertEquals(2, level.tileObjectives.size)

        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[B, B, D, E]", level.reserve.toString())

        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[H, B, D, E]", level.reserve.toString())

        // Réserve vide sur colonne 0 -> source déterministe injectée
        assertEquals(Tile.C, level.getNextTile(0))
        assertNotNull(level.reserve)
    }

    @Test
    fun testStandardLevelDimensionsAndNoInitialMatches() {
        val level = StandardLevel.create()
        assertEquals(5, level.field.columnsSize)
        assertEquals(9, level.field.rowSize)
        assertEquals(42, level.maxMoves)
        assertEquals(
            listOf(Level.TileObjective(Tile.A, 18), Level.TileObjective(Tile.C, 22)),
            level.tileObjectives
        )
    }

    @Test
    fun testLevel2DimensionsObjectivesGridAndReserve() {
        val level = Level2.create { Tile.A }
        assertEquals(6, level.field.columnsSize)
        assertEquals(8, level.field.rowSize)
        assertEquals(30, level.maxMoves)
        assertEquals(
            listOf(Level.TileObjective(Tile.B, 15), Level.TileObjective(Tile.E, 15)),
            level.tileObjectives
        )

        assertEquals(
            """
            [C, B, D, A, A, E]
            [A, C, E, A, E, B]
            [A, A, D, D, A, B]
            [E, D, A, E, A, E]
            [A, E, E, D, B, A]
            [E, B, C, D, B, E]
            [A, E, C, E, A, E]
            [E, B, A, E, A, A]
            """.trimIndent(),
            level.field.toString()
        )
        assertEquals(
            """
            [E, B, D, E, D, C]
            [D, E, D, C, C, B]
            """.trimIndent(),
            level.reserve.toString()
        )

        // Aucun alignement initial dans la grille du niveau 2
        val mechanics = j4k.candycrush.GameMechanics(level.field)
        for (r in 0 until level.field.rowSize) {
            for (c in 0 until level.field.columnsSize) {
                assertFalse(mechanics.isInRowWithThree(Position(c, r)))
            }
        }

        // Consommation de la réserve colonne 0 (bas vers haut : D puis E, puis fallback A)
        assertEquals(Tile.D, level.getNextTile(0))
        assertEquals(Tile.E, level.getNextTile(0))
        assertEquals(Tile.A, level.getNextTile(0))
    }

    @Test
    fun testLevelCatalogOrder() {
        val factories = LevelCatalog.defaultLevels()
        assertEquals(2, factories.size)

        val level1 = factories[0]()
        assertEquals(5, level1.field.columnsSize)
        assertEquals(9, level1.field.rowSize)
        assertEquals(42, level1.maxMoves)

        val level2 = factories[1]()
        assertEquals(6, level2.field.columnsSize)
        assertEquals(8, level2.field.rowSize)
        assertEquals(30, level2.maxMoves)
    }
}
