package j4k.candycrush.view

import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korau.sound.SoundChannelState
import com.soywiz.korau.sound.playbackTimes
import com.soywiz.korio.async.launchImmediately
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * Contrôle la lecture des effets sonores et de la musique en boucle sans bloquer le rendu.
 */
class AudioController(
    private val resources: CandyResources,
    private val scope: CoroutineScope
) {
    /** Indique si les effets sonores sont activés (activés au démarrage). */
    var soundEnabled: Boolean = true
        private set

    /** Indique si la musique d'ambiance est activée (coupée au démarrage). */
    var musicEnabled: Boolean = false
        private set

    private val activeSfxChannels = mutableListOf<SoundChannel>()
    private var musicJob: Job? = null
    private var currentMusicChannel: SoundChannel? = null
    private var nextTrackIndex: Int = 0

    /** Active ou coupe immédiatement tous les effets sonores. */
    fun toggleSound(): Boolean {
        soundEnabled = !soundEnabled
        if (!soundEnabled) {
            stopAllSfx()
        }
        return soundEnabled
    }

    /** Active ou arrête immédiatement la musique en boucle sur les pistes fournies. */
    fun toggleMusic(): Boolean {
        if (musicEnabled) {
            stopMusic()
        } else {
            startMusic()
        }
        return musicEnabled
    }

    /** Joue le son de suppression d'un alignement. */
    fun playClear() {
        playSfx(resources.clearSound)
    }

    /** Joue le son d'erreur lors d'un échange invalide. */
    fun playWrongMove() {
        playSfx(resources.wrongMoveSound)
    }

    /** Joue le son de combo correspondant au niveau de [multiplier] (x2 à x6+). */
    fun playCombo(multiplier: Int) {
        if (multiplier < 2) return
        val clamped = multiplier.coerceIn(2, MAX_COMBO_SOUND_LEVEL)
        val sound = resources.comboSounds[clamped] ?: return
        playSfx(sound)
    }

    /** Arrête la musique et les sons en cours (appelé lors de la fermeture ou réinitialisation). */
    fun stopAll() {
        stopAllSfx()
        stopMusic()
    }

    private fun playSfx(sound: Sound) {
        if (!soundEnabled) return
        activeSfxChannels.removeAll { it.state != SoundChannelState.PLAYING }
        scope.launchImmediately {
            if (!soundEnabled) return@launchImmediately
            val channel = sound.play(times = 1.playbackTimes)
            if (!soundEnabled) {
                channel.stop()
            } else {
                activeSfxChannels.add(channel)
            }
        }
    }

    private fun stopAllSfx() {
        for (channel in activeSfxChannels) {
            channel.stop()
        }
        activeSfxChannels.clear()
    }

    private fun startMusic() {
        stopMusic()
        musicEnabled = true
        musicJob = scope.launchImmediately {
            try {
                while (musicEnabled) {
                    val tracks = resources.musicTracks
                    if (tracks.isEmpty()) break
                    val track = tracks[nextTrackIndex % tracks.size]
                    nextTrackIndex = (nextTrackIndex + 1) % tracks.size
                    val channel = track.play(times = 1.playbackTimes)
                    currentMusicChannel = channel
                    while (musicEnabled && channel.state == SoundChannelState.PLAYING) {
                        delay(MUSIC_POLL_INTERVAL_MS)
                    }
                    if (currentMusicChannel === channel) {
                        currentMusicChannel = null
                    }
                }
            } catch (_: CancellationException) {
                // Arrêt attendu lorsque l'utilisateur coupe la musique
            } finally {
                currentMusicChannel?.stop()
                currentMusicChannel = null
            }
        }
    }

    private fun stopMusic() {
        musicEnabled = false
        currentMusicChannel?.stop()
        currentMusicChannel = null
        musicJob?.cancel()
        musicJob = null
    }

    companion object {
        private const val MAX_COMBO_SOUND_LEVEL = 6
        private const val MUSIC_POLL_INTERVAL_MS = 50L
    }
}
