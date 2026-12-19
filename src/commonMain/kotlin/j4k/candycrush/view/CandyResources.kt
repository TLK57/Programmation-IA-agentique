package j4k.candycrush.view

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.readSound
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BitmapSlice
import com.soywiz.korim.bitmap.NinePatchBitmap32
import com.soywiz.korim.bitmap.readNinePatch
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korim.font.BitmapFont
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.model.Tile

/**
 * Charge et centralise toutes les ressources graphiques, polices et audio du jeu.
 */
class CandyResources private constructor(
    val background: Bitmap,
    val candySprites: Map<Tile, BitmapSlice<Bitmap>>,
    val debugSprites: Map<Tile, BitmapSlice<Bitmap>>,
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
    val messageBox: NinePatchBitmap32,
    val buttonNinePatch: NinePatchBitmap32,
    val buttonImage: Bitmap,
    val largeFont: BitmapFont,
    val smallFont: BitmapFont,
    val clearSound: Sound,
    val wrongMoveSound: Sound,
    val dropGroundSound: Sound,
    val comboSounds: Map<Int, Sound>,
    val musicTracks: List<Sound>
) {
    /** Retourne l'image du bonbon [tile], en mode normal ou en mode débogage lettres ([debugMode]). */
    fun spriteFor(tile: Tile, debugMode: Boolean): BitmapSlice<Bitmap>? =
        if (debugMode) debugSprites[tile] else candySprites[tile]

    companion object {
        private const val SPRITE_CELL_SIZE = 212
        private const val DONUT_SHEET_COLUMNS = 5
        private const val DEBUG_SHEET_COLUMNS = 4

        /** Charge de façon asynchrone l'ensemble des ressources depuis `src/commonMain/resources`. */
        suspend fun load(): CandyResources {
            val background = resourcesVfs["images/background.png"].readBitmap()
            val donutsSheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
            val debugSheet = resourcesVfs["images/test_fruits.png"].readBitmap()

            // Indices 1-based de la section 6.1 : A=14, B=8, C=5, D=10, E=16
            val candySprites = mapOf(
                Tile.A to sliceFromGrid(donutsSheet, DONUT_SHEET_COLUMNS, cellNumberOneBased = 14),
                Tile.B to sliceFromGrid(donutsSheet, DONUT_SHEET_COLUMNS, cellNumberOneBased = 8),
                Tile.C to sliceFromGrid(donutsSheet, DONUT_SHEET_COLUMNS, cellNumberOneBased = 5),
                Tile.D to sliceFromGrid(donutsSheet, DONUT_SHEET_COLUMNS, cellNumberOneBased = 10),
                Tile.E to sliceFromGrid(donutsSheet, DONUT_SHEET_COLUMNS, cellNumberOneBased = 16)
            )

            val debugSprites = mapOf(
                Tile.A to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 1),
                Tile.B to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 2),
                Tile.C to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 3),
                Tile.D to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 4),
                Tile.E to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 5),
                Tile.Wall to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 6),
                Tile.Hole to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 7),
                Tile.OutOfSpace to sliceFromGrid(debugSheet, DEBUG_SHEET_COLUMNS, cellNumberOneBased = 8)
            )

            val comboSounds = mapOf(
                2 to resourcesVfs["sounds/multi_2.mp3"].readSound(),
                3 to resourcesVfs["sounds/multi_3.mp3"].readSound(),
                4 to resourcesVfs["sounds/multi_4.mp3"].readSound(),
                5 to resourcesVfs["sounds/multi_5.mp3"].readSound(),
                6 to resourcesVfs["sounds/multi_6.mp3"].readSound()
            )

            return CandyResources(
                background = background,
                candySprites = candySprites,
                debugSprites = debugSprites,
                movesIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap(),
                settingsNormal = resourcesVfs["images/gui_settings.png"].readBitmap(),
                settingsHover = resourcesVfs["images/gui_settings_hover.png"].readBitmap(),
                settingsOn = resourcesVfs["images/gui_settings_on.png"].readBitmap(),
                soundOn = resourcesVfs["images/gui_sound_on.png"].readBitmap(),
                soundOff = resourcesVfs["images/gui_sound_off.png"].readBitmap(),
                musicOn = resourcesVfs["images/gui_music_on.png"].readBitmap(),
                musicOff = resourcesVfs["images/gui_music_off.png"].readBitmap(),
                shuffleNormal = resourcesVfs["images/gui_shuffle.png"].readBitmap(),
                shuffleHover = resourcesVfs["images/gui_shuffle_hover.png"].readBitmap(),
                shuffleClick = resourcesVfs["images/gui_shuffle_click.png"].readBitmap(),
                restartNormal = resourcesVfs["images/gui_restart.png"].readBitmap(),
                restartHover = resourcesVfs["images/gui_restart_hover.png"].readBitmap(),
                restartClick = resourcesVfs["images/gui_restart_click.png"].readBitmap(),
                messageBox = resourcesVfs["images/message_box.9.png"].readNinePatch(),
                buttonNinePatch = resourcesVfs["images/button.9.png"].readNinePatch(),
                buttonImage = resourcesVfs["images/button.png"].readBitmap(),
                largeFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont(),
                smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont(),
                clearSound = resourcesVfs["sounds/clear.mp3"].readSound(),
                wrongMoveSound = resourcesVfs["sounds/wrong_move.mp3"].readSound(),
                dropGroundSound = resourcesVfs["sounds/drop_ground.mp3"].readSound(),
                comboSounds = comboSounds,
                musicTracks = listOf(
                    resourcesVfs["music/monkey_drama.mp3"].readSound(),
                    resourcesVfs["music/monkey_island_puzzler.mp3"].readSound()
                )
            )
        }

        private fun sliceFromGrid(
            sheet: Bitmap,
            columns: Int,
            cellNumberOneBased: Int
        ): BitmapSlice<Bitmap> {
            val zeroBased = cellNumberOneBased - 1
            val col = zeroBased % columns
            val row = zeroBased / columns
            return sheet.sliceWithSize(
                x = col * SPRITE_CELL_SIZE,
                y = row * SPRITE_CELL_SIZE,
                width = SPRITE_CELL_SIZE,
                height = SPRITE_CELL_SIZE
            )
        }
    }
}
