package sonde

import j4k.candycrush.GameSession
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.fail

class SondeMultiplicateurTest {
    private val grid = "[D,B,A,B,D]\n[B,E,C,A,B]\n[B,E,C,C,B]\n[C,C,E,C,D]\n[B,B,C,A,D]\n[A,C,B,E,E]\n[D,E,E,B,A]\n[E,D,A,E,C]\n[E,A,D,C,B]"
    private val reserve = "[E,C,B,A,D]\n[D,A,E,C,B]"
    private val tiles = listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.B, Tile.D, Tile.A, Tile.E, Tile.C)
    private fun session(): GameSession { var i = 0; return GameSession(Level(grid, reserve), tileStore = { tiles[i++ % tiles.size] }) }
    private val swaps = (0 until 5).flatMap { c -> (0 until 9).flatMap { r -> listOf(Position(c, r) to Position(c + 1, r), Position(c, r) to Position(c, r + 1)) } }

    @Test
    fun symptome() {
        for (m1 in swaps) {
            val s1 = session(); val t1 = s1.playSwap(m1.first, m1.second)
            if (!t1.accepted || t1.waves.size < 2) continue
            for (m2 in swaps) {
                val s = session(); s.playSwap(m1.first, m1.second)
                val t2 = s.playSwap(m2.first, m2.second)
                if (!t2.accepted) continue
                val w = t2.waves.first()
                if (w.removed.size == 3 && w.multiplier > 1) fail("SYMPTOME : coup 1 $m1 (${t1.waves.size} vagues, dernier x${t1.waves.last().multiplier}), coup 2 $m2 : 3 bonbons, x${w.multiplier}, ${w.points} points au lieu de 60")
            }
        }
    }
}