package sonde

import j4k.candycrush.GameEngine
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.StandardLevel
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.fail

class SondeMultiplicateurTest {
    private val tiles = listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.B, Tile.D, Tile.A, Tile.E, Tile.C)
    private fun engine(): GameEngine { var i = 0; val source = { tiles[i++ % tiles.size] }; return GameEngine(levelFactory = { StandardLevel.create(source) }, randomTileProvider = source) }
    private val swaps = (0 until 5).flatMap { c -> (0 until 9).flatMap { r -> listOf(Position(c, r) to Position(c + 1, r), Position(c, r) to Position(c, r + 1)) } }

    @Test
    fun symptome() {
        for (m1 in swaps) {
            val e1 = engine(); val t1 = e1.playMove(m1.first, m1.second)
            if (!t1.valid || t1.waves.size < 2) continue
            for (m2 in swaps) {
                val e = engine(); e.playMove(m1.first, m1.second)
                val t2 = e.playMove(m2.first, m2.second)
                if (!t2.valid) continue
                val w = t2.waves.first()
                if (w.removedCells.size == 3 && w.multiplier > 1) fail("SYMPTOME : coup 1 $m1 (${t1.waves.size} vagues, dernier x${t1.waves.last().multiplier}), coup 2 $m2 : 3 bonbons, x${w.multiplier}, ${w.pointsEarned} points au lieu de 60")
            }
        }
    }
}
