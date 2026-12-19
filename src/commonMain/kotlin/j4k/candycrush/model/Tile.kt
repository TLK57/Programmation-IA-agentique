package j4k.candycrush.model

/**
 * Représente le contenu possible d'une case de la grille de jeu.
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

    /** Indique si cette valeur correspond à un bonbon jouable (A à E). */
    fun isTile(): Boolean = this in PLAYABLE_TILES

    /** Indique si cette valeur ne correspond pas à un bonbon jouable. */
    fun isNotTile(): Boolean = !isTile()

    /** Indique si cette valeur correspond à un trou (case vide). */
    fun isHole(): Boolean = this == Hole

    /** Retourne la lettre unique représentant ce type de case en notation texte. */
    fun shortName(): String = name.substring(0, 1)

    companion object {
        private val PLAYABLE_TILES = listOf(A, B, C, D, E)
        private val BY_SHORT_NAME = values().associateBy { it.shortName() }

        /**
         * Retourne la valeur [Tile] associée à sa lettre [shortName].
         * Lève [IllegalArgumentException] si la lettre est inconnue.
         */
        fun getTile(shortName: String): Tile =
            BY_SHORT_NAME[shortName]
                ?: throw IllegalArgumentException("Lettre de case inconnue : '$shortName'")

        /** Retourne un bonbon choisi uniformément au hasard parmi A à E. */
        fun randomTile(): Tile = PLAYABLE_TILES.random()
    }
}
