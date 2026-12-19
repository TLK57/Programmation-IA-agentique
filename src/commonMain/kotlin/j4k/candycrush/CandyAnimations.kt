package j4k.candycrush

import com.soywiz.korge.view.*
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BitmapSlice
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Tile
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Anime les déplacements, suppressions, remplissages et retours visuels d'une vague. */
internal class CandyAnimations(
    private val grid: Container,
    private val candyViews: MutableMap<Position, Image>,
    private val candyImages: Map<Tile, BitmapSlice<Bitmap>>,
    private val gridX: Double,
    private val currentGeneration: () -> Int,
    private val createText: (String, Double) -> Text
) {
    /** Anime l'échange, puis le conserve ou le remet en place. */
    suspend fun swap(a: Position, b: Position, keepSwapped: Boolean, generation: Int) {
        val first = candyViews[a] ?: return
        val second = candyViews[b] ?: return
        val firstX = first.x
        val firstY = first.y
        val secondX = second.x
        val secondY = second.y
        for (step in 1..SWAP_ANIMATION_STEPS) {
            if (generation != currentGeneration()) return
            val progress = step.toDouble() / SWAP_ANIMATION_STEPS
            first.x = firstX + (secondX - firstX) * progress
            first.y = firstY + (secondY - firstY) * progress
            second.x = secondX + (firstX - secondX) * progress
            second.y = secondY + (firstY - secondY) * progress
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (generation != currentGeneration()) return
        if (keepSwapped) {
            candyViews[a] = second
            candyViews[b] = first
        } else {
            for (step in 1..SWAP_ANIMATION_STEPS) {
                if (generation != currentGeneration()) return
                val progress = 1.0 - step.toDouble() / SWAP_ANIMATION_STEPS
                first.x = firstX + (secondX - firstX) * progress
                first.y = firstY + (secondY - firstY) * progress
                second.x = secondX + (firstX - secondX) * progress
                second.y = secondY + (firstY - secondY) * progress
                delay(ANIMATION_FRAME_MILLIS)
            }
        }
    }

    /** Anime la disparition des bonbons supprimés. */
    suspend fun removal(positions: List<Position>, generation: Int) {
        val views = positions.mapNotNull { candyViews[it] }
        for (step in 1..REMOVE_ANIMATION_STEPS) {
            if (generation != currentGeneration()) return
            val alpha = 1.0 - step.toDouble() / REMOVE_ANIMATION_STEPS
            views.forEach { it.alpha = alpha }
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (generation != currentGeneration()) return
        positions.forEach { position -> candyViews.remove(position)?.removeFromParent() }
    }

    /** Anime ensemble la chute de tous les bonbons déplacés. */
    suspend fun drop(moves: List<Move>, generation: Int) {
        val occupancy = candyViews.toMutableMap()
        val startingPositions = mutableMapOf<Image, Position>()
        val endingPositions = mutableMapOf<Image, Position>()
        moves.forEach { move ->
            val candy = occupancy.remove(move.tile) ?: return@forEach
            if (candy !in startingPositions) startingPositions[candy] = move.tile
            occupancy[move.target] = candy
            endingPositions[candy] = move.target
        }
        val longestDrop = startingPositions.keys.maxOfOrNull { candy ->
            abs(endingPositions.getValue(candy).row - startingPositions.getValue(candy).row)
        } ?: 0
        val steps = longestDrop * DROP_STEPS_PER_ROW
        for (step in 1..steps) {
            if (generation != currentGeneration()) return
            startingPositions.forEach { (candy, from) ->
                val to = endingPositions.getValue(candy)
                val progress = step.toDouble() / steps
                candy.x = tileX(from.column) + (tileX(to.column) - tileX(from.column)) * progress
                candy.y = tileY(from.row) + (tileY(to.row) - tileY(from.row)) * progress
            }
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (generation != currentGeneration()) return
        candyViews.clear()
        candyViews.putAll(occupancy)
    }

    /** Anime l'arrivée simultanée des nouveaux bonbons par le haut de la grille. */
    suspend fun insertion(insertions: List<InsertMove>, generation: Int) {
        val countsByColumn = insertions.groupingBy { it.target.column }.eachCount()
        val insertIndex = mutableMapOf<Int, Int>()
        val startingRows = mutableMapOf<Image, Double>()
        val targetRows = mutableMapOf<Image, Int>()
        val views = mutableListOf<Image>()
        insertions.forEach { insertion ->
            val column = insertion.target.column
            val count = countsByColumn.getValue(column)
            val indexFromBottom = insertIndex[column] ?: 0
            insertIndex[column] = indexFromBottom + 1
            val startRow = -(count - indexFromBottom).toDouble()
            val sprite = candyImages[insertion.tile] ?: return@forEach
            val view = grid.image(sprite).xy(
                tileX(column),
                tileY(startRow.toInt())
            ).size(CELL_SIZE * CANDY_SCALE, CELL_SIZE * CANDY_SCALE)
            view.alpha = 0.0
            candyViews[insertion.target] = view
            startingRows[view] = startRow
            targetRows[view] = insertion.target.row
            views += view
        }
        val longestDrop = views.maxOfOrNull { targetRows.getValue(it) - startingRows.getValue(it) } ?: 0.0
        val steps = (longestDrop * FILL_STEPS_PER_ROW).toInt().coerceAtLeast(1)
        for (step in 1..steps) {
            if (generation != currentGeneration()) return
            views.forEach { candy ->
                val distance = targetRows.getValue(candy) - startingRows.getValue(candy)
                val progress = (step.toDouble() / (distance * FILL_STEPS_PER_ROW)).coerceAtMost(1.0)
                candy.y = tileY(startingRows.getValue(candy)) +
                    (tileY(targetRows.getValue(candy)) - tileY(startingRows.getValue(candy))) * progress
                candy.alpha = progress
            }
            delay(ANIMATION_FRAME_MILLIS)
        }
    }

    /** Affiche puis efface les points et le multiplicateur de la vague. */
    suspend fun waveMessage(wave: WaveResult, generation: Int) {
        val centerColumn = wave.removed.map { it.column }.average()
        val centerRow = wave.removed.map { it.row }.average()
        val pointsLabel = createText("+${wave.points}", POINTS_TEXT_SIZE).xy(
            gridX + centerColumn * CELL_SIZE,
            GRID_TOP + centerRow * CELL_SIZE
        )
        val comboLabel = if (wave.multiplier > 1) {
            createText("x${wave.multiplier}", COMBO_TEXT_SIZE).xy(COMBO_TEXT_X, COMBO_TEXT_Y)
        } else {
            null
        }
        val duration = if (comboLabel == null) POINTS_ANIMATION_STEPS else COMBO_ANIMATION_STEPS
        for (step in 1..duration) {
            if (generation != currentGeneration()) return
            val pointsProgress = (step.toDouble() / POINTS_ANIMATION_STEPS).coerceAtMost(1.0)
            pointsLabel.y = GRID_TOP + centerRow * CELL_SIZE - POINTS_RISE_PIXELS * pointsProgress
            pointsLabel.alpha = 1.0 - pointsProgress
            comboLabel?.alpha = (1.0 - step.toDouble() / COMBO_ANIMATION_STEPS).coerceAtLeast(0.0)
            delay(ANIMATION_FRAME_MILLIS)
        }
        pointsLabel.removeFromParent()
        comboLabel?.removeFromParent()
    }
}

private const val SWAP_ANIMATION_STEPS = 6
private const val REMOVE_ANIMATION_STEPS = 8
private const val ANIMATION_FRAME_MILLIS = 25L
private const val DROP_STEPS_PER_ROW = 20
private const val FILL_STEPS_PER_ROW = 10
private const val POINTS_ANIMATION_STEPS = 40
private const val COMBO_ANIMATION_STEPS = 60
private const val POINTS_RISE_PIXELS = 60
private const val POINTS_TEXT_SIZE = 40.0
