package j4k.candycrush.view

import j4k.candycrush.math.PositionGrid

/**
 * Calcule la géométrie adaptée d'une grille de [columns] colonnes et [rows] lignes
 * dans la résolution virtuelle de la scène (810x1440).
 */
data class BoardLayout(
    val columns: Int,
    val rows: Int,
    val tileSize: Int,
    val gridX: Int,
    val gridY: Int,
    val gridWidth: Int,
    val gridHeight: Int,
    val panelX: Double,
    val panelY: Double,
    val panelWidth: Double,
    val panelHeight: Double,
    val candyDisplaySize: Double,
    val panelCornerRadius: Double = DEFAULT_PANEL_CORNER_RADIUS
) {
    /** Construit un [PositionGrid] correspondant exactement à cette disposition. */
    fun toPositionGrid(): PositionGrid = PositionGrid(
        x = gridX,
        y = gridY,
        columns = columns,
        rows = rows,
        tileSize = tileSize
    )

    companion object {
        const val VIRTUAL_WIDTH = 810.0
        const val VIRTUAL_HEIGHT = 1440.0

        private const val MAX_TILE_SIZE = 120
        private const val CANDY_FILL_RATIO = 0.85
        private const val PANEL_PADDING = 35.0
        private const val DEFAULT_PANEL_CORNER_RADIUS = 45.0
        private const val HORIZONTAL_OUTER_MARGIN = 10.0
        private const val GRID_TOP_Y = 250
        private const val MAX_GRID_HEIGHT = 1080

        /**
         * Calcule la disposition centrée de la grille et de son panneau d'arrière-plan
         * en conservant 120 px par case tant que la grille tient dans l'espace disponible.
         */
        fun forGrid(columns: Int, rows: Int): BoardLayout {
            require(columns > 0) { "Le nombre de colonnes doit être strictement positif : $columns" }
            require(rows > 0) { "Le nombre de lignes doit être strictement positif : $rows" }

            val maxGridWidth = (VIRTUAL_WIDTH - PANEL_PADDING * 2.0 - HORIZONTAL_OUTER_MARGIN * 2.0).toInt()
            val tileSize = minOf(MAX_TILE_SIZE, maxGridWidth / columns, MAX_GRID_HEIGHT / rows)
                .coerceAtLeast(1)

            val gridWidth = columns * tileSize
            val gridHeight = rows * tileSize
            val gridX = ((VIRTUAL_WIDTH - gridWidth) / 2.0).toInt()
            val gridY = GRID_TOP_Y + (MAX_GRID_HEIGHT - gridHeight) / 2

            val panelX = gridX - PANEL_PADDING
            val panelY = gridY - PANEL_PADDING
            val panelWidth = gridWidth + PANEL_PADDING * 2.0
            val panelHeight = gridHeight + PANEL_PADDING * 2.0
            val candyDisplaySize = tileSize * CANDY_FILL_RATIO

            return BoardLayout(
                columns = columns,
                rows = rows,
                tileSize = tileSize,
                gridX = gridX,
                gridY = gridY,
                gridWidth = gridWidth,
                gridHeight = gridHeight,
                panelX = panelX,
                panelY = panelY,
                panelWidth = panelWidth,
                panelHeight = panelHeight,
                candyDisplaySize = candyDisplaySize
            )
        }
    }
}
