package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.animate.*
import com.soywiz.korge.tween.*
import com.soywiz.korge.view.*
import com.soywiz.klock.milliseconds
import com.soywiz.klock.seconds
import com.soywiz.korau.sound.readNativeSound
import com.soywiz.korio.async.launchImmediately
import com.soywiz.korma.geom.Point
import com.soywiz.korma.interpolation.Easing
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.math.abs
import kotlin.math.floor

private const val VIRTUAL_WIDTH = 810.0
private const val VIRTUAL_HEIGHT = 1440.0
private const val FIELD_TOP = 250.0
private const val FIELD_COLUMNS = 5
private const val FIELD_ROWS = 9
private const val CANDY_SHEET_CELL = 212

suspend fun main() = Korge(
    width = 540,
    height = 960,
    virtualWidth = VIRTUAL_WIDTH.toInt(),
    virtualHeight = VIRTUAL_HEIGHT.toInt(),
    title = "Candy Crush"
) {
    val background = resourcesVfs["images/background.png"].readBitmap()
    val candySheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
    val moveIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap()
    val settingsIcon = resourcesVfs["images/gui_settings.png"].readBitmap()
    val font = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
    val clearSound = resourcesVfs["sounds/clear.mp3"].readNativeSound()
    val wrongSound = resourcesVfs["sounds/wrong_move.mp3"].readNativeSound()
    val dropSound = resourcesVfs["sounds/drop_ground.mp3"].readNativeSound()
    val comboSounds = (2..6).map { multiplier ->
        resourcesVfs["sounds/multi_$multiplier.mp3"].readNativeSound()
    }
    val game = GameSession(Level.defaultLevel())
    val mechanics = GameMechanics(game.level.field)
    val stage = this

    image(background) {
        size(VIRTUAL_WIDTH, VIRTUAL_HEIGHT)
        position(0.0, 0.0)
    }

    val gridTileSize = minOf(
        (VIRTUAL_WIDTH - 100.0) / FIELD_COLUMNS,
        (VIRTUAL_HEIGHT - FIELD_TOP - 40.0) / FIELD_ROWS
    )
    val gridLeft = (VIRTUAL_WIDTH - gridTileSize * FIELD_COLUMNS) / 2.0
    val candySize = gridTileSize * 0.85
    val sprites = Array(game.level.field.rowSize) {
        arrayOfNulls<Sprite>(game.level.field.columnsSize)
    }
    for (row in 0 until game.level.field.rowSize) {
        for (column in 0 until game.level.field.columnsSize) {
            val tile = game.level.field[column, row]
            if (tile.isTile()) {
                sprites[row][column] = addCandy(
                    candySheet,
                    tile,
                    gridLeft + column * gridTileSize + (gridTileSize - candySize) / 2.0,
                    FIELD_TOP + row * gridTileSize + (gridTileSize - candySize) / 2.0,
                    candySize
                )
            }
        }
    }

    image(moveIcon) {
        size(52.0, 52.0)
        position(55.0, 32.0)
    }
    val movesLabel = text(game.movesRemaining.toString(), 42.0, HUD_COLOR, font).position(55.0, 83.0)

    val objectiveLabels = game.objectives.mapIndexed { index, objective ->
        val x = 200.0 + index * 138.0
        addCandy(candySheet, objective.tile, x, 35.0, 58.0)
        text(objective.remaining.toString(), 42.0, HUD_COLOR, font).position(x - 2.0, 83.0)
    }

    val scoreLabel = text(game.score.toString(), 56.0, HUD_COLOR, font).position(625.0, 28.0)
    image(settingsIcon) {
        size(68.0, 68.0)
        position(725.0, 8.0)
    }

    var isAnimating = false
    val positionGrid = PositionGrid(
        x = gridLeft.toInt(),
        y = FIELD_TOP.toInt(),
        columns = FIELD_COLUMNS,
        rows = FIELD_ROWS,
        tileSize = gridTileSize.toInt()
    )

    fun pointToCell(point: Point): Position = Position(
        floor((point.x - gridLeft) / gridTileSize).toInt(),
        floor((point.y - FIELD_TOP) / gridTileSize).toInt()
    )

    fun cellX(position: Position): Double =
        gridLeft + position.column * gridTileSize + (gridTileSize - candySize) / 2.0

    fun cellY(position: Position): Double =
        FIELD_TOP + position.row * gridTileSize + (gridTileSize - candySize) / 2.0

    fun updateHud(scoreValue: Int, moveCount: Int, objectives: List<GameSession.ObjectiveProgress>) {
        scoreLabel.text = scoreValue.toString()
        movesLabel.text = moveCount.toString()
        objectives.forEachIndexed { index, progress ->
            objectiveLabels[index].text = progress.remaining.toString()
        }
    }

    fun playCombo(multiplier: Int) {
        comboSounds[(multiplier - 2).coerceIn(0, comboSounds.lastIndex)].play()
    }

    stage.addComponent(DragInput(stage, gridTileSize) { startPoint, endPoint ->
        if (isAnimating) return@DragInput
        val start = pointToCell(startPoint)
        val end = pointToCell(endPoint)
        if (!positionGrid.isOnGrid(start) || !positionGrid.isOnGrid(end)) return@DragInput
        if (start == end || abs(start.column - end.column) + abs(start.row - end.row) != 1) {
            return@DragInput
        }

        val firstSprite = sprites[start.row][start.column] ?: return@DragInput
        val secondSprite = sprites[end.row][end.column] ?: return@DragInput
        if (isAnimating) return@DragInput
        isAnimating = true

        if (!mechanics.isSwapAllowed(start, end)) {
            wrongSound.play()
            stage.launchImmediately {
                stage.animateSequence {
                    parallel {
                        firstSprite.moveTo(cellX(end), cellY(end), 0.2.seconds, Easing.LINEAR)
                        secondSprite.moveTo(cellX(start), cellY(start), 0.2.seconds, Easing.LINEAR)
                    }
                    parallel {
                        firstSprite.moveTo(cellX(start), cellY(start), 0.2.seconds, Easing.LINEAR)
                        secondSprite.moveTo(cellX(end), cellY(end), 0.2.seconds, Easing.LINEAR)
                    }
                    block { isAnimating = false }
                }
            }
            return@DragInput
        }

        val waves = game.playSwap(start, end)
        if (waves.isEmpty()) {
            isAnimating = false
            return@DragInput
        }
        movesLabel.text = game.movesRemaining.toString()
        stage.launchImmediately {
            stage.animateSequence {
                parallel {
                    firstSprite.moveTo(cellX(end), cellY(end), 0.2.seconds, Easing.LINEAR)
                    secondSprite.moveTo(cellX(start), cellY(start), 0.2.seconds, Easing.LINEAR)
                }
                block {
                    sprites[start.row][start.column] = secondSprite
                    sprites[end.row][end.column] = firstSprite
                }

                waves.forEach { wave ->
                    clearSound.play()
                    if (wave.multiplier > 1) playCombo(wave.multiplier)

                    val removedSprites = wave.removedTiles.mapNotNull { cell ->
                        sprites[cell.position.row][cell.position.column]?.also {
                            sprites[cell.position.row][cell.position.column] = null
                        }
                    }
                    val middle = wave.removedTiles[wave.removedTiles.size / 2].position
                    val pointsPopup = text("+${wave.points}", 42.0, HUD_COLOR, font)
                        .position(cellX(middle), cellY(middle))

                    parallel {
                        removedSprites.forEach { sprite ->
                            tween(sprite::alpha[0.0], time = 200.milliseconds, easing = Easing.EASE_IN)
                        }
                        pointsPopup.moveTo(pointsPopup.x, pointsPopup.y - 60.0, 1.seconds, Easing.LINEAR)
                        tween(pointsPopup::alpha[0.0], time = 1.seconds, easing = Easing.LINEAR)
                    }
                    block {
                        removedSprites.forEach { it.removeFromParent() }
                        pointsPopup.removeFromParent()
                        updateHud(wave.scoreTotal, game.movesRemaining, wave.objectives)
                    }

                    val movingSprites = wave.dropMoves.mapNotNull { move ->
                        val sprite = sprites[move.tile.row][move.tile.column] ?: return@mapNotNull null
                        sprites[move.tile.row][move.tile.column] = null
                        sprites[move.target.row][move.target.column] = sprite
                        Triple(sprite, move.target, abs(move.target.row - move.tile.row).coerceAtLeast(1))
                    }
                    parallel {
                        movingSprites.forEach { (sprite, target, distance) ->
                            sprite.moveTo(
                                cellX(target),
                                cellY(target),
                                (distance * 0.5).seconds,
                                Easing.EASE_IN
                            )
                        }
                    }
                    if (movingSprites.isNotEmpty()) dropSound.play()

                    val insertedSprites = wave.insertMoves.map { move ->
                        val sprite = addCandy(
                            candySheet,
                            move.tile,
                            cellX(move.target),
                            FIELD_TOP - gridTileSize,
                            candySize
                        )
                        sprite.alpha = 0.0
                        sprites[move.target.row][move.target.column] = sprite
                        Triple(sprite, move.target, move.target.row + 1)
                    }
                    parallel {
                        insertedSprites.forEach { (sprite, target, distance) ->
                            tween(sprite::alpha[1.0], time = 150.milliseconds, easing = Easing.LINEAR)
                            sprite.moveTo(
                                cellX(target),
                                cellY(target),
                                (distance * 0.5).seconds,
                                Easing.EASE_IN
                            )
                        }
                    }

                    if (wave.multiplier > 1) {
                        val comboPopup = text("x${wave.multiplier}", 68.0, HUD_COLOR, font)
                            .position(625.0, 92.0)
                        parallel {
                            tween(comboPopup::alpha[0.0], time = 1.5.seconds, easing = Easing.LINEAR)
                        }
                        block { comboPopup.removeFromParent() }
                    }
                }
                block { isAnimating = false }
            }
        }
    })
}

private fun com.soywiz.korge.view.Container.addCandy(
    spriteSheet: com.soywiz.korim.bitmap.Bitmap,
    tile: Tile,
    x: Double,
    y: Double,
    size: Double
): Sprite {
    val (column, row) = when (tile) {
        Tile.A -> 3 to 2
        Tile.B -> 2 to 1
        Tile.C -> 4 to 0
        Tile.D -> 4 to 1
        Tile.E -> 0 to 3
        else -> error("Type de bonbon inattendu : $tile")
    }
    val animation = SpriteAnimation(
        spriteSheet,
        CANDY_SHEET_CELL,
        CANDY_SHEET_CELL,
        column * CANDY_SHEET_CELL,
        row * CANDY_SHEET_CELL,
        1,
        1
    )
    val candy = Sprite(animation)
    candy.size(size, size)
    candy.position(x, y)
    addChild(candy)
    return candy
}

private val HUD_COLOR = RGBA(255, 139, 82)
