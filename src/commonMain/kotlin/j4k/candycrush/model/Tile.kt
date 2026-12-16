package j4k.candycrush.model

/**
 * Contenu possible d'une case de la grille : un bonbon (A à E), un mur, un trou,
 * ou la valeur « hors grille » renvoyée quand on lit une position qui n'existe pas.
 */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;

    /** Vrai si la case contient un bonbon (A à E). */
    fun isTile(): Boolean = this in CANDIES

    /** Vrai si la case ne contient pas de bonbon (mur, trou ou hors grille). */
    fun isNotTile(): Boolean = !isTile()

    /** Vrai seulement pour un trou (case vide). */
    fun isHole(): Boolean = this == Hole

    /** Première lettre du nom, utilisée par la notation texte des grilles. */
    fun shortName(): String = name.substring(0, 1)

    companion object {
        /** Les cinq types de bonbons du jeu. */
        private val CANDIES = listOf(A, B, C, D, E)

        /**
         * Renvoie la case correspondant à une lettre de la notation texte.
         * Lève [IllegalArgumentException] si la lettre est inconnue.
         */
        fun getTile(shortName: String): Tile =
            values().firstOrNull { it.shortName() == shortName }
                ?: throw IllegalArgumentException("Lettre de case inconnue : '$shortName'")

        /** Tire un bonbon au hasard, uniformément parmi A à E. */
        fun randomTile(): Tile = CANDIES.random()
    }
}
