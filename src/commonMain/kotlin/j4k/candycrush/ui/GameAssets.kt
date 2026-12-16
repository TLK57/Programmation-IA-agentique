package j4k.candycrush.ui

import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BmpSlice
import com.soywiz.korim.bitmap.NinePatchBmpSlice
import com.soywiz.korim.bitmap.slice
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korim.font.BitmapFont
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korim.bitmap.readNinePatch
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.model.Tile

/** Images des boutons du menu de réglages (états normal, survol, clic, activé / coupé). */
class SettingsImages(
    val settings: BmpSlice,
    val settingsHover: BmpSlice,
    val settingsOpen: BmpSlice,
    val soundOn: BmpSlice,
    val soundOff: BmpSlice,
    val musicOn: BmpSlice,
    val musicOff: BmpSlice,
    val shuffle: BmpSlice,
    val shuffleHover: BmpSlice,
    val shuffleClick: BmpSlice,
    val restart: BmpSlice,
    val restartHover: BmpSlice,
    val restartClick: BmpSlice,
)

/** Images et polices du jeu, chargées depuis les ressources fournies (section 6.1). */
class GameAssets(
    val background: Bitmap,
    val candies: Map<Tile, BmpSlice>,
    val debugLetters: Map<Tile, BmpSlice>,
    val movesIcon: Bitmap,
    val settings: SettingsImages,
    val messageBox: NinePatchBmpSlice,
    val button: NinePatchBmpSlice,
    val bigFont: BitmapFont,
    val smallFont: BitmapFont,
) {
    companion object {
        /** Taille d'une case des planches de bonbons, en pixels. */
        const val CANDY_SHEET_CELL = 212

        private const val CANDY_SHEET_COLUMNS = 5
        private const val LETTERS_SHEET_COLUMNS = 4

        /** Numéro de case (de 1 à 20) de chaque bonbon dans la planche `candy_donuts.png`. */
        private val CANDY_SHEET_INDEX = mapOf(Tile.A to 14, Tile.B to 8, Tile.C to 5, Tile.D to 10, Tile.E to 16)

        /** Numéro de case (de 1 à 8) de chaque lettre dans la planche de débogage `test_fruits.png`. */
        private val LETTERS_SHEET_INDEX = mapOf(Tile.A to 1, Tile.B to 2, Tile.C to 3, Tile.D to 4, Tile.E to 5)

        /** Charge toutes les ressources nécessaires à l'affichage. */
        suspend fun load(): GameAssets {
            val candySheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
            val lettersSheet = resourcesVfs["images/test_fruits.png"].readBitmap()
            return GameAssets(
                background = resourcesVfs["images/background.png"].readBitmap(),
                candies = CANDY_SHEET_INDEX.mapValues { (_, index) -> sheetCell(candySheet, index, CANDY_SHEET_COLUMNS) },
                debugLetters = LETTERS_SHEET_INDEX.mapValues { (_, index) ->
                    sheetCell(lettersSheet, index, LETTERS_SHEET_COLUMNS)
                },
                movesIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap(),
                settings = loadSettingsImages(),
                messageBox = resourcesVfs["images/message_box.9.png"].readNinePatch(),
                button = resourcesVfs["images/button.9.png"].readNinePatch(),
                bigFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont(),
                smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont(),
            )
        }

        private suspend fun loadSettingsImages() = SettingsImages(
            settings = gui("settings"),
            settingsHover = gui("settings_hover"),
            settingsOpen = gui("settings_on"),
            soundOn = gui("sound_on"),
            soundOff = gui("sound_off"),
            musicOn = gui("music_on"),
            musicOff = gui("music_off"),
            shuffle = gui("shuffle"),
            shuffleHover = gui("shuffle_hover"),
            shuffleClick = gui("shuffle_click"),
            restart = gui("restart"),
            restartHover = gui("restart_hover"),
            restartClick = gui("restart_click"),
        )

        private suspend fun gui(name: String): BmpSlice = resourcesVfs["images/gui_$name.png"].readBitmap().slice()

        /** Case numéro [index] (à partir de 1, de gauche à droite puis de haut en bas) d'une planche. */
        private fun sheetCell(sheet: Bitmap, index: Int, columns: Int): BmpSlice {
            val column = (index - 1) % columns
            val row = (index - 1) / columns
            return sheet.sliceWithSize(column * CANDY_SHEET_CELL, row * CANDY_SHEET_CELL, CANDY_SHEET_CELL, CANDY_SHEET_CELL)
        }
    }
}
