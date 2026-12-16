package j4k.candycrush.ui

import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BmpSlice
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korim.font.BitmapFont
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.model.Tile

/** Images et polices du jeu, chargées depuis les ressources fournies (section 6.1). */
class GameAssets(
    val background: Bitmap,
    val candies: Map<Tile, BmpSlice>,
    val movesIcon: Bitmap,
    val settingsButton: Bitmap,
    val bigFont: BitmapFont,
    val smallFont: BitmapFont,
) {
    companion object {
        /** Taille d'une case de la planche des bonbons, en pixels. */
        const val CANDY_SHEET_CELL = 212

        private const val CANDY_SHEET_COLUMNS = 5

        /** Numéro de case (de 1 à 20) de chaque bonbon dans la planche `candy_donuts.png`. */
        private val CANDY_SHEET_INDEX = mapOf(
            Tile.A to 14,
            Tile.B to 8,
            Tile.C to 5,
            Tile.D to 10,
            Tile.E to 16,
        )

        /** Charge toutes les ressources nécessaires à l'affichage. */
        suspend fun load(): GameAssets {
            val sheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
            return GameAssets(
                background = resourcesVfs["images/background.png"].readBitmap(),
                candies = CANDY_SHEET_INDEX.mapValues { (_, index) -> sheetCell(sheet, index) },
                movesIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap(),
                settingsButton = resourcesVfs["images/gui_settings.png"].readBitmap(),
                bigFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont(),
                smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont(),
            )
        }

        /** Case numéro [index] (de 1 à 20, de gauche à droite puis de haut en bas) de la planche. */
        private fun sheetCell(sheet: Bitmap, index: Int): BmpSlice {
            val column = (index - 1) % CANDY_SHEET_COLUMNS
            val row = (index - 1) / CANDY_SHEET_COLUMNS
            return sheet.sliceWithSize(column * CANDY_SHEET_CELL, row * CANDY_SHEET_CELL, CANDY_SHEET_CELL, CANDY_SHEET_CELL)
        }
    }
}
