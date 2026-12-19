package j4k.candycrush

import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BitmapSlice
import com.soywiz.korge.view.*
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile

/** Affiche le contenu de la grille et garde les vues de bonbons par position. */
internal class CandyGridView(
    private val container: Container,
    private val field: GameField,
    private val candyImages: Map<Tile, BitmapSlice<Bitmap>>
) {
    val candyViews = mutableMapOf<Position, Image>()

    /** Redessine la grille à partir de son état courant. */
    fun draw() {
        container.removeChildren()
        candyViews.clear()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val sprite = candyImages[field[column, row]] ?: continue
                val position = Position(column, row)
                candyViews[position] = container.image(sprite).xy(
                    tileX(column),
                    tileY(row)
                ).size(CELL_SIZE * CANDY_SCALE, CELL_SIZE * CANDY_SCALE)
            }
        }
    }
}
