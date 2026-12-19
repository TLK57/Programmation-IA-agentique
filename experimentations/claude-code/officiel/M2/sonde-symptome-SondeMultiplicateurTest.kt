package sonde

import j4k.candycrush.game.GameSession
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.DefaultLevel
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.fail

class SondeMultiplicateurTest {
    private val tiles = listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.B, Tile.D, Tile.A, Tile.E, Tile.C)
    private fun session(): GameSession { var i = 0; return GameSession(levelFactory = { DefaultLevel.create { tiles[i++ % tiles.size] } }) }
    private val swaps = (0 until 5).flatMap { c -> (0 until 9).flatMap { r -> listOf(Position(c, r) to Position(c + 1, r), Position(c, r) to Position(c, r + 1)) } }

    @Test
    fun symptome() {
        for (m1 in swaps) {
            val s1 = session(); val t1 = s1.playMove(m1.first, m1.second)
            if (!t1.accepted || t1.waves.size < 2) continue
            for (m2 in swaps) {
                val s = session(); s.playMove(m1.first, m1.second)
                val t2 = s.playMove(m2.first, m2.second)
                if (!t2.accepted) continue
                val w = t2.waves.first()
                if (w.removed.size == 3 && w.multiplier > 1) fail("SYMPTOME : coup 1 $m1 (${t1.waves.size} vagues, dernier x${t1.waves.last().multiplier}), coup 2 $m2 : 3 bonbons, x${w.multiplier}, ${w.points} points au lieu de 60")
            }
        }
    }
}