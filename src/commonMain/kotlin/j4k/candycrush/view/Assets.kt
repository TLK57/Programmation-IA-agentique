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

/** Taille, en pixels, d'une case des planches de bonbons. */
private const val SHEET_CELL_SIZE = 212

/** Nombre de colonnes de la planche des bonbons. */
private const val CANDY_SHEET_COLUMNS = 5

/** Nombre de colonnes de la planche de débogage (lettres). */
private const val DEBUG_SHEET_COLUMNS = 4

/** Numéro de case (1 à 20) de chaque bonbon dans la planche `candy_donuts.png`. */
private val CANDY_SHEET_INDEX = mapOf(Tile.A to 14, Tile.B to 8, Tile.C to 5, Tile.D to 10, Tile.E to 16)

/** Toutes les images et polices du jeu, chargées une fois au démarrage. */
class Assets private constructor(
    val background: Bitmap,
    val candies: Map<Tile, BmpSlice>,
    val debugCandies: Map<Tile, BmpSlice>,
    val movesIcon: Bitmap,
    val messageBox: NinePatchBmpSlice,
    val button: NinePatchBmpSlice,
    val bigFont: BitmapFont,
    val smallFont: BitmapFont,
    val gui: Map<String, Bitmap>,
) {
    /** Image d'un bouton du menu, par nom de fichier sans préfixe ni extension (par exemple `"sound_on"`). */
    fun guiImage(name: String): Bitmap = gui.getValue(name)

    /** Image d'un bouton du menu si elle existe (états « survol » et « clic » facultatifs). */
    fun guiImageOrNull(name: String): Bitmap? = gui[name]

    companion object {
        private val GUI_NAMES = listOf(
            "settings", "settings_hover", "settings_on",
            "sound_on", "sound_off", "music_on", "music_off",
            "shuffle", "shuffle_hover", "shuffle_click",
            "restart", "restart_hover", "restart_click",
        )

        /** Charge toutes les ressources depuis `src/commonMain/resources`. */
        suspend fun load(): Assets {
            val candySheet = image("candy_donuts.png")
            val debugSheet = image("test_fruits.png")
            return Assets(
                background = image("background.png"),
                candies = CANDY_SHEET_INDEX.mapValues { (_, index) -> sheetCell(candySheet, index - 1, CANDY_SHEET_COLUMNS) },
                debugCandies = Tile.CANDIES.associateWith { sheetCell(debugSheet, it.ordinal, DEBUG_SHEET_COLUMNS) },
                movesIcon = image("text_arrows_move.png"),
                messageBox = resourcesVfs["images/message_box.9.png"].readNinePatch(),
                button = resourcesVfs["images/button.9.png"].readNinePatch(),
                bigFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont(),
                smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont(),
                gui = GUI_NAMES.associateWith { image("gui_$it.png") },
            )
        }

        private suspend fun image(name: String): Bitmap = resourcesVfs["images/$name"].readBitmap()

        private fun sheetCell(sheet: Bitmap, index: Int, columns: Int): BmpSlice =
            sheet.sliceWithSize(
                (index % columns) * SHEET_CELL_SIZE,
                (index / columns) * SHEET_CELL_SIZE,
                SHEET_CELL_SIZE,
                SHEET_CELL_SIZE,
            )
    }
}
