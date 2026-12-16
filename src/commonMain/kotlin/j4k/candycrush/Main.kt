package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.view.Sprite
import com.soywiz.korge.view.SpriteAnimation
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korge.view.size
import com.soywiz.korge.view.text
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile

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
    val game = GameSession(Level.defaultLevel())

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
    for (row in 0 until game.level.field.rowSize) {
        for (column in 0 until game.level.field.columnsSize) {
            val tile = game.level.field[column, row]
            if (tile.isTile()) {
                addCandy(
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
    text(game.movesRemaining.toString(), 42.0, HUD_COLOR, font).position(55.0, 83.0)

    game.objectives.forEachIndexed { index, objective ->
        val x = 200.0 + index * 138.0
        addCandy(candySheet, objective.tile, x, 35.0, 58.0)
        text(objective.remaining.toString(), 42.0, HUD_COLOR, font).position(x - 2.0, 83.0)
    }

    text(game.score.toString(), 56.0, HUD_COLOR, font).position(625.0, 28.0)
    image(settingsIcon) {
        size(68.0, 68.0)
        position(725.0, 8.0)
    }
}

private fun com.soywiz.korge.view.Container.addCandy(
    spriteSheet: com.soywiz.korim.bitmap.Bitmap,
    tile: Tile,
    x: Double,
    y: Double,
    size: Double
) {
    val (column, row) = when (tile) {
        Tile.A -> 3 to 2
        Tile.B -> 2 to 1
        Tile.C -> 4 to 0
        Tile.D -> 4 to 1
        Tile.E -> 0 to 3
        else -> return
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
}

private val HUD_COLOR = RGBA(255, 139, 82)
