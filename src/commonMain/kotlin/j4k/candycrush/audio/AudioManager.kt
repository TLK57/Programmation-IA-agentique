package j4k.candycrush.audio

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korau.sound.SoundChannelState
import com.soywiz.korau.sound.readSound
import com.soywiz.korio.file.std.resourcesVfs

/**
 * Gère le chargement et la lecture des effets sonores du jeu.
 */
class AudioManager private constructor(
    private val clearSound: Sound,
    private val wrongMoveSound: Sound,
    private val dropGroundSound: Sound,
    private val comboSounds: Map<Int, Sound>
) {
    /** Indique si les effets sonores sont activés (activés par défaut selon EF-35). */
    var soundEnabled: Boolean = true
        private set

    private val activeChannels: MutableList<SoundChannel> = mutableListOf()

    /**
     * Active ou coupe immédiatement tous les effets sonores.
     */
    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            stopAllSounds()
        }
    }

    /**
     * Joue le son de suppression d'un alignement.
     */
    suspend fun playClear() {
        playEffect(clearSound)
    }

    /**
     * Joue le son d'erreur lors d'un échange invalide.
     */
    suspend fun playWrongMove() {
        playEffect(wrongMoveSound)
    }

    /**
     * Joue le son d'atterrissage des bonbons après une chute.
     */
    suspend fun playDropGround() {
        playEffect(dropGroundSound)
    }

    /**
     * Joue le son de combo correspondant au multiplicateur [multiplier] (de ×2 à ×6 et plus).
     */
    suspend fun playCombo(multiplier: Int) {
        if (multiplier < 2) return
        val key = multiplier.coerceAtMost(MAX_COMBO_SOUND_LEVEL)
        comboSounds[key]?.let { playEffect(it) }
    }

    private suspend fun playEffect(sound: Sound) {
        if (!soundEnabled) return
        activeChannels.removeAll { it.state != SoundChannelState.PLAYING }
        val channel = sound.play()
        activeChannels.add(channel)
    }

    private fun stopAllSounds() {
        activeChannels.forEach { it.stop() }
        activeChannels.clear()
    }

    companion object {
        private const val MIN_COMBO_SOUND_LEVEL = 2
        private const val MAX_COMBO_SOUND_LEVEL = 6

        /**
         * Charge les effets sonores depuis `src/commonMain/resources/sounds/`.
         */
        suspend fun load(): AudioManager {
            val clearSound = resourcesVfs["sounds/clear.mp3"].readSound()
            val wrongMoveSound = resourcesVfs["sounds/wrong_move.mp3"].readSound()
            val dropGroundSound = resourcesVfs["sounds/drop_ground.mp3"].readSound()
            val comboSounds = (MIN_COMBO_SOUND_LEVEL..MAX_COMBO_SOUND_LEVEL).associateWith { level ->
                resourcesVfs["sounds/multi_$level.mp3"].readSound()
            }
            return AudioManager(
                clearSound = clearSound,
                wrongMoveSound = wrongMoveSound,
                dropGroundSound = dropGroundSound,
                comboSounds = comboSounds
            )
        }
    }
}
