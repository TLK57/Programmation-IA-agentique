package j4k.candycrush.view

import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BmpSlice
import com.soywiz.korim.bitmap.NinePatchBmpSlice
import com.soywiz.korim.bitmap.readNinePatch
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korim.font.BitmapFont
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.model.Tile

/**
 * Regroupe les ressources graphiques et typographiques chargées pour l'affichage du jeu.
 */
class GameResources private constructor(
    val background: Bitmap,
    val candySprites: Map<Tile, BmpSlice>,
    val debugCandySprites: Map<Tile, BmpSlice>,
    val movesIcon: Bitmap,
    val settingsNormal: Bitmap,
    val settingsHover: Bitmap,
    val settingsOn: Bitmap,
    val soundOn: Bitmap,
    val soundOff: Bitmap,
    val musicOn: Bitmap,
    val musicOff: Bitmap,
    val shuffleNormal: Bitmap,
    val shuffleHover: Bitmap,
    val shuffleClick: Bitmap,
    val restartNormal: Bitmap,
    val restartHover: Bitmap,
    val restartClick: Bitmap,
    val messageBoxNinePatch: NinePatchBmpSlice,
    val buttonNinePatch: NinePatchBmpSlice,
    val largeFont: BitmapFont,
    val smallFont: BitmapFont
) {
    companion object {
        private const val DONUT_SHEET_COLUMNS = 5
        private const val DEBUG_SHEET_COLUMNS = 4
        private const val CELL_SIZE = 212

        private val donutCellByTile = mapOf(
            Tile.A to 14,
            Tile.B to 8,
            Tile.C to 5,
            Tile.D to 10,
            Tile.E to 16
        )

        private val debugCellByTile = mapOf(
            Tile.A to 1,
            Tile.B to 2,
            Tile.C to 3,
            Tile.D to 4,
            Tile.E to 5
        )

        /**
         * Charge depuis les ressources du projet l'ensemble des images, neuf-patchs et polices.
         */
        suspend fun load(): GameResources {
            val background = resourcesVfs["images/background.png"].readBitmap()
            val donutSheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
            val candySprites = donutCellByTile.mapValues { (_, cellNumber) ->
                sliceCell(donutSheet, cellNumber, DONUT_SHEET_COLUMNS, CELL_SIZE)
            }
            val debugSheet = resourcesVfs["images/test_fruits.png"].readBitmap()
            val debugCandySprites = debugCellByTile.mapValues { (_, cellNumber) ->
                sliceCell(debugSheet, cellNumber, DEBUG_SHEET_COLUMNS, CELL_SIZE)
            }
            val movesIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap()
            val settingsNormal = resourcesVfs["images/gui_settings.png"].readBitmap()
            val settingsHover = resourcesVfs["images/gui_settings_hover.png"].readBitmap()
            val settingsOn = resourcesVfs["images/gui_settings_on.png"].readBitmap()
            val soundOn = resourcesVfs["images/gui_sound_on.png"].readBitmap()
            val soundOff = resourcesVfs["images/gui_sound_off.png"].readBitmap()
            val musicOn = resourcesVfs["images/gui_music_on.png"].readBitmap()
            val musicOff = resourcesVfs["images/gui_music_off.png"].readBitmap()
            val shuffleNormal = resourcesVfs["images/gui_shuffle.png"].readBitmap()
            val shuffleHover = resourcesVfs["images/gui_shuffle_hover.png"].readBitmap()
            val shuffleClick = resourcesVfs["images/gui_shuffle_click.png"].readBitmap()
            val restartNormal = resourcesVfs["images/gui_restart.png"].readBitmap()
            val restartHover = resourcesVfs["images/gui_restart_hover.png"].readBitmap()
            val restartClick = resourcesVfs["images/gui_restart_click.png"].readBitmap()
            val messageBoxNinePatch = resourcesVfs["images/message_box.9.png"].readNinePatch()
            val buttonNinePatch = resourcesVfs["images/button.9.png"].readNinePatch()
            val largeFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
            val smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont()

            return GameResources(
                background = background,
                candySprites = candySprites,
                debugCandySprites = debugCandySprites,
                movesIcon = movesIcon,
                settingsNormal = settingsNormal,
                settingsHover = settingsHover,
                settingsOn = settingsOn,
                soundOn = soundOn,
                soundOff = soundOff,
                musicOn = musicOn,
                musicOff = musicOff,
                shuffleNormal = shuffleNormal,
                shuffleHover = shuffleHover,
                shuffleClick = shuffleClick,
                restartNormal = restartNormal,
                restartHover = restartHover,
                restartClick = restartClick,
                messageBoxNinePatch = messageBoxNinePatch,
                buttonNinePatch = buttonNinePatch,
                largeFont = largeFont,
                smallFont = smallFont
            )
        }

        private fun sliceCell(
            sheet: Bitmap,
            cellNumber: Int,
            columns: Int,
            cellSize: Int
        ): BmpSlice {
            val zeroBasedIndex = cellNumber - 1
            val col = zeroBasedIndex % columns
            val row = zeroBasedIndex / columns
            return sheet.sliceWithSize(col * cellSize, row * cellSize, cellSize, cellSize)
        }
    }
}
