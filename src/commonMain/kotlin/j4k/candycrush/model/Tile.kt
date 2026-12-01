package j4k.candycrush.model

import kotlin.random.Random

/**
 * Représente les différents types de cases possibles dans la grille de jeu.
 * Ordre imposé : A, B, C, D, E, Wall, Hole, OutOfSpace.
 */
enum class Tile {
    A,
    B,
    C,
    D,
    E,
    Wall,
    Hole,
    OutOfSpace;

    /** Indique si cette case contient un bonbon jouable (types A à E). */
    fun isTile(): Boolean = this in CANDY_TILES

    /** Indique si cette case ne contient pas de bonbon jouable. */
    fun isNotTile(): Boolean = !isTile()

    /** Indique si cette case est un trou vide (Hole). */
    fun isHole(): Boolean = this == Hole

    /** Renvoie la représentation courte sur un caractère ("A" à "E", "W", "H", "O"). */
    fun shortName(): String = name.first().toString()

    companion object {
        private val CANDY_TILES = listOf(A, B, C, D, E)

        /**
         * Convertit une lettre courte en [Tile].
         * @throws IllegalArgumentException si la lettre ne correspond à aucun type connu.
         */
        fun getTile(shortName: String): Tile {
            return values().firstOrNull { it.shortName() == shortName }
                ?: throw IllegalArgumentException("Unknown tile shortName: '$shortName'")
        }

        /** Tire aléatoirement et uniformément un bonbon parmi A, B, C, D et E. */
        fun randomTile(): Tile = CANDY_TILES[Random.nextInt(CANDY_TILES.size)]
    }
}
