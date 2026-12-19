package j4k.candycrush

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.font.BitmapFont
import com.soywiz.korio.file.std.resourcesVfs
import com.soywiz.korau.sound.readMusic
import com.soywiz.korau.sound.readSound
import com.soywiz.korim.format.readBitmap
import com.soywiz.korim.font.readBitmapFont

/** Ressources visuelles et audio utilisées par la présentation du jeu. */
internal data class CandyResources(
    val background: Bitmap,
    val candyImages: Map<j4k.candycrush.model.Tile, com.soywiz.korim.bitmap.BitmapSlice<Bitmap>>,
    val font: BitmapFont,
    val smallFont: BitmapFont,
    val settings: Bitmap,
    val soundOn: Bitmap,
    val soundOff: Bitmap,
    val musicOn: Bitmap,
    val musicOff: Bitmap,
    val shuffle: Bitmap,
    val restart: Bitmap,
    val settingsHover: Bitmap,
    val settingsClick: Bitmap,
    val shuffleHover: Bitmap,
    val shuffleClick: Bitmap,
    val restartHover: Bitmap,
    val restartClick: Bitmap,
    val moves: Bitmap,
    val message: Bitmap,
    val button: Bitmap,
    val musicTrackCount: Int,
    val playMusicTrack: suspend (Int) -> SoundChannel,
    val effects: Map<String, Sound>,
    val dropSound: Sound
) {
    companion object {
        /** Charge les ressources déclarées dans `commonMain/resources`. */
        suspend fun load(): CandyResources {
            val candySheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
            val musicTracks = listOf(
                resourcesVfs["music/monkey_drama.mp3"].readMusic(),
                resourcesVfs["music/monkey_island_puzzler.mp3"].readMusic()
            )
            return CandyResources(
                background = resourcesVfs["images/background.png"].readBitmap(),
                candyImages = loadCandyImages(candySheet),
                font = resourcesVfs["fonts/candy.fnt"].readBitmapFont(),
                smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont(),
                settings = resourcesVfs["images/gui_settings.png"].readBitmap(),
                soundOn = resourcesVfs["images/gui_sound_on.png"].readBitmap(),
                soundOff = resourcesVfs["images/gui_sound_off.png"].readBitmap(),
                musicOn = resourcesVfs["images/gui_music_on.png"].readBitmap(),
                musicOff = resourcesVfs["images/gui_music_off.png"].readBitmap(),
                shuffle = resourcesVfs["images/gui_shuffle.png"].readBitmap(),
                restart = resourcesVfs["images/gui_restart.png"].readBitmap(),
                settingsHover = resourcesVfs["images/gui_settings_hover.png"].readBitmap(),
                settingsClick = resourcesVfs["images/gui_settings_on.png"].readBitmap(),
                shuffleHover = resourcesVfs["images/gui_shuffle_hover.png"].readBitmap(),
                shuffleClick = resourcesVfs["images/gui_shuffle_click.png"].readBitmap(),
                restartHover = resourcesVfs["images/gui_restart_hover.png"].readBitmap(),
                restartClick = resourcesVfs["images/gui_restart_click.png"].readBitmap(),
                moves = resourcesVfs["images/text_arrows_move.png"].readBitmap(),
                message = resourcesVfs["images/message_box.9.png"].readBitmap(),
                button = resourcesVfs["images/button.9.png"].readBitmap(),
                musicTrackCount = musicTracks.size,
                playMusicTrack = { index -> musicTracks[index].play() },
                effects = EFFECT_NAMES.associateWith { name ->
                    resourcesVfs["sounds/$name.mp3"].readSound()
                },
                dropSound = resourcesVfs["sounds/drop_ground.mp3"].readSound()
            )
        }
    }
}

private val EFFECT_NAMES =
    listOf("clear", "wrong_move", "multi_2", "multi_3", "multi_4", "multi_5", "multi_6")
