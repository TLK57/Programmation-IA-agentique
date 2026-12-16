package j4k.candycrush.model

/**
 * Représente l'un des cinq bonbons, un trou, un mur ou une position hors de la grille.
 */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;

    /** Indique si cette valeur représente un bonbon du jeu. */
    fun isTile(): Boolean = this in A..E

    /** Indique si cette valeur ne représente pas un bonbon du jeu. */
    fun isNotTile(): Boolean = !isTile()

    /** Indique si cette valeur représente un trou. */
    fun isHole(): Boolean = this == Hole

    /** Renvoie le caractère court associé à cette valeur. */
    fun shortName(): String = name.take(1)

    companion object {
        /** Convertit le nom court d'une case en valeur de grille. */
        fun getTile(shortName: String): Tile =
            values().firstOrNull { it.shortName() == shortName }
                ?: throw IllegalArgumentException("Type de case inconnu : $shortName")

        /** Renvoie un bonbon choisi uniformément parmi A à E. */
        fun randomTile(): Tile = values()[kotlin.random.Random.nextInt(5)]
    }
}
