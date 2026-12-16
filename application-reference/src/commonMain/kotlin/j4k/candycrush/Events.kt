package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.*

/**
 * Triggered after the deletion of tiles
 */
data class TileDeletionEvent(val rush: Int, val tiles: List<TileCell>)

/**
 * Triggered after a new score value
 */
data class NewScoreEvent(val score: Int, val multiplicator: Int = 1, val pos: Position)

/**
 * Triggered after the level counter changed
 */
data class NewTileCountEvent(val tiles: Map<Tile, Int>)

/**
 * Triggered after the user swaps two tiles
 */
data class SwapTileEvent(val posA: Position, val posB: Position)

/**
 * Triggered after the user drags a tile
 */
data class DragTileEvent(val posA: Position, val posB: Position)

/**
 * Triggered when the field is stable again: no more connected tiles after a swap and its chain reaction.
 */
object FieldStableEvent

/**
 * Triggered at the end of the level: [won] is true when all objectives are reached, false when no moves are left.
 */
data class GameOverEvent(val won: Boolean)

/**
 * Reloads the current level.
 */
object ResetGameEvent

/**
 * Loads a new random level.
 */
object ShuffleGameEvent
