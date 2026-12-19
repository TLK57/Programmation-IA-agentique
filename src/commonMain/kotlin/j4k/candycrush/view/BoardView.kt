package j4k.candycrush.view

import com.soywiz.klock.TimeSpan
import com.soywiz.klock.seconds
import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.anchor
import com.soywiz.korge.view.container
import com.soywiz.korge.view.position
import com.soywiz.korma.interpolation.Easing
import j4k.candycrush.GameMechanics.InsertMove
import j4k.candycrush.GameMechanics.Move
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

/** Durée d'un échange (aller simple). */
private val SWAP_TIME: TimeSpan = 0.2.seconds

/** Durée de disparition d'un bonbon supprimé (EF-08). */
private val REMOVE_TIME: TimeSpan = 0.2.seconds

/** Durée de chute par ligne parcourue (EF-11). */
private const val FALL_SECONDS_PER_ROW = 0.3

/** Hauteur de montée du texte des points gagnés (EF-20). */
private const val POINTS_RISE = 60.0

/** Durée d'effacement du texte des points gagnés (EF-20). */
private val POINTS_FADE_TIME: TimeSpan = 1.seconds

/** Taille du texte des points gagnés. */
private const val POINTS_TEXT_SIZE = 64.0

/**
 * Affichage animé de la grille : un sprite par bonbon, positionné grâce à [grid].
 * Ne contient aucune règle : il rejoue à l'écran ce que la logique a calculé.
 */
class BoardView(parent: Container, private val assets: Assets, grid: PositionGrid) {

    /** La grille de pixels utilisée ; à changer (puis appeler [rebuild]) quand les dimensions du niveau changent. */
    var grid: PositionGrid = grid

    private val layer: Container = parent.container()
    private val sprites = mutableMapOf<Position, Image>()
    private val effects: Container = parent.container()

    /** Vrai si les bonbons sont dessinés avec la planche de débogage (lettres). */
    var debugSheet: Boolean = false

    /** Recrée tous les sprites à partir de [field] (annule visuellement toute animation en cours). */
    fun rebuild(field: GameField) {
        layer.removeChildren()
        effects.removeChildren()
        sprites.clear()
        field.positions().filter { field[it].isTile() }.forEach { pos ->
            sprites[pos] = createSprite(field[pos], pos)
        }
    }

    /** Anime l'échange valide de [a] et [b]. */
    suspend fun animateSwap(a: Position, b: Position) {
        val spriteA = sprites.remove(a)
        val spriteB = sprites.remove(b)
        parallel(listOfNotNull(spriteA?.let { moveAction(it, b, SWAP_TIME) }, spriteB?.let { moveAction(it, a, SWAP_TIME) }))
        spriteA?.let { sprites[b] = it }
        spriteB?.let { sprites[a] = it }
    }

    /** Anime un échange refusé : les bonbons se croisent puis reviennent à leur place (EF-04). */
    suspend fun animateRejectedSwap(a: Position, b: Position) {
        val spriteA = sprites[a]
        val spriteB = sprites[b]
        parallel(listOfNotNull(spriteA?.let { moveAction(it, b, SWAP_TIME) }, spriteB?.let { moveAction(it, a, SWAP_TIME) }))
        parallel(listOfNotNull(spriteA?.let { moveAction(it, a, SWAP_TIME) }, spriteB?.let { moveAction(it, b, SWAP_TIME) }))
    }

    /** Fait disparaître les bonbons [removed] (EF-08). */
    suspend fun animateRemoval(removed: List<TileCell>) {
        val removedSprites = removed.mapNotNull { sprites.remove(it.position) }
        parallel(removedSprites.map { sprite ->
            suspend {
                sprite.tween(sprite::alpha[0.0], sprite::scale[0.0], time = REMOVE_TIME, easing = Easing.EASE_IN)
                sprite.removeFromParent()
            }
        })
    }

    /**
     * Anime la chute des bonbons ([drops]) et l'arrivée des nouveaux ([inserts]) en même temps :
     * les nouveaux bonbons partent du haut de leur colonne et apparaissent en fondu (EF-11, EF-13).
     */
    suspend fun animateFall(drops: List<Move>, inserts: List<InsertMove>) {
        val actions = mutableListOf<suspend () -> Unit>()
        drops.forEach { move ->
            val sprite = sprites.remove(move.tile) ?: return@forEach
            sprites[move.target] = sprite
            actions += moveAction(sprite, move.target, fallTime(move.target.row - move.tile.row))
        }
        val insertsPerColumn = inserts.groupingBy { it.target.column }.eachCount()
        inserts.forEach { insert ->
            val distance = insertsPerColumn.getValue(insert.target.column)
            val start = Position(insert.target.column, insert.target.row - distance)
            val sprite = createSprite(insert.tile, start)
            sprite.alpha = 0.0
            sprites[insert.target] = sprite
            actions += suspend {
                val target = center(insert.target)
                sprite.tween(sprite::x[target.x], sprite::y[target.y], sprite::alpha[1.0], time = fallTime(distance), easing = Easing.EASE_IN)
            }
        }
        parallel(actions)
    }

    /** Affiche les points gagnés [points] au niveau de [cell], qui montent puis s'effacent (EF-20). */
    suspend fun showPoints(points: Int, cell: Position) {
        val origin = center(cell)
        val label = Label(effects, assets.bigFont, POINTS_TEXT_SIZE, origin.x, origin.y, ALIGN_CENTER, ALIGN_CENTER, "+$points").view
        label.tween(label::y[label.y - POINTS_RISE], label::alpha[0.0], time = POINTS_FADE_TIME)
        label.removeFromParent()
    }

    private fun createSprite(tile: Tile, pos: Position): Image {
        val slice = (if (debugSheet) assets.debugCandies else assets.candies).getValue(tile)
        val sprite = Image(slice).addTo(layer)
        sprite.anchor(0.5, 0.5)
        sprite.scale = grid.tileSize * Layout.CANDY_FILL_RATIO / slice.width
        val c = center(pos)
        sprite.position(c.x, c.y)
        return sprite
    }

    private fun moveAction(sprite: Image, target: Position, time: TimeSpan): suspend () -> Unit = {
        val c = center(target)
        sprite.tween(sprite::x[c.x], sprite::y[c.y], time = time, easing = Easing.EASE_IN_OUT)
    }

    private fun center(pos: Position): CenterPoint {
        val corner = grid.getPosition(pos.column, pos.row)
        val half = grid.tileSize / 2.0
        return CenterPoint(corner.x + half, corner.y + half)
    }

    private fun fallTime(rows: Int): TimeSpan = (rows * FALL_SECONDS_PER_ROW).seconds

    private suspend fun parallel(actions: List<suspend () -> Unit>) = coroutineScope {
        actions.map { action -> launch { action() } }.joinAll()
    }

    private data class CenterPoint(val x: Double, val y: Double)
}
