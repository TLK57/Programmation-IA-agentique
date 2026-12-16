package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/** Un contenu de case ([tile]) associé à sa [position] dans la grille. */
data class TileCell(val tile: Tile, val position: PositionGrid.Position)
