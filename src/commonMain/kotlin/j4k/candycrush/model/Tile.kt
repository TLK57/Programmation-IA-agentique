package j4k.candycrush.model

import kotlin.random.Random

/** Représente un bonbon, un trou, un mur ou une position hors grille. */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;

    /** Indique si cette valeur représente un bonbon du jeu. */
    fun isTile(): Boolean = this in A..E

    /** Indique si cette valeur ne représente pas un bonbon du jeu. */
    fun isNotTile(): Boolean = !isTile()

    /** Indique si cette case est vide. */
    fun isHole(): Boolean = this == Hole

    /** Renvoie le caractère utilisé dans la notation texte des grilles. */
    fun shortName(): String = when (this) {
        A, B, C, D, E -> name
        Wall -> "W"
        Hole -> "H"
        OutOfSpace -> "O"
    }

    companion object {
        /** Convertit une lettre de notation texte en type de case. */
        fun getTile(shortName: String): Tile = when (shortName) {
            "A" -> A
            "B" -> B
            "C" -> C
            "D" -> D
            "E" -> E
            "W" -> Wall
            "H" -> Hole
            "O" -> OutOfSpace
            else -> throw IllegalArgumentException("Type de case inconnu : $shortName")
        }

        /** Tire uniformément un bonbon parmi les cinq types jouables. */
        fun randomTile(): Tile = values()[Random.nextInt(5)]
    }
}
