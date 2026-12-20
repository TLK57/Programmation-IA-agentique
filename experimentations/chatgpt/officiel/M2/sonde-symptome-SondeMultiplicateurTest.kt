package sonde

import j4k.candycrush.GameSession
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.fail

class SondeMultiplicateurTest {
    private val field = "[D,B,A,B,D]\n[B,E,C,A,B]\n[B,E,C,C,B]\n[C,C,E,C,D]\n[B,B,C,A,D]\n[A,C,B,E,E]\n[D,E,E,B,A]\n[E,D,A,E,C]\n[E,A,D,C,B]"
    private val reserve = "[E,C,B,A,D]\n[D,A,E,C,B]"
    private val tiles = listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.B, Tile.D, Tile.A, Tile.E, Tile.C)
    private fun session(): GameSession { var i = 0; return GameSession(Level(field, reserve)) { tiles[i++ % tiles.size] } }
    private val swaps = (0 until 5).flatMap { c -> (0 until 9).flatMap { r -> listOf(Position(c, r) to Position(c + 1, r), Position(c, r) to Position(c, r + 1)) } }

    @Test
    fun symptome() {
        var vu = 0
        for (m1 in swaps) {
            val t1 = session().play(m1.first, m1.second) ?: continue
            if (t1.waveMultipliers.size < 2) continue
            for (m2 in swaps) {
                val s = session(); s.play(m1.first, m1.second)
                val t2 = s.play(m2.first, m2.second) ?: continue
                vu++
                if (t2.waveMultipliers.size == 1 && t2.points == 60 * t2.waveMultipliers[0] && t2.waveMultipliers[0] > 1 && t2.points > 60)
                    fail("SYMPTOME : coup 1 $m1 (${t1.waveMultipliers}), coup 2 $m2 : multiplicateurs ${t2.waveMultipliers}, ${t2.points} points au lieu de 60")
            }
        }
        println("SONDE : $vu seconds coups essayes, aucun symptome")
    }
}
