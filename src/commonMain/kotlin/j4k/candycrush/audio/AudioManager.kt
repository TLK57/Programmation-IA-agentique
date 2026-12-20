package j4k.candycrush.audio

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korau.sound.SoundChannelState
import com.soywiz.korau.sound.await
import com.soywiz.korau.sound.readMusic
import com.soywiz.korau.sound.readSound
import com.soywiz.korio.async.launchImmediately
import com.soywiz.korio.file.std.resourcesVfs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

/**
 * Gère le chargement et la lecture des effets sonores et de la musique du jeu.
 */
class AudioManager private constructor(
    private val clearSound: Sound,
    private val wrongMoveSound: Sound,
    private val dropGroundSound: Sound,
    private val comboSounds: Map<Int, Sound>,
    private val musicTracks: List<Sound>
) {
    /** Indique si les effets sonores sont activés (activés par défaut selon EF-35). */
    var soundEnabled: Boolean = true
        private set

    /** Indique si la musique est activée (coupée par défaut selon EF-35). */
    var musicEnabled: Boolean = false
        private set

    private val activeChannels: MutableList<SoundChannel> = mutableListOf()
    private var musicJob: Job? = null
    private var currentMusicChannel: SoundChannel? = null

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
     * Active ou coupe la musique en boucle séquentielle sans bloquer le thread d'affichage (EF-37).
     */
    fun setMusicEnabled(enabled: Boolean, scope: CoroutineScope) {
        if (musicEnabled == enabled) return
        musicEnabled = enabled
        if (!enabled) {
            stopMusic()
            return
        }
        startMusicLoop(scope)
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

    private fun startMusicLoop(scope: CoroutineScope) {
        musicJob?.cancel()
        if (musicTracks.isEmpty()) return
        musicJob = scope.launchImmediately {
            var trackIndex = 0
            try {
                while (musicEnabled) {
                    val track = musicTracks[trackIndex % musicTracks.size]
                    val channel = track.play()
                    currentMusicChannel = channel
                    channel.await()
                    trackIndex++
                }
            } catch (_: CancellationException) {
                // Arrêt normal lors de la coupure de la musique
            } finally {
                currentMusicChannel?.stop()
                currentMusicChannel = null
            }
        }
    }

    private fun stopMusic() {
        currentMusicChannel?.stop()
        currentMusicChannel = null
        musicJob?.cancel()
        musicJob = null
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
         * Charge les effets sonores et les pistes musicales depuis `src/commonMain/resources/`.
         */
        suspend fun load(): AudioManager {
            val clearSound = resourcesVfs["sounds/clear.mp3"].readSound()
            val wrongMoveSound = resourcesVfs["sounds/wrong_move.mp3"].readSound()
            val dropGroundSound = resourcesVfs["sounds/drop_ground.mp3"].readSound()
            val comboSounds = (MIN_COMBO_SOUND_LEVEL..MAX_COMBO_SOUND_LEVEL).associateWith { level ->
                resourcesVfs["sounds/multi_$level.mp3"].readSound()
            }
            val musicTracks = listOf(
                resourcesVfs["music/monkey_drama.mp3"].readMusic(),
                resourcesVfs["music/monkey_island_puzzler.mp3"].readMusic()
            )
            return AudioManager(
                clearSound = clearSound,
                wrongMoveSound = wrongMoveSound,
                dropGroundSound = dropGroundSound,
                comboSounds = comboSounds,
                musicTracks = musicTracks
            )
        }
    }
}
