package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LevelTest {

    @Test
    fun exempleDeReserveSection72() {
        val level = Level(
            levelData = "[A, B, C, D]",
            reserveData = """
                [B, D, E, A]
                [A, B, D, E]
            """.trimIndent(),
            randomTileProvider = { Tile.C }
        )

        assertEquals(Tile.A, level.getNextTile(column = 0))
        assertEquals(Tile.B, level.getNextTile(column = 0))
        assertEquals("[H, D, E, A]\n[H, B, D, E]", level.reserve.toString())

        // Une fois la colonne de réserve épuisée, le fournisseur de secours est utilisé
        assertEquals(Tile.C, level.getNextTile(column = 0))
    }

    @Test
    fun niveauAvecDeuxParametresUtiliseLesValeursParDefautSection46() {
        val level = Level(
            levelData = Level.DEFAULT_LEVEL_DATA,
            reserveData = Level.DEFAULT_RESERVE_DATA
        )

        assertEquals(5, level.field.columnsSize)
        assertEquals(9, level.field.rowSize)
        assertNotNull(level.reserve)
        assertEquals(5, level.reserve!!.columnsSize)
        assertEquals(2, level.reserve!!.rowSize)
        assertEquals(42, level.maxMoves)
        assertEquals(
            listOf(
                Level.TileObjective(Tile.A, 18),
                Level.TileObjective(Tile.C, 22)
            ),
            level.objectives
        )
    }

    @Test
    fun niveauOfficielDefaultLevelContientGrilleEtReserveExactes() {
        val level = Level.defaultLevel()

        assertEquals(
            """
            [D, B, A, B, D]
            [B, E, C, A, B]
            [B, E, C, C, B]
            [C, C, E, C, D]
            [B, B, C, A, D]
            [A, C, B, E, E]
            [D, E, E, B, A]
            [E, D, A, E, C]
            [E, A, D, C, B]
            """.trimIndent(),
            level.field.toString()
        )
        assertEquals("[E, C, B, A, D]\n[D, A, E, C, B]", level.reserve.toString())
    }

    @Test
    fun sansReserveGetNextTileRenvoieUnBonbonValide() {
        val level = Level(levelData = "[A, B]")

        assertNull(level.reserve)
        repeat(10) {
            assertTrue(level.getNextTile(column = 0).isTile())
        }
    }
}
