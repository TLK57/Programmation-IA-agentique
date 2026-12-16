package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/** Associe un type de case à sa position dans la grille. */
data class TileCell(val tile: Tile, val position: PositionGrid.Position)
