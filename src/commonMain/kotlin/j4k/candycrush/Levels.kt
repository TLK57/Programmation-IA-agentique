package j4k.candycrush

import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileObjective

/** Données des niveaux jouables. */
object Levels {
    const val LEVEL_1_FIELD = "[D,B,A,B,D]\n[B,E,C,A,B]\n[B,E,C,C,B]\n[C,C,E,C,D]\n[B,B,C,A,D]\n[A,C,B,E,E]\n[D,E,E,B,A]\n[E,D,A,E,C]\n[E,A,D,C,B]"
    const val LEVEL_1_RESERVE = "[E,C,B,A,D]\n[D,A,E,C,B]"
    const val LEVEL_2_FIELD = "[C,B,D,A,A,E]\n[A,C,E,A,E,B]\n[A,A,D,D,A,B]\n[E,D,A,E,A,E]\n[A,E,E,D,B,A]\n[E,B,C,D,B,E]\n[A,E,C,E,A,E]\n[E,B,A,E,A,A]"
    const val LEVEL_2_RESERVE = "[E,B,D,E,D,C]\n[D,E,D,C,C,B]"

    fun create(index: Int): Level = when (index) {
        0 -> Level(LEVEL_1_FIELD, LEVEL_1_RESERVE)
        1 -> Level(LEVEL_2_FIELD, LEVEL_2_RESERVE, 30, listOf(TileObjective(Tile.B, 15), TileObjective(Tile.E, 15)))
        else -> throw IllegalArgumentException("Niveau inconnu: $index")
    }
}
