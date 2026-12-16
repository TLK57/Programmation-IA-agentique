package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/** Une case de la grille : son contenu et sa position. */
data class TileCell(val tile: Tile, val position: PositionGrid.Position)
