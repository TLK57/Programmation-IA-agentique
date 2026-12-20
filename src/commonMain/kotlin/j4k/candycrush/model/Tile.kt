package j4k.candycrush.model

/** Types de cases possibles sur la grille. */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;

    /** Indique si cette valeur représente un bonbon. */
    fun isTile(): Boolean = this in A..E

    /** Indique si cette valeur ne représente pas un bonbon. */
    fun isNotTile(): Boolean = !isTile()

    /** Indique si cette valeur représente un trou. */
    fun isHole(): Boolean = this == Hole

    /** Renvoie le caractère court associé à cette case. */
    fun shortName(): String = when (this) {
        A, B, C, D, E -> name
        Wall -> "W"
        Hole -> "H"
        OutOfSpace -> "O"
    }

    companion object {
        /** Convertit un caractère court en type de case. */
        fun getTile(shortName: String): Tile = when (shortName) {
            "A" -> A; "B" -> B; "C" -> C; "D" -> D; "E" -> E
            "W" -> Wall; "H" -> Hole; "O" -> OutOfSpace
            else -> throw IllegalArgumentException("Type de case inconnu : $shortName")
        }

        /** Tire uniformément un bonbon parmi les cinq types. */
        fun randomTile(): Tile = values()[kotlin.random.Random.nextInt(5)]
    }
}
