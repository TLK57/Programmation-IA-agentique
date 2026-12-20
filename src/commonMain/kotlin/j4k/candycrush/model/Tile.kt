package j4k.candycrush.model

/**
 * Représente le contenu possible d'une case de la grille de jeu.
 */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;

    /**
     * Indique si cette valeur correspond à un bonbon jouable (`A` à `E`).
     */
    fun isTile(): Boolean = this == A || this == B || this == C || this == D || this == E

    /**
     * Indique si cette valeur ne correspond pas à un bonbon jouable.
     */
    fun isNotTile(): Boolean = !isTile()

    /**
     * Indique si cette case représente un trou (`Hole`).
     */
    fun isHole(): Boolean = this == Hole

    /**
     * Renvoie le nom abrégé sur une lettre correspondant à ce type de case.
     */
    fun shortName(): String = when (this) {
        A -> "A"
        B -> "B"
        C -> "C"
        D -> "D"
        E -> "E"
        Wall -> "W"
        Hole -> "H"
        OutOfSpace -> "O"
    }

    companion object {
        private val candyTiles = listOf(A, B, C, D, E)
        private val byShortName = values().associateBy { it.shortName() }

        /**
         * Renvoie le [Tile] associé au nom abrégé [shortName], ou lève [IllegalArgumentException] s'il est inconnu.
         */
        fun getTile(shortName: String): Tile =
            byShortName[shortName] ?: throw IllegalArgumentException("Type de case inconnu : '$shortName'")

        /**
         * Renvoie un bonbon tiré aléatoirement et uniformément parmi `A` à `E`.
         */
        fun randomTile(): Tile = candyTiles.random()
    }
}
