package j4k.candycrush.ui

import com.soywiz.klock.TimeSpan
import com.soywiz.klock.seconds
import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korge.view.roundRect
import com.soywiz.korge.view.scale
import com.soywiz.korge.view.text
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.text.TextAlignment
import com.soywiz.korma.interpolation.Easing
import j4k.candycrush.InsertMove
import j4k.candycrush.Move
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Affichage de la grille : un panneau clair, un bonbon par case, et les animations
 * d'échange, de suppression, de chute et de remplissage.
 */
class BoardView(private val assets: GameAssets, val positionGrid: PositionGrid) : Container() {

    private val candiesLayer = Container()
    private val effectsLayer = Container()
    private val candies = mutableMapOf<Position, Image>()
    private val tileSize = positionGrid.tileSize.toDouble()
    private val candyScale = tileSize * ScreenLayout.CANDY_SCALE_IN_CELL / GameAssets.CANDY_SHEET_CELL

    /** Vrai pour afficher les lettres A à E à la place des bonbons (touche de débogage `D`, EF-39). */
    var showLetters: Boolean = false

    private val tileImages get() = if (showLetters) assets.debugLetters else assets.candies

    init {
        addPanel()
        addChild(candiesLayer)
        addChild(effectsLayer)
    }

    /** Redessine tous les bonbons de [field], sans animation. */
    fun showField(field: GameField) {
        candiesLayer.removeChildren()
        candies.clear()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val position = Position(column, row)
                createCandy(field[position], position)?.let { candies[position] = it }
            }
        }
    }

    /** Case de la grille qui contient le point ([x], [y]), ou `null` si le point est hors de la grille. */
    fun cellAt(x: Double, y: Double): Position? {
        if (x < positionGrid.x || y < positionGrid.y) return null
        val position = positionGrid.getField(x.toInt(), y.toInt())
        return position.takeIf { positionGrid.isOnGrid(it) }
    }

    /** Échange animé des bonbons de [a] et [b] (EF-05). */
    suspend fun animateSwap(a: Position, b: Position) {
        val imageA = candies[a]
        val imageB = candies[b]
        coroutineScope {
            imageA?.let { launch { moveToCell(it, b, Timings.SWAP) } }
            imageB?.let { launch { moveToCell(it, a, Timings.SWAP) } }
        }
        candies.remove(a)
        candies.remove(b)
        imageA?.let { candies[b] = it }
        imageB?.let { candies[a] = it }
    }

    /** Aller-retour animé des bonbons de [a] et [b] pour un échange refusé (EF-04). */
    suspend fun animateRejectedSwap(a: Position, b: Position) {
        animateSwap(a, b)
        animateSwap(a, b)
    }

    /** Disparition animée des bonbons supprimés (EF-08). */
    suspend fun animateRemoval(cells: List<TileCell>) {
        val removed = cells.mapNotNull { candies.remove(it.position) }
        coroutineScope {
            removed.forEach { image ->
                launch { image.tween(image::alpha[0.0], image::scale[0.0], time = Timings.REMOVE) }
            }
        }
        removed.forEach { it.removeFromParent() }
    }

    /**
     * Chute des bonbons ([drops], EF-10/11) et arrivée des nouveaux bonbons par le haut ([inserts], EF-12/13),
     * tous en même temps ; la durée de chaque mouvement est proportionnelle au nombre de lignes parcourues.
     */
    suspend fun animateFall(drops: List<Move>, inserts: List<InsertMove>) {
        val falls = drops.mapNotNull { drop ->
            candies.remove(drop.tile)?.let { image -> Fall(image, drop.target, drop.target.row - drop.tile.row) }
        }
        val arrivals = createArrivals(inserts)
        (falls + arrivals).forEach { candies[it.target] = it.image }

        coroutineScope {
            falls.forEach { fall -> launch { moveToCell(fall.image, fall.target, fallTime(fall.rows)) } }
            arrivals.forEach { fall ->
                launch { fall.image.tween(fall.image::alpha[1.0], time = fallTime(fall.rows)) }
                launch { moveToCell(fall.image, fall.target, fallTime(fall.rows)) }
            }
        }
    }

    /** Affiche les points d'une vague à la case [at] : ils montent d'environ 60 px et s'effacent (EF-20). */
    suspend fun showPoints(points: Int, at: Position) {
        val (x, y) = cellCenter(at)
        val label = effectsLayer.text(
            "+$points",
            textSize = POINTS_TEXT_SIZE,
            font = assets.bigFont,
            alignment = TextAlignment.MIDDLE_CENTER,
        ).position(x, y)
        label.tween(label::y[y - POINTS_RISE], label::alpha[0.0], time = Timings.POINTS_POPUP, easing = Easing.EASE_OUT)
        label.removeFromParent()
    }

    /**
     * Nouveaux bonbons placés au-dessus de leur colonne, invisibles, prêts à tomber.
     * Dans une colonne, le premier inséré (le plus bas) part juste au-dessus de la grille.
     */
    private fun createArrivals(inserts: List<InsertMove>): List<Fall> =
        inserts.groupBy { it.target.column }.values.flatMap { column ->
            column.mapIndexedNotNull { index, insert ->
                val startRow = -1 - index
                createCandy(insert.tile, Position(insert.target.column, startRow))?.let { image ->
                    image.alpha = 0.0
                    Fall(image, insert.target, insert.target.row - startRow)
                }
            }
        }

    private suspend fun moveToCell(image: Image, target: Position, time: TimeSpan) {
        val (x, y) = cellCenter(target)
        image.tween(image::x[x], image::y[y], time = time, easing = Easing.EASE_IN)
    }

    private fun fallTime(rows: Int): TimeSpan = (rows * Timings.FALL_SECONDS_PER_ROW).seconds

    private fun cellCenter(position: Position): Pair<Double, Double> {
        val corner = positionGrid.getPosition(position.column, position.row)
        return corner.x + tileSize / 2 to corner.y + tileSize / 2
    }

    private fun createCandy(tile: Tile, position: Position): Image? {
        val slice = tileImages[tile] ?: return null
        val (centerX, centerY) = cellCenter(position)
        return candiesLayer.image(slice, anchorX = 0.5, anchorY = 0.5)
            .scale(candyScale)
            .position(centerX, centerY)
    }

    private fun addPanel() {
        val padding = ScreenLayout.BOARD_PANEL_PADDING
        val width = positionGrid.columns * tileSize + 2 * padding
        val height = positionGrid.rows * tileSize + 2 * padding
        roundRect(width, height, PANEL_CORNER_RADIUS, PANEL_CORNER_RADIUS, PANEL_COLOR)
            .position(positionGrid.x - padding, positionGrid.y - padding)
    }

    /** Un bonbon qui tombe de [rows] lignes jusqu'à la case [target]. */
    private class Fall(val image: Image, val target: Position, val rows: Int)

    private companion object {
        const val PANEL_CORNER_RADIUS = 40.0
        val PANEL_COLOR = RGBA(255, 255, 255, 160)
        const val POINTS_TEXT_SIZE = 64.0
        const val POINTS_RISE = 60.0
    }
}
