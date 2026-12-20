package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameSessionTest {

    private fun cyclingTiles(vararg tiles: Tile): () -> Tile {
        var index = 0
        return {
            val tile = tiles[index % tiles.size]
            index++
            tile
        }
    }

    @Test
    fun vagueSimpleCalculePointsDecrementeCoupsEtMetAJourObjectifs() {
        val level = Level(
            levelData = """
                [A, B, A, A]
                [C, A, D, E]
            """.trimIndent(),
            reserveData = """
                [E, D, C, B]
            """.trimIndent(),
            maxMoves = 5,
            objectives = listOf(
                Level.TileObjective(Tile.A, 5),
                Level.TileObjective(Tile.C, 2)
            ),
            randomTileProvider = cyclingTiles(Tile.B, Tile.C, Tile.D, Tile.E)
        )
        val session = GameSession(level)

        val result = session.playMove(Position(1, 0), Position(1, 1))

        assertTrue(result.valid)
        assertEquals(1, result.waves.size)
        assertEquals(1, result.waves[0].multiplier)
        assertEquals(4, result.waves[0].removedCells.size)
        assertEquals(80, result.waves[0].points)
        assertEquals(80, session.score)
        assertEquals(4, session.movesLeft)
        assertEquals(1, session.remainingObjective(Tile.A))
        assertEquals(2, session.remainingObjective(Tile.C))
        assertEquals(GameStatus.PLAYING, session.status)
    }

    @Test
    fun coupInvalideNeChangeNiScoreNiCoupsNiGrille() {
        val level = Level(
            levelData = """
                [A, B, C]
                [D, E, A]
            """.trimIndent(),
            maxMoves = 10,
            objectives = listOf(Level.TileObjective(Tile.A, 3))
        )
        val session = GameSession(level)
        val before = level.field.toString()

        val result = session.playMove(Position(0, 0), Position(1, 0))

        assertFalse(result.valid)
        assertTrue(result.waves.isEmpty())
        assertEquals(0, session.score)
        assertEquals(10, session.movesLeft)
        assertEquals(before, level.field.toString())
        assertEquals(GameStatus.PLAYING, session.status)
    }

    @Test
    fun croisementEnLCompteChaqueBonbonUneFoisAvecMultiplicateurDeux() {
        val level = Level(
            levelData = """
                [D, A, E]
                [D, A, E]
                [A, B, A]
                [E, A, D]
            """.trimIndent(),
            maxMoves = 10,
            objectives = listOf(Level.TileObjective(Tile.A, 10)),
            randomTileProvider = cyclingTiles(Tile.C, Tile.D, Tile.E, Tile.B)
        )
        val session = GameSession(level)

        // Échange (1, 2) <-> (1, 3) : forme un T de 5 bonbons A (3 horizontaux + 3 verticaux)
        val result = session.playMove(Position(1, 2), Position(1, 3))

        assertTrue(result.valid)
        assertEquals(5, result.waves[0].removedCells.size)
        assertEquals(2, result.waves[0].multiplier)
        assertEquals(5 * 20 * 2, result.waves[0].points)
        assertEquals(5, session.collectedCount(Tile.A))
        assertEquals(5, session.remainingObjective(Tile.A))
    }

    @Test
    fun deuxAlignementsPourLesDeuxBonbonsEchangesDonnentMultiplicateurDeux() {
        val level = Level(
            levelData = """
                [A, A, B, A]
                [C, D, D, B]
                [E, C, E, B]
            """.trimIndent(),
            maxMoves = 10,
            objectives = listOf(
                Level.TileObjective(Tile.A, 3),
                Level.TileObjective(Tile.B, 3)
            ),
            randomTileProvider = cyclingTiles(Tile.C, Tile.D, Tile.E, Tile.A)
        )
        val session = GameSession(level)

        // Échange (2, 0) B <-> (3, 0) A : forme un alignement de A et un alignement de B
        val result = session.playMove(Position(2, 0), Position(3, 0))

        assertTrue(result.valid)
        assertEquals(2, result.waves[0].multiplier)
        assertEquals(6, result.waves[0].removedCells.size)
        assertEquals(6 * 20 * 2, result.waves[0].points)
        assertEquals(GameStatus.WON, result.status)
    }

    @Test
    fun reactionsEnChaineAugmententLeMultiplicateurPuisLeReinitialisentAuCoupSuivant() {
        val level = Level(
            levelData = """
                [B, D, D]
                [A, C, A]
                [B, A, C]
                [C, A, B]
            """.trimIndent(),
            reserveData = """
                [E, E, E]
                [B, D, E]
            """.trimIndent(),
            maxMoves = 5,
            objectives = listOf(
                Level.TileObjective(Tile.A, 3),
                Level.TileObjective(Tile.B, 3),
                Level.TileObjective(Tile.D, 10)
            ),
            // 3 premiers tirages (vague 2 col 0 + vague 3 col 0) = D, D, D ; suivants = B, E, A
            randomTileProvider = cyclingTiles(Tile.D, Tile.D, Tile.D, Tile.B, Tile.E, Tile.A)
        )
        val session = GameSession(level)

        // Coup 1 : vague 1 = 3 A (x1 = 60), vague 2 = 3 B (x2 = 120), vague 3 = 3 D (x3 = 180)
        val move1 = session.playMove(Position(1, 1), Position(1, 2))

        assertTrue(move1.valid)
        assertEquals(3, move1.waves.size)
        assertEquals(listOf(1, 2, 3), move1.waves.map { it.multiplier })
        assertEquals(listOf(60, 120, 180), move1.waves.map { it.points })
        assertEquals(360, session.score)
        assertEquals(0, session.remainingObjective(Tile.A))
        assertEquals(0, session.remainingObjective(Tile.B))
        assertEquals(7, session.remainingObjective(Tile.D))
        assertEquals(GameStatus.PLAYING, session.status)

        // Coup 2 : échange (0, 2) E <-> (0, 3) C qui aligne 3 C en ligne 2, multiplicateur réinitialisé à x1
        val move2 = session.playMove(Position(0, 2), Position(0, 3))
        assertTrue(move2.valid)
        assertEquals(1, move2.waves[0].multiplier)
        assertEquals(60, move2.waves[0].points)
        assertEquals(420, session.score)
        assertEquals(3, session.movesLeft)
    }

    @Test
    fun victoireQuandObjectifsAtteintsEtCompteurNeDescendPasSousZero() {
        val level = Level(
            levelData = """
                [A, B, A, A]
                [C, A, D, E]
            """.trimIndent(),
            maxMoves = 10,
            objectives = listOf(Level.TileObjective(Tile.A, 2)),
            randomTileProvider = cyclingTiles(Tile.B, Tile.C, Tile.D, Tile.E)
        )
        val session = GameSession(level)

        val result = session.playMove(Position(1, 0), Position(1, 1))

        assertTrue(result.valid)
        assertEquals(4, session.collectedCount(Tile.A))
        assertEquals(0, session.remainingObjective(Tile.A))
        assertEquals(GameStatus.WON, result.status)
    }

    @Test
    fun victoireAuDernierCoupLemporteSurLaDefaite() {
        val level = Level(
            levelData = """
                [A, B, A, A]
                [C, A, D, E]
            """.trimIndent(),
            maxMoves = 1,
            objectives = listOf(Level.TileObjective(Tile.A, 3)),
            randomTileProvider = cyclingTiles(Tile.B, Tile.C, Tile.D, Tile.E)
        )
        val session = GameSession(level)

        val result = session.playMove(Position(1, 0), Position(1, 1))

        assertTrue(result.valid)
        assertEquals(0, session.movesLeft)
        assertEquals(0, session.remainingObjective(Tile.A))
        assertTrue(session.isWon())
        assertFalse(session.isLost())
        assertEquals(GameStatus.WON, result.status)
        assertEquals(GameStatus.WON, session.status)
    }

    @Test
    fun defaiteQuandPlusAucunCoupEtObjectifNonAtteint() {
        val level = Level(
            levelData = """
                [A, B, A, A]
                [C, A, D, E]
            """.trimIndent(),
            maxMoves = 1,
            objectives = listOf(
                Level.TileObjective(Tile.A, 3),
                Level.TileObjective(Tile.C, 2)
            ),
            randomTileProvider = cyclingTiles(Tile.B, Tile.C, Tile.D, Tile.E)
        )
        val session = GameSession(level)

        val result = session.playMove(Position(1, 0), Position(1, 1))

        assertTrue(result.valid)
        assertEquals(0, session.movesLeft)
        assertEquals(0, session.remainingObjective(Tile.A))
        assertEquals(2, session.remainingObjective(Tile.C))
        assertFalse(session.isWon())
        assertTrue(session.isLost())
        assertEquals(GameStatus.LOST, result.status)
        assertEquals(GameStatus.LOST, session.status)

        // Aucun coup supplémentaire ne peut être joué après la défaite
        assertFalse(session.canStartMove(Position(0, 0), Position(0, 1)))
    }

    @Test
    fun restartRestaureGrilleReserveScoreCoupsEtObjectifs() {
        val level = Level.defaultLevel()
        val initialFieldText = level.field.toString()
        val initialReserveText = level.reserve.toString()
        val session = GameSession(level)

        // Joue un coup valide sur le niveau officiel : (2, 1) C <-> (2, 0) A forme 3 C verticaux?
        // Vérifions : col 2 a A(0), C(1), C(2), E(3), C(4) -> échange (2, 3) E <-> (2, 4) C -> 3 C en (2,1),(2,2),(2,3)
        val move = session.playMove(Position(2, 3), Position(2, 4))
        assertTrue(move.valid)
        assertTrue(session.score > 0)
        assertEquals(41, session.movesLeft)

        session.restart()

        assertEquals(initialFieldText, level.field.toString())
        assertEquals(initialReserveText, level.reserve.toString())
        assertEquals(0, session.score)
        assertEquals(42, session.movesLeft)
        assertEquals(18, session.remainingObjective(Tile.A))
        assertEquals(22, session.remainingObjective(Tile.C))
        assertEquals(GameStatus.PLAYING, session.status)
    }

    @Test
    fun shuffleProduitUneGrilleSansAlignementEtReinitialiseLesCompteurs() {
        val level = Level.defaultLevel()
        val session = GameSession(level)
        val move = session.playMove(Position(2, 3), Position(2, 4))
        assertTrue(move.valid)

        session.shuffle(cyclingTiles(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E))

        assertEquals(0, session.score)
        assertEquals(42, session.movesLeft)
        assertEquals(18, session.remainingObjective(Tile.A))
        assertEquals(22, session.remainingObjective(Tile.C))
        assertEquals(GameStatus.PLAYING, session.status)

        for (row in 0 until level.field.rowSize) {
            for (col in 0 until level.field.columnsSize) {
                val pos = Position(col, row)
                assertTrue(level.field[pos].isTile())
                assertFalse(
                    session.mechanics.isInRowWithThree(pos),
                    "Aucun alignement initial ne doit exister en $pos"
                )
            }
        }
    }
}
