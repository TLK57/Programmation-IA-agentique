package j4k.candycrush.view

import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BmpSlice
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
    val movesIcon: Bitmap,
    val settingsNormal: Bitmap,
    val largeFont: BitmapFont,
    val smallFont: BitmapFont
) {
    companion object {
        private const val DONUT_SHEET_COLUMNS = 5
        private const val DONUT_CELL_SIZE = 212

        private val donutCellByTile = mapOf(
            Tile.A to 14,
            Tile.B to 8,
            Tile.C to 5,
            Tile.D to 10,
            Tile.E to 16
        )

        /**
         * Charge depuis les ressources du projet l'ensemble des images et polices nécessaires à l'écran de jeu.
         */
        suspend fun load(): GameResources {
            val background = resourcesVfs["images/background.png"].readBitmap()
            val donutSheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
            val candySprites = donutCellByTile.mapValues { (_, cellNumber) ->
                sliceCell(donutSheet, cellNumber, DONUT_SHEET_COLUMNS, DONUT_CELL_SIZE)
            }
            val movesIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap()
            val settingsNormal = resourcesVfs["images/gui_settings.png"].readBitmap()
            val largeFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
            val smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont()

            return GameResources(
                background = background,
                candySprites = candySprites,
                movesIcon = movesIcon,
                settingsNormal = settingsNormal,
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
