package j4k.candycrush.model

import kotlin.random.Random

/**
 * Contenu possible d'une case de la grille : un bonbon (`A` à `E`), un mur, un trou,
 * ou la valeur spéciale [OutOfSpace] renvoyée quand on lit hors de la grille.
 */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;

    /** Vrai si la case contient un bonbon (`A` à `E`). */
    fun isTile(): Boolean = this in CANDIES

    /** Contraire de [isTile]. */
    fun isNotTile(): Boolean = !isTile()

    /** Vrai seulement pour un trou ([Hole]). */
    fun isHole(): Boolean = this == Hole

    /** Première lettre du nom, utilisée par la notation texte (`"A"`, `"H"`, `"O"`…). */
    fun shortName(): String = name.substring(0, 1)

    companion object {
        /** Les cinq bonbons jouables, dans l'ordre. */
        val CANDIES: List<Tile> = listOf(A, B, C, D, E)

        /**
         * Inverse de [shortName] : renvoie la case correspondant à la lettre donnée.
         * Lève [IllegalArgumentException] si la lettre est inconnue.
         */
        fun getTile(shortName: String): Tile =
            values().firstOrNull { it.shortName() == shortName }
                ?: throw IllegalArgumentException("Case inconnue : '$shortName'")

        /** Renvoie un bonbon tiré uniformément au hasard parmi `A` à `E`. */
        fun randomTile(): Tile = randomTile(Random.Default)

        /** Renvoie un bonbon tiré uniformément au hasard parmi `A` à `E`, avec la source [random]. */
        fun randomTile(random: Random): Tile = CANDIES[random.nextInt(CANDIES.size)]
    }
}
