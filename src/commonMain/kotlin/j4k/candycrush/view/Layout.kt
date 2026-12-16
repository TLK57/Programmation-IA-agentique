package j4k.candycrush.view

import j4k.candycrush.math.PositionGrid

/** Dimensions et positions de l'écran, en résolution virtuelle (810 × 1440). */
object Layout {
    /** Largeur de la résolution virtuelle. */
    const val VIRTUAL_WIDTH = 810

    /** Hauteur de la résolution virtuelle. */
    const val VIRTUAL_HEIGHT = 1440

    /** Largeur de la fenêtre au lancement sur PC. */
    const val WINDOW_WIDTH = 540

    /** Hauteur de la fenêtre au lancement sur PC. */
    const val WINDOW_HEIGHT = 960

    /** Haut de la grille. */
    const val GRID_TOP = 250

    /** Hauteur maximale disponible pour la grille (le cadre blanc du fond s'arrête vers 1365 px). */
    const val GRID_MAX_HEIGHT = 1090

    /** Largeur maximale disponible pour la grille (cadre blanc du fond, moins une marge). */
    const val GRID_MAX_WIDTH = 640

    /** Part de la case occupée par un bonbon. */
    const val CANDY_FILL_RATIO = 0.85

    /** Bord droit du score. */
    const val SCORE_RIGHT = 690.0

    /** Ligne de base des éléments du haut de l'écran. */
    const val HUD_TOP = 70.0

    /** Centre horizontal du bouton de réglages et des boutons du menu. */
    const val MENU_X = 758.0

    /** Centre vertical du bouton de réglages. */
    const val MENU_TOP = 52.0

    /** Écart vertical entre deux boutons du menu. */
    const val MENU_SPACING = 92.0

    /** Taille d'affichage des boutons du menu. */
    const val MENU_BUTTON_SIZE = 84.0

    /** Calcule la grille de pixels pour une grille de [columns] × [rows] cases carrées les plus grandes possibles. */
    fun positionGrid(columns: Int, rows: Int): PositionGrid {
        val tileSize = minOf(GRID_MAX_WIDTH / columns, GRID_MAX_HEIGHT / rows)
        val left = (VIRTUAL_WIDTH - tileSize * columns) / 2
        return PositionGrid(x = left, y = GRID_TOP, columns = columns, rows = rows, tileSize = tileSize)
    }
}
