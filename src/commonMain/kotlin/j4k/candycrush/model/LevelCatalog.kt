package j4k.candycrush.model

/**
 * Centralise la liste ordonnée des niveaux officiels du jeu.
 */
object LevelCatalog {
    /** Retourne les fabriques de niveaux dans l'ordre de progression (niveau 1 puis niveau 2). */
    fun defaultLevels(randomTileProvider: () -> Tile = { Tile.randomTile() }): List<() -> Level> = listOf(
        { StandardLevel.create(randomTileProvider) },
        { Level2.create(randomTileProvider) }
    )
}
